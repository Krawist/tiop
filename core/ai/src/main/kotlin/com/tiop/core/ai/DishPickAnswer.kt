package com.tiop.core.ai

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonPropertyDescription

/**
 * Claude's answer about the photo of a plate: its JSON schema is what Claude must follow.
 *
 * @property choice The number of the dish it sees, from 1; 0 when none of the list is.
 * @property confidence How sure it is: « high », « medium » or « none ».
 * @property alternative The number of the second dish it may be; 0 for none.
 */
internal data class DishPickAnswer @JsonCreator constructor(
    @get:JsonProperty("choice")
    @get:JsonPropertyDescription("The number of the dish in the photo, or 0 when it is none of them")
    @param:JsonProperty("choice")
    val choice: Int,
    @get:JsonProperty("confidence")
    @get:JsonPropertyDescription("How sure you are: high, medium or none")
    @param:JsonProperty("confidence")
    val confidence: String,
    @get:JsonProperty("alternative")
    @get:JsonPropertyDescription("The number of a second dish it may be, or 0")
    @param:JsonProperty("alternative")
    val alternative: Int,
)
