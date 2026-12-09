package com.tiop.core.data.catalogue

import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/** Default implementation for [AppLanguage]. */
@Singleton
internal class AppLanguageImpl @Inject constructor() : AppLanguage {
    // Read each time, so that a change of the phone's language shows at once.
    override val code: String
        get() = Locale.getDefault().language.takeIf { it == ENGLISH } ?: FRENCH

    private companion object {
        const val ENGLISH = "en"
        const val FRENCH = "fr"
    }
}
