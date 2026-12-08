package com.tiop.feature.recipes

/**
 * A search or a discovery on the sources.
 *
 * @property status Where it stands.
 * @property dishIds The dishes found, kept aside; empty until [status] is [OnlineStatus.Found].
 * @property discovery Whether it is « Découvrir », which opens the recipe found, rather than a search.
 */
internal data class OnlineSearch(val status: OnlineStatus, val dishIds: List<String>, val discovery: Boolean)
