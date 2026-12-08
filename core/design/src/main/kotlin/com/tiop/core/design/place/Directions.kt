package com.tiop.core.design.place

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.tiop.core.engine.place.Place

/** Opens the maps app of the phone on the [place], with its name, for the user to find the way. */
fun Context.openDirections(place: Place) {
    val position = "${place.position.latitude},${place.position.longitude}"
    val uri = Uri.parse("geo:$position?q=$position(${Uri.encode(place.name)})")
    startActivity(Intent(Intent.ACTION_VIEW, uri))
}
