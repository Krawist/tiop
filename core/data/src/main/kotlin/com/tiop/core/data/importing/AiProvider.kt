package com.tiop.core.data.importing

/** The provider of AI whose key an import needs. */
enum class AiProvider {
    /** Claude: pages without structured data and photos. */
    Claude,

    /** Gemini: YouTube videos. */
    Gemini,
}
