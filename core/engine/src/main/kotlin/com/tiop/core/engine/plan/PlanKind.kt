package com.tiop.core.engine.plan

/** What a day of the plan asks of the user. */
enum class PlanKind {
    /** Cook a dish, for one day or more. */
    Cook,

    /** Eat the leftovers of a dish cooked before. */
    Leftover,

    /** Someone else cooks: nothing to do. */
    SomeoneCooks,

    /** Buy the dish at a place. */
    Buy,

    /** Already eaten: what was logged. */
    Eaten,
}
