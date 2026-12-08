package com.tiop.core.design.share

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.R
import com.tiop.core.engine.share.Menu

private const val WHATSAPP = "com.whatsapp"
private const val TAG = "MenuMessage"

/**
 * Returns the message that tells the person who cooks the [menu] what to buy and how to cook it: the dish, the people
 * and the days, the shopping list with its quantities, the steps, then the link of the recipe.
 */
@Composable
fun menuText(menu: Menu): String = buildString {
    appendLine(
        stringResource(
            R.string.menu_title,
            menu.dishName,
            pluralStringResource(R.plurals.menu_people, menu.people, menu.people),
        ),
    )
    if (menu.days > 1) appendLine(stringResource(R.string.menu_days, menu.days))
    appendLine()
    appendLine(stringResource(R.string.menu_shopping))
    menu.lines.forEach { line -> appendLine("- " + listOfNotNull(line.amount, line.name).joinToString(" ")) }
    if (menu.steps.isNotEmpty()) {
        appendLine()
        appendLine(stringResource(R.string.menu_steps))
        menu.steps.forEachIndexed { index, step -> appendLine("${index + 1}. $step") }
    }
    menu.link?.let {
        appendLine()
        appendLine(stringResource(R.string.menu_link, it))
    }
}.trim()

/** Opens WhatsApp with the [text] ready to send, or the share sheet of Android when WhatsApp is not installed. */
fun Context.sendMenu(text: String) {
    val message = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    try {
        startActivity(Intent(message).setPackage(WHATSAPP))
    } catch (e: ActivityNotFoundException) {
        // No WhatsApp: any app that sends messages will do.
        Log.d(TAG, "WhatsApp is not installed: ${e.message}")
        startActivity(Intent.createChooser(message, null))
    }
}
