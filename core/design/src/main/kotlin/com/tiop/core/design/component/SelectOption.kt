package com.tiop.core.design.component

/**
 * One choice of a [TiopSingleSelectSheet].
 *
 * @property value What choosing the option selects.
 * @property title Name of the option.
 * @property subtitle What the option means, under its name; `null` for none.
 * @property enabled Whether it can be chosen; a disabled option is faded and cannot be touched.
 */
data class SelectOption<T>(val value: T, val title: String, val subtitle: String? = null, val enabled: Boolean = true)
