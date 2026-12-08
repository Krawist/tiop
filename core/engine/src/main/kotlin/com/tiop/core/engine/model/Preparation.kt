package com.tiop.core.engine.model

import kotlinx.serialization.Serializable

/** How an ingredient goes into a dish, which an exclusion may target: « no raw onion » still allows cooked onion. */
@Serializable
enum class Preparation {
    Raw,
    Cooked,
}
