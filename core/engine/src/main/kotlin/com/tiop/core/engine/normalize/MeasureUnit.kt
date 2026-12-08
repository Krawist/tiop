package com.tiop.core.engine.normalize

/**
 * A unit a recipe line may use.
 *
 * @property names How recipes write it, in lower case, singular and plural, English and French.
 * @property kind How it turns into grams.
 * @property amount Grams of one unit for a mass, millilitres for a volume, 1 for a piece or a can.
 */
internal data class MeasureUnit(val names: List<String>, val kind: UnitKind, val amount: Double)
