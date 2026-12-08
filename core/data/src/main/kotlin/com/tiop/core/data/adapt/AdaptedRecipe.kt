package com.tiop.core.data.adapt

import com.tiop.core.engine.source.RawRecipe

/**
 * A recipe the model rewrote for a wish.
 *
 * @property recipe The new recipe, its lines as the model wrote them.
 * @property changes What changed, in short sentences, such as « Le piment est retiré ».
 */
data class AdaptedRecipe(val recipe: RawRecipe, val changes: List<String>)
