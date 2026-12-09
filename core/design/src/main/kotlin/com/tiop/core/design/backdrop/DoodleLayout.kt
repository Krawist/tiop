package com.tiop.core.design.backdrop

import androidx.compose.ui.graphics.Color

// The confetti keep their own colours, whatever the tone of the backdrop: those of the mockups' palette.
@Suppress("MagicNumber")
internal object DoodleLayout {
    /** The width and height of the frame the drawings are placed on. */
    const val WIDTH = 390f
    const val HEIGHT = 844f

    /** The foods drawn in a line: apples, leaves, fish, drops, sparkles, chilis, carrots, a spoon, a heart, a bowl. */
    val doodles = listOf(
        Doodle(
            size = 30.0f,
            x = 18.0f,
            y = 70.0f,
            alpha = 0.45f,
            rotation = -12.0f,
            path = "M5.0,14a7,7 0 1,0 14.0,0a7,7 0 1,0 -14.0,0 M12 7V4M12 7l-3-2M12 7l3-2",
        ),
        Doodle(
            size = 32.0f,
            x = 330.0f,
            y = 96.0f,
            alpha = 0.45f,
            rotation = 20.0f,
            path = "M5 19C5 10 11 5 19 5c0 8-5 14-14 14z M5 19l8-8",
        ),
        Doodle(
            size = 36.0f,
            x = 300.0f,
            y = 196.0f,
            alpha = 0.45f,
            rotation = -8.0f,
            path = "M3 12c3-5 10-5 13 0-3 5-10 5-13 0z M16 12l5-4v8z",
            dot =
            8.0f to 11.0f,
        ),
        Doodle(
            size = 26.0f,
            x = 28.0f,
            y = 196.0f,
            alpha = 0.45f,
            rotation = 14.0f,
            path = "M12 3c-4 0-7 6-7 11a7 7 0 0 0 14 0c0-5-3-11-7-11z",
        ),
        Doodle(
            size = 16.0f,
            x = 92.0f,
            y = 40.0f,
            alpha = 0.45f,
            rotation = 0.0f,
            path = "M12 3l2 7 7 2-7 2-2 7-2-7-7-2 7-2z",
        ),
        Doodle(
            size = 12.0f,
            x = 268.0f,
            y = 30.0f,
            alpha = 0.45f,
            rotation = 0.0f,
            path = "M12 3l2 7 7 2-7 2-2 7-2-7-7-2 7-2z",
        ),
        Doodle(
            size = 34.0f,
            x = 334.0f,
            y = 290.0f,
            alpha = 0.45f,
            rotation = -18.0f,
            path = "M4 15c5 4 13 2 16-8 M4 15c4 1 10-1 13-8 M20 7l1-2",
        ),
        Doodle(
            size = 28.0f,
            x = 6.0f,
            y = 244.0f,
            alpha = 0.45f,
            rotation = 10.0f,
            path = "M5 20l9-9a3 3 0 0 1 4 4l-9 9 M5 20l3-6 M17 8l3-4M17 8l4-1",
        ),
        Doodle(
            size = 26.0f,
            x = 352.0f,
            y = 420.0f,
            alpha = 0.36f,
            rotation = 24.0f,
            path = "M8.5,6.5a3.5,4.5 0 1,0 7.0,0a3.5,4.5 0 1,0 -7.0,0 M12 11v10",
        ),
        Doodle(
            size = 22.0f,
            x = 14.0f,
            y = 450.0f,
            alpha = 0.36f,
            rotation = -10.0f,
            path = "M12 20s-7-4.5-7-10a4 4 0 0 1 7-2.5A4 4 0 0 1 19 10c0 5.5-7 10-7 10z",
        ),
        Doodle(
            size = 30.0f,
            x = 340.0f,
            y = 560.0f,
            alpha = 0.36f,
            rotation = 6.0f,
            path = "M4 11h16v3a6 6 0 0 1-6 6h-4a6 6 0 0 1-6-6z M9 7c0-1.5 1-1.5 1-3M14 7c0-1.5 1-1.5 1-3",
        ),
        Doodle(
            size = 26.0f,
            x = 12.0f,
            y = 600.0f,
            alpha = 0.36f,
            rotation = -30.0f,
            path = "M5 19C5 10 11 5 19 5c0 8-5 14-14 14z M5 19l8-8",
        ),
        Doodle(
            size = 24.0f,
            x = 332.0f,
            y = 680.0f,
            alpha = 0.36f,
            rotation = 8.0f,
            path = "M5.0,14a7,7 0 1,0 14.0,0a7,7 0 1,0 -14.0,0 M12 7V4M12 7l-3-2M12 7l3-2",
        ),
        Doodle(
            size = 14.0f,
            x = 28.0f,
            y = 690.0f,
            alpha = 0.36f,
            rotation = 0.0f,
            path = "M12 3l2 7 7 2-7 2-2 7-2-7-7-2 7-2z",
        ),
        Doodle(
            size = 26.0f,
            x = 150.0f,
            y = 712.0f,
            alpha = 0.36f,
            rotation = 12.0f,
            path = "M3 12c3-5 10-5 13 0-3 5-10 5-13 0z M16 12l5-4v8z",
            dot =
            8.0f to 11.0f,
        ),
        Doodle(
            size = 20.0f,
            x = 250.0f,
            y = 724.0f,
            alpha = 0.36f,
            rotation = -14.0f,
            path = "M12 3c-4 0-7 6-7 11a7 7 0 0 0 14 0c0-5-3-11-7-11z",
        ),
    )

    /** The confetti around the mascot, at the top of the screen. */
    val confetti = listOf(
        Confetti(x = 76.0f, y = 301.0f, width = 7.0f, height = 12.0f, color = Color(0xFF16A34A), rotation = 32.0f),
        Confetti(x = 238.0f, y = 251.0f, width = 6.0f, height = 6.0f, color = Color(0xFFFBBF24)),
        Confetti(x = 257.0f, y = 24.0f, width = 6.0f, height = 6.0f, color = Color(0xFF3B82F6)),
        Confetti(x = 364.0f, y = 238.0f, width = 6.0f, height = 6.0f, color = Color(0xFFEF4444)),
        Confetti(x = 170.0f, y = 25.0f, width = 6.0f, height = 6.0f, color = Color(0xFF16A34A)),
        Confetti(x = 203.0f, y = 120.0f, width = 8.0f, height = 8.0f, color = Color(0xFF3B82F6)),
        Confetti(x = 261.0f, y = 293.0f, width = 7.0f, height = 12.0f, color = Color(0xFFF59E0B), rotation = 44.0f),
        Confetti(x = 120.0f, y = 245.0f, width = 7.0f, height = 12.0f, color = Color(0xFFEF4444), rotation = 2.0f),
        Confetti(x = 292.0f, y = 61.0f, width = 8.0f, height = 8.0f, color = Color(0xFFF59E0B)),
        Confetti(x = 69.0f, y = 180.0f, width = 8.0f, height = 8.0f, color = Color(0xFFFBBF24)),
        Confetti(x = 267.0f, y = 107.0f, width = 8.0f, height = 8.0f, color = Color(0xFFEF4444)),
        Confetti(x = 266.0f, y = 211.0f, width = 7.0f, height = 12.0f, color = Color(0xFF22C55E), rotation = 4.0f),
        Confetti(x = 214.0f, y = 222.0f, width = 7.0f, height = 12.0f, color = Color(0xFFFBBF24), rotation = 22.0f),
        Confetti(x = 367.0f, y = 201.0f, width = 6.0f, height = 6.0f, color = Color(0xFF16A34A)),
    )
}
