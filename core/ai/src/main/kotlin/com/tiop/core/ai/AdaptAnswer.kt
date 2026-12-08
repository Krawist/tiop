package com.tiop.core.ai

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonPropertyDescription

/**
 * A recipe Claude rewrote for a wish: its JSON schema is what Claude must follow.
 *
 * @property name The name of the new dish.
 * @property servings How many portions it makes.
 * @property totalMinutes How long it takes, in minutes; 0 when unknown.
 * @property ingredients The ingredient lines, with their quantities.
 * @property steps The steps, in order.
 * @property changes What changed from the original, in short sentences.
 */
internal data class AdaptAnswer @JsonCreator constructor(
    @get:JsonProperty("name")
    @get:JsonPropertyDescription("The name of the new dish, in French")
    @param:JsonProperty("name")
    val name: String,
    @get:JsonProperty("servings")
    @get:JsonPropertyDescription("How many portions it makes")
    @param:JsonProperty("servings")
    val servings: Int,
    @get:JsonProperty("totalMinutes")
    @get:JsonPropertyDescription("Its total time in minutes, 0 when unknown")
    @param:JsonProperty("totalMinutes")
    val totalMinutes: Int,
    @get:JsonProperty("ingredients")
    @get:JsonPropertyDescription(
        "Every ingredient line with its quantity and unit, in French, such as « 500 g de boeuf »",
    )
    @param:JsonProperty("ingredients")
    val ingredients: List<String>,
    @get:JsonProperty("steps")
    @get:JsonPropertyDescription("The steps, in order, short, in French")
    @param:JsonProperty("steps")
    val steps: List<String>,
    @get:JsonProperty("changes")
    @get:JsonPropertyDescription("What changed from the original, in one to four short French sentences")
    @param:JsonProperty("changes")
    val changes: List<String>,
)
