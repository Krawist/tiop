package com.tiop.core.sources.commons

// Creative Commons Attribution or Attribution-ShareAlike, of any version and country, such as « cc by sa 3.0 igo ».
private val FreeCreativeCommons = Regex("""cc by( sa)?( \d+(\.\d+)?)?( [a-z]+)*""")
private val Separators = Regex("""[-_\s]+""")

/**
 * Returns whether a photo under the licence named [shortName], such as « CC BY-SA 4.0 », may be shown with its
 * credit: CC0, the public domain, CC BY and CC BY-SA. Licences that forbid a commercial use or a change are not.
 */
internal fun isFreeLicence(shortName: String): Boolean {
    val key = shortName.lowercase().replace(Separators, " ").trim()
    return key == "cc0" ||
        key.startsWith("cc0 ") ||
        key.startsWith("public domain") ||
        key == "pd" ||
        key.startsWith("pd ") ||
        FreeCreativeCommons.matches(key)
}
