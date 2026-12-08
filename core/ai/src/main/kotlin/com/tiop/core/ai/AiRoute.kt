package com.tiop.core.ai

/** The provider that does an AI work on this phone, the best one available first. */
enum class AiRoute {
    /** Claude, with the user's key. */
    Claude,

    /** Gemini, with the user's key, for YouTube videos only. */
    Gemini,

    /** No model: the work falls back to structured sources, matching without a model and manual entry. */
    None,
}
