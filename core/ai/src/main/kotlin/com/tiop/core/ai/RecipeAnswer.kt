package com.tiop.core.ai

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonPropertyDescription

/**
 * A recipe as Claude reads it in a page or a photo: its JSON schema is what Claude must follow.
 *
 * @property isRecipe Whether the page or the photo holds one recipe.
 * @property name The name of the dish.
 * @property servings How many portions it makes; 0 when not said.
 * @property totalMinutes How long it takes, in minutes; 0 when not said.
 * @property ingredients The ingredient lines, with their quantities, as written.
 * @property steps The steps, in order.
 */
internal data class RecipeAnswer @JsonCreator constructor(
    @get:JsonProperty("isRecipe")
    @get:JsonPropertyDescription("Whether the content holds one recipe")
    @param:JsonProperty("isRecipe")
    val isRecipe: Boolean,
    @get:JsonProperty("name")
    @get:JsonPropertyDescription("The name of the dish, in the language of the content")
    @param:JsonProperty("name")
    val name: String,
    @get:JsonProperty("servings")
    @get:JsonPropertyDescription("How many portions it makes, 0 when not said")
    @param:JsonProperty("servings")
    val servings: Int,
    @get:JsonProperty("totalMinutes")
    @get:JsonPropertyDescription("Its total time in minutes, 0 when not said")
    @param:JsonProperty("totalMinutes")
    val totalMinutes: Int,
    @get:JsonProperty("ingredients")
    @get:JsonPropertyDescription("Every ingredient line with its quantity and unit, as written")
    @param:JsonProperty("ingredients")
    val ingredients: List<String>,
    @get:JsonProperty("steps")
    @get:JsonPropertyDescription("The steps, in order, short")
    @param:JsonProperty("steps")
    val steps: List<String>,
)
