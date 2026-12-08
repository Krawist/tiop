package com.tiop.feature.recipes.importing

/** What is imported, which says what Tiop is reading. */
internal enum class ImportKind {
    /** A YouTube video. */
    Video,

    /** A web page. */
    Page,

    /** A photo of a printed recipe. */
    Photo,
}
