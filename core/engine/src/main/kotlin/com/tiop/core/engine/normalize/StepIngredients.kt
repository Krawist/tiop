package com.tiop.core.engine.normalize

/** Finds which ingredient lines a step of a recipe uses, to show them with the step in the cooking mode. */
interface StepIngredients {
    /**
     * Reads the [step], such as « Add the tuna and the spinach », and returns the positions in [lines] of the
     * ingredient lines whose ingredient it names, in the order of the lines.
     */
    fun linesOf(step: String, lines: List<String>): List<Int>
}
