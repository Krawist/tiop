package com.tiop.core.engine.normalize

import java.text.Normalizer

/** Returns the ingredient name [text] in lower case, without accents nor punctuation, words separated by one space. */
internal fun nameKey(text: String): String = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
    .replace(Regex("""\p{M}"""), "")
    .replace(Regex("""[^a-z0-9' -]"""), " ")
    .replace('-', ' ')
    .replace(Regex("""\s+"""), " ")
    .trim()

/** Returns the singulars the word or words [text] may have: without a final « es », « s » or « x ». */
internal fun singularsOf(text: String): List<String> =
    listOf("es", "s", "x").filter { text.endsWith(it) }.map { text.dropLast(it.length) }
