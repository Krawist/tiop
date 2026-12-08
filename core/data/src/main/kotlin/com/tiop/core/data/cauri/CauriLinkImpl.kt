package com.tiop.core.data.cauri

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.tiop.core.engine.expense.FoodExpense
import com.tiop.core.engine.expense.FoodExpenseKind
import com.tiop.core.engine.expense.FoodExpenseState
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Default implementation for [CauriLink], through a broadcast and the content provider of Cauri. */
@Singleton
internal class CauriLinkImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val dataStore: DataStore<Preferences>,
) : CauriLink {
    override val status: Flow<CauriStatus> = dataStore.data.map { statusOf(linked = it[Linked] ?: false) }

    override suspend fun setLinked(on: Boolean) {
        dataStore.edit { it[Linked] = on }
    }

    override suspend fun sendPendingExpense(expense: PendingExpense): Boolean = connectedPackage()?.let { app ->
        val intent = Intent(ACTION_ADD_PENDING_EXPENSE)
            .setPackage(app)
            .putExtra(EXTRA_REFERENCE, expense.reference)
            .putExtra(EXTRA_AMOUNT, expense.amountFcfa.toLong())
            .putExtra(EXTRA_CATEGORY, CATEGORY_FOOD)
            .putExtra(EXTRA_MERCHANT, expense.merchant)
            .putExtra(EXTRA_NOTE, expense.note)
            .putExtra(EXTRA_SOURCE, SOURCE_TIOP)
        // The position is optional in the contract: a shop of no known place sends none.
        expense.latitude?.let { intent.putExtra(EXTRA_LATITUDE, it) }
        expense.longitude?.let { intent.putExtra(EXTRA_LONGITUDE, it) }
        context.sendBroadcast(intent)
        true
    } ?: false

    override suspend fun foodExpenses(since: Instant): List<FoodExpense>? = connectedPackage()?.let { app ->
        withContext(Dispatchers.IO) {
            val uri = Uri.parse("content://$app$AUTHORITY_SUFFIX/$EXPENSES")
                .buildUpon()
                .appendQueryParameter(SINCE, since.toEpochMilli().toString())
                .build()
            try {
                context.contentResolver.query(uri, null, null, null, null)?.use { it.readExpenses() }
            } catch (e: SecurityException) {
                Log.w(TAG, "Cauri refuses to be read", e)
                null
            }
        }
    }

    override suspend fun linkMeal(expenseId: String, mealId: String) {
        connectedPackage()?.let { app ->
            withContext(Dispatchers.IO) {
                val uri = Uri.parse("content://$app$AUTHORITY_SUFFIX/$EXPENSES/${Uri.encode(expenseId)}")
                try {
                    context.contentResolver.update(
                        uri,
                        ContentValues().apply {
                            put(COLUMN_MEAL_ID, mealId)
                        },
                        null,
                        null,
                    )
                } catch (e: SecurityException) {
                    Log.w(TAG, "Cauri refuses the link of a meal", e)
                }
            }
        }
    }

    /** Returns the package of Cauri while the link is on, or `null`. */
    private suspend fun connectedPackage(): String? = installedPackage()?.takeIf {
        statusOf(linked = dataStore.data.first()[Linked] ?: false) == CauriStatus.Connected
    }

    /** Returns where the link stands, the user having turned it on when [linked]. */
    private fun statusOf(linked: Boolean): CauriStatus {
        val app = installedPackage()
        return when {
            app == null -> CauriStatus.NotInstalled
            context.checkSelfPermission(
                permissionOf(app),
            ) != PackageManager.PERMISSION_GRANTED -> CauriStatus.NotAllowed
            linked -> CauriStatus.Connected
            else -> CauriStatus.Off
        }
    }

    /**
     * Returns the permission the build [app] of Cauri declares: each build its own, because Android refuses two apps
     * signed with different keys that declare the same permission.
     */
    private fun permissionOf(app: String): String = "$app$PERMISSION_SUFFIX"

    /** Returns the package of Cauri on the phone, the release one first, or `null` when there is none. */
    private fun installedPackage(): String? = CAURI_PACKAGES.firstOrNull { app ->
        try {
            context.packageManager.getPackageInfo(app, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            Log.d(TAG, "$app is not installed: ${e.message}")
            false
        }
    }

    private companion object {
        const val TAG = "CauriLink"
        val Linked = booleanPreferencesKey("cauri_linked")
        val CAURI_PACKAGES = listOf("com.cauri", "com.cauri.debug")
        const val PERMISSION_SUFFIX = ".permission.LINK"
        const val ACTION_ADD_PENDING_EXPENSE = "com.cauri.action.ADD_PENDING_EXPENSE"
        const val EXTRA_REFERENCE = "com.cauri.extra.REFERENCE"
        const val EXTRA_AMOUNT = "com.cauri.extra.AMOUNT"
        const val EXTRA_CATEGORY = "com.cauri.extra.CATEGORY"
        const val EXTRA_MERCHANT = "com.cauri.extra.MERCHANT"
        const val EXTRA_LATITUDE = "com.cauri.extra.LATITUDE"
        const val EXTRA_LONGITUDE = "com.cauri.extra.LONGITUDE"
        const val EXTRA_NOTE = "com.cauri.extra.NOTE"
        const val EXTRA_SOURCE = "com.cauri.extra.SOURCE"
        const val CATEGORY_FOOD = "food"
        const val SOURCE_TIOP = "tiop"
        const val AUTHORITY_SUFFIX = ".food"
        const val EXPENSES = "expenses"
        const val SINCE = "since"
        const val COLUMN_MEAL_ID = "meal_id"
    }
}

/** Reads every row of the expenses Cauri gives and creates their [FoodExpense]s, as pending. */
private fun Cursor.readExpenses(): List<FoodExpense> {
    val expenses = mutableListOf<FoodExpense>()
    while (moveToNext()) {
        expenses += FoodExpense(
            id = getString(getColumnIndexOrThrow("id")),
            amountFcfa = getLong(getColumnIndexOrThrow("amount_fcfa")).toInt(),
            spentAt = Instant.ofEpochMilli(getLong(getColumnIndexOrThrow("spent_at"))),
            merchant = getColumnIndexOrThrow("merchant").let { if (isNull(it)) null else getString(it) },
            kind = if (getString(getColumnIndexOrThrow("kind")) == "groceries") {
                FoodExpenseKind.Groceries
            } else {
                FoodExpenseKind.Restaurant
            },
            state = FoodExpenseState.Pending,
            mealId = getColumnIndexOrThrow("meal_id").let { if (isNull(it)) null else getString(it) },
        )
    }
    return expenses
}
