package com.tiop.core.sources.commons

/**
 * A file of Wikimedia Commons, as a search gives it.
 *
 * @property title Its title, such as « File:Injera 1.jpg ».
 * @property description Its description, without markup; empty when it has none.
 * @property mime Its type, such as « image/jpeg ».
 * @property imageUrl The image, scaled to 800 pixels wide at most.
 * @property pageUrl Its page on Commons.
 * @property author Who made it, without markup; `null` when the page does not say.
 * @property licence The short name of its licence, such as « CC BY-SA 2.0 »; empty when the page does not say.
 * @property rank Its place in the search, 1 for the best.
 */
internal data class CommonsFile(
    val title: String,
    val description: String,
    val mime: String,
    val imageUrl: String,
    val pageUrl: String,
    val author: String?,
    val licence: String,
    val rank: Int,
)
