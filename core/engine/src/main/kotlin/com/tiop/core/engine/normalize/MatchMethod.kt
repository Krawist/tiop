package com.tiop.core.engine.normalize

/** How a recipe line was matched to an ingredient. */
enum class MatchMethod {
    /** By a name of the alias table. */
    Alias,

    /** By the model, among a few candidates. */
    Model,

    /** By a person. */
    Manual,

    /** A line that brings no nutrient, such as water. */
    Ignored,

    /** Not matched: the line stays as text and the dish's nutrition is unknown. */
    None,
}
