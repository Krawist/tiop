package com.tiop.core.engine.meal

/**
 * How big a portion the user ate, as « Enregistrer un repas » asks it.
 *
 * @property factor The portion compared with the usual one.
 */
enum class PortionSize(val factor: Double) {
    Small(factor = 0.75),
    Normal(factor = 1.0),
    Large(factor = 1.5),
}
