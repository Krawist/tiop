package com.tiop.feature.recipes.importing

/**
 * What the user asks Tiop to import: a link, or a photo of a printed recipe.
 *
 * @property link The address of a web page or a video; `null` for a photo.
 * @property imageUri The content address of the photo, as another app shared it; `null` for a link.
 */
data class ImportRequest(val link: String?, val imageUri: String?)
