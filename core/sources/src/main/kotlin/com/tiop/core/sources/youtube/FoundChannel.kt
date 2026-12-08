package com.tiop.core.sources.youtube

/**
 * A YouTube channel found from what the user pasted.
 *
 * @property id Its channel ID, such as « UCxxxx ».
 * @property name Its name, as its feed gives it.
 */
data class FoundChannel(val id: String, val name: String)
