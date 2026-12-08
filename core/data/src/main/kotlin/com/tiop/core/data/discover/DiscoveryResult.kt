package com.tiop.core.data.discover

/** What a search or a discovery on the sources gives. */
sealed interface DiscoveryResult {
    /**
     * The recipes found.
     *
     * @property dishIds Their dishes, kept aside until the user keeps one or cooks it; empty when none was found.
     */
    data class Found(val dishIds: List<String>) : DiscoveryResult

    /** The sources cannot be reached: only the recipes of the phone are there. */
    data object Offline : DiscoveryResult
}
