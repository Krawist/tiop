package com.tiop.core.data.importing

/** How far an import went, in the order the user sees it. */
enum class ImportStep {
    /** The page, the video or the photo was read. */
    Found,

    /** It holds a recipe, with its ingredients and steps. */
    Recipe,

    /** Its lines were matched to the foods, in grams for one person. */
    Lines,

    /** It is saved, with its nutrition. */
    Saved,
}
