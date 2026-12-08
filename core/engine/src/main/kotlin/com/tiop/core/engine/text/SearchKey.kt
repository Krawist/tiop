package com.tiop.core.engine.text

import java.text.Normalizer

/** Returns [text] in lower case and without accents, so a search for « ndole » finds « Ndolé ». */
fun searchKey(text: String): String =
    Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD).replace(Regex("""\p{M}"""), "")
