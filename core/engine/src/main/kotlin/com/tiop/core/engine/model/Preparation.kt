package com.tiop.core.engine.model

/** How an ingredient goes into a dish, which an exclusion may target: « no raw onion » still allows cooked onion. */
enum class Preparation {
    Raw,
    Cooked,
}
