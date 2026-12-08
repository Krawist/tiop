package com.tiop.core.engine.plan

/**
 * What the user chose for a day of the plan, in place of the proposal.
 *
 * @property kind What they will do.
 * @property dishId The dish to cook or to buy; `null` when someone else cooks.
 */
data class PlanChoice(val kind: PlanKind, val dishId: String?)
