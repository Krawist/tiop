package com.tiop.core.engine.model

import kotlinx.serialization.Serializable

/**
 * Who took the photo of a dish and under which licence it may be shown, when the photo comes from elsewhere than the
 * recipe, such as Wikimedia Commons.
 *
 * @property author The name of the author, as the photo's page credits them.
 * @property licence Its licence, such as « CC BY-SA 4.0 » or « Public domain ».
 * @property url The page of the photo, with its full credit.
 */
@Serializable
data class PhotoCredit(val author: String, val licence: String, val url: String)
