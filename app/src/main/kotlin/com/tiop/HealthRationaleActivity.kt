package com.tiop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.theme.TiopTheme
import com.tiop.feature.settings.health.HealthRationaleScreen
import io.github.krawist.design.glass.GlassScreen

/** What Tiop does with Health Connect, opened by Health Connect from its permission screens. */
internal class HealthRationaleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TiopTheme {
                GlassScreen(background = { TiopBackdrop() }) {
                    HealthRationaleScreen(onBack = ::finish)
                }
            }
        }
    }
}
