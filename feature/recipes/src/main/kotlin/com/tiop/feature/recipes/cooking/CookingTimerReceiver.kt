package com.tiop.feature.recipes.cooking

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Rings the end of the cooking timer, when its alarm fires. */
internal class CookingTimerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        CookingTimerNotifications.ring(context = context, dishName = intent.getStringExtra(EXTRA_DISH).orEmpty())
    }

    companion object {
        /** The name of the dish whose timer rings. */
        const val EXTRA_DISH = "dish"
    }
}
