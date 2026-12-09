package com.tiop.core.sources.commons

import com.tiop.core.engine.model.PhotoCredit

/**
 * A photo found for a dish.
 *
 * @property url The image, scaled to 800 pixels wide at most.
 * @property credit Who took it, its licence and its page.
 */
data class FoundPhoto(val url: String, val credit: PhotoCredit)
