package com.tiop.core.engine.model

import kotlinx.serialization.Serializable

/**
 * One step of a recipe.
 *
 * @property text What to do, such as « Fais revenir l'oignon cinq minutes. ».
 * @property durationSeconds How long the step lasts, for its timer; `null` when it has no duration.
 */
@Serializable
data class DishStep(val text: String, val durationSeconds: Int?)
