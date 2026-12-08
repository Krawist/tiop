package com.tiop.core.sources.share

import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class ShareCodecImplTest {
    private val codec = ShareCodecImpl()

    @Nested
    inner class Read {
        @Test
        fun `should read back what it wrote`() {
            // given
            val bundle = SharedBundle(
                version = 1,
                recipes = emptyList(),
                collections = listOf(SharedCollection(name = "Rapide", dishIds = listOf("my-dish-id"))),
                places = listOf(
                    SharedPlace(
                        name = "Chez Mama Rose",
                        latitude = 3.87,
                        longitude = 11.52,
                        opensAt = "07:00",
                        closesAt = null,
                    ),
                ),
            )

            // when
            val read = codec.read(codec.write(bundle))

            // then
            read.shouldNotBeNull() shouldBeEqualToComparingFields bundle
        }

        @Test
        fun `should give nothing for a file that is not a Tiop file`() {
            // when
            val read = codec.read("""{"hello": "world"}""")

            // then
            read.shouldBeNull()
        }
    }
}
