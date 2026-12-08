package com.tiop.core.engine.normalize

/** How a unit of a recipe line turns into grams. */
internal enum class UnitKind {
    /** A weight: grams directly. */
    Mass,

    /** A volume: millilitres times the density of the ingredient. */
    Volume,

    /** A count: pieces times the weight of one piece of the ingredient. */
    Piece,

    /** A can: cans times the weight of a can of the ingredient. */
    Can,
}
