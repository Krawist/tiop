package com.tiop.core.design.component

/**
 * One picture of a [TiopMediaGallery].
 *
 * @property photoUrl The photo, or the picture of the video; `null` for none.
 * @property video Whether it is the video of the recipe, which opens when touched.
 */
data class GalleryItem(val photoUrl: String?, val video: Boolean)
