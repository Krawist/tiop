package com.tiop.core.design.mascot

import androidx.compose.ui.graphics.Color

/**
 * The colours of the mascot in one mood.
 *
 * @property body The pot, the eyes' lids and the handles.
 * @property lid The rim of the pot.
 * @property mouth The mouth and closed eyes, ink on a light body and white on a dark one.
 * @property eyeWhite The whites of the open eyes.
 * @property pupil The pupils and the raised eyebrow.
 * @property steam The puffs of steam above the pot.
 */
internal data class MascotColors(
    val body: Color,
    val lid: Color,
    val mouth: Color,
    val eyeWhite: Color,
    val pupil: Color,
    val steam: Color,
)
