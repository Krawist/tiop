package com.tiop.core.ai

/** A kind of AI work, which decides the providers that can do it. */
enum class AiCapability {
    /** Text and images: matching ingredients, writing a sentence, reading a dictation, recognizing a dish. */
    TextAndImages,

    /** Reading a YouTube video: only Gemini takes a video; Claude can read its title and description. */
    YouTubeVideo,
}
