package com.tiop.core.design.mascot

/** A short reaction of Tiop to what the user does, played once by [TiopMascot]. */
enum class MascotReaction {
    /** Nothing: Tiop only blinks and glances. */
    None,

    /** One handle rises and waves twice: hello, on the welcome or after a few days away. */
    Wave,

    /** Two hops with the eyes closed in a smile and a handle up: a meal logged, a recipe finished. */
    Cheer,

    /** The eyes closed in a smile while the steam rises: the end of the cooking. */
    Proud,

    /** The eyes go from one side to the other: looking for an idea. */
    Think,
}
