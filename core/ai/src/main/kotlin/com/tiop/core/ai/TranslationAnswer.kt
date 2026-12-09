package com.tiop.core.ai

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonPropertyDescription

/**
 * A recipe Claude translated: its JSON schema is what Claude must follow.
 *
 * @property language The language the recipe is written in, as an ISO 639-1 code such as « en ».
 * @property frenchName The name of the dish in French.
 * @property frenchLines The ingredient lines in French, one for each line and in their order.
 * @property frenchSteps The steps in French, one for each step and in their order.
 * @property englishName The name of the dish in English.
 * @property englishLines The ingredient lines in English, one for each line and in their order.
 * @property englishSteps The steps in English, one for each step and in their order.
 */
internal data class TranslationAnswer @JsonCreator constructor(
    @get:JsonProperty("language")
    @get:JsonPropertyDescription("The language the recipe is written in, as a two-letter code such as en or fr")
    @param:JsonProperty("language")
    val language: String,
    @get:JsonProperty("frenchName")
    @get:JsonPropertyDescription("The name of the dish in French, keeping a local name such as Ndolé as it is")
    @param:JsonProperty("frenchName")
    val frenchName: String,
    @get:JsonProperty("frenchLines")
    @get:JsonPropertyDescription("Every ingredient line in French, one for each line of the recipe, in order")
    @param:JsonProperty("frenchLines")
    val frenchLines: List<String>,
    @get:JsonProperty("frenchSteps")
    @get:JsonPropertyDescription("Every step in French, one for each step of the recipe, in order")
    @param:JsonProperty("frenchSteps")
    val frenchSteps: List<String>,
    @get:JsonProperty("englishName")
    @get:JsonPropertyDescription("The name of the dish in English, keeping a local name such as Ndolé as it is")
    @param:JsonProperty("englishName")
    val englishName: String,
    @get:JsonProperty("englishLines")
    @get:JsonPropertyDescription("Every ingredient line in English, one for each line of the recipe, in order")
    @param:JsonProperty("englishLines")
    val englishLines: List<String>,
    @get:JsonProperty("englishSteps")
    @get:JsonPropertyDescription("Every step in English, one for each step of the recipe, in order")
    @param:JsonProperty("englishSteps")
    val englishSteps: List<String>,
)
