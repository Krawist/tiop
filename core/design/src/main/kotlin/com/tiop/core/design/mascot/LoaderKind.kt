package com.tiop.core.design.mascot

/** What Tiop is waiting for, which sets how the mascot moves in [TiopLoader]. */
enum class LoaderKind {
    /** The AI is thinking, such as for a suggestion: the eyes look up and steam rises. */
    Thinking,

    /** A photo is being recognized: the eyes sweep the plate while the pot changes colour. */
    Recognizing,

    /** Something is cooking: the lid lifts with the steam. */
    Cooking,

    /** A recipe is being imported: a handle leaves to stir, then comes back. */
    Importing,

    /** Any other wait: the pot breathes and blinks. */
    Waiting,
}
