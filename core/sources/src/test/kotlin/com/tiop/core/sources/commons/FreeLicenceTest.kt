package com.tiop.core.sources.commons

import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

internal class FreeLicenceTest {
    @ParameterizedTest
    @ValueSource(
        strings = [
            "CC0", "CC0 1.0", "Public domain", "PD", "CC BY 2.0", "CC BY-SA 4.0", "CC BY-SA 3.0 de", "CC-BY-SA-3.0",
            "CC BY-SA 3.0 IGO", "CC BY 4.0",
        ],
    )
    fun `should take a free licence`(licence: String) {
        // when
        val free = isFreeLicence(licence)

        // then
        free.shouldBeTrue()
    }

    @ParameterizedTest
    @ValueSource(strings = ["CC BY-NC 2.0", "CC BY-ND 4.0", "CC BY-NC-SA 3.0", "GFDL", "Attribution", ""])
    fun `should refuse a licence that is not free or not known`(licence: String) {
        // when
        val free = isFreeLicence(licence)

        // then
        free.shouldBeFalse()
    }
}
