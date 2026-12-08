package com.tiop.core.design.share

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

private const val FOLDER = "shared"
private const val EXTENSION = ".tiop.json"
private const val TYPE = "application/json"
private val Unsafe = Regex("""[^\p{L}\p{N}]+""")

/**
 * Sends the Tiop file of [text], named after [name], through the share sheet of Android: WhatsApp, Bluetooth, an
 * e-mail. The friend opens it with Tiop.
 */
fun Context.sendTiopFile(text: String, name: String) {
    val folder = File(cacheDir, FOLDER).apply { mkdirs() }
    val file = File(folder, name.replace(Unsafe, "-").trim('-').ifEmpty { "tiop" } + EXTENSION)
    file.writeText(text)
    val uri = FileProvider.getUriForFile(this, "$packageName.files", file)
    val send = Intent(Intent.ACTION_SEND)
        .setType(TYPE)
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    startActivity(Intent.createChooser(send, null))
}
