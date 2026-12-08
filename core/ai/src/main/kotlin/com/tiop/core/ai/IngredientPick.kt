package com.tiop.core.ai

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonPropertyDescription

/**
 * The model's answer to [IngredientMatcher]: its JSON schema is what Claude must follow.
 *
 * @property number The number of the chosen candidate, from 1; 0 when none fits.
 */
internal data class IngredientPick @JsonCreator constructor(
    @get:JsonProperty("number")
    @get:JsonPropertyDescription("The number of the food the line names, or 0 when none of them fits")
    @param:JsonProperty("number")
    val number: Int,
)
