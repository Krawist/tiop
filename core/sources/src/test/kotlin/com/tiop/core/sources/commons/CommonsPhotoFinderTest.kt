package com.tiop.core.sources.commons

import com.tiop.core.engine.model.PhotoCredit
import com.tiop.core.sources.http.FakeHttpGetter
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class CommonsPhotoFinderTest {
    @Nested
    inner class Find {
        @Test
        fun `should take the free image of food whose title names the dish, but a refused one`() = runTest {
            // given
            val http = FakeHttpGetter(
                mapOf(
                    "https://commons.wikimedia.org/w/api.php?action=query&format=json&formatversion=2" +
                        "&generator=search&gsrnamespace=6&gsrlimit=20&gsrsearch=Injera+filetype%3Abitmap" +
                        "&prop=imageinfo&iiprop=url%7Cmime%7Cextmetadata&iiurlwidth=800" +
                        "&iiextmetadatafilter=Artist%7CLicenseShortName%7CImageDescription" to """
                        {"query": {"pages": [
                          ${page(title = "File:Market.jpg", index = 1, description = "Injera served at the market")},
                          ${page(title = "File:Injera NC.jpg", index = 2, licence = "CC BY-NC 2.0")},
                          ${page(title = "File:Injera.tif", index = 3, mime = "image/tiff")},
                          ${page(title = "File:Injera hotel.jpg", index = 4, description = "A hotel")},
                          ${page(title = "File:Injera 1.jpg", index = 5)},
                          ${page(title = "File:Injera 2.jpg", index = 6)}
                        ]}}
                    """,
                ),
            )

            // when
            val photo = CommonsPhotoFinder(
                http = http,
                refused = setOf("https://commons.wikimedia.org/wiki/File:Injera 1.jpg"),
            ).find(listOf("Injera"))

            // then
            photo.shouldNotBeNull() shouldBeEqualToComparingFields FoundPhoto(
                url = "https://upload.wikimedia.org/File:Injera 2.jpg",
                credit = PhotoCredit(
                    author = "my-author",
                    licence = "CC BY-SA 4.0",
                    url = "https://commons.wikimedia.org/wiki/File:Injera 2.jpg",
                ),
            )
        }

        @Test
        fun `should search the next name when the first finds no photo of the dish`() = runTest {
            // given
            val http = FakeHttpGetter(
                mapOf(
                    "https://commons.wikimedia.org/w/api.php?action=query&format=json&formatversion=2" +
                        "&generator=search&gsrnamespace=6&gsrlimit=20&gsrsearch=Kondre+filetype%3Abitmap" +
                        "&prop=imageinfo&iiprop=url%7Cmime%7Cextmetadata&iiurlwidth=800" +
                        "&iiextmetadatafilter=Artist%7CLicenseShortName%7CImageDescription" to
                        """{"query": {"pages": [${page(title = "File:Plantains.jpg", index = 1)}]}}""",
                    "https://commons.wikimedia.org/w/api.php?action=query&format=json&formatversion=2" +
                        "&generator=search&gsrnamespace=6&gsrlimit=20&gsrsearch=Plantain+kondre+filetype%3Abitmap" +
                        "&prop=imageinfo&iiprop=url%7Cmime%7Cextmetadata&iiurlwidth=800" +
                        "&iiextmetadatafilter=Artist%7CLicenseShortName%7CImageDescription" to
                        """{"batchcomplete": true}""",
                ),
            )

            // when
            val photo = CommonsPhotoFinder(http = http, refused = emptySet()).find(listOf("Kondre", "Plantain kondre"))

            // then
            photo.shouldBeNull()
            http.requested.map { it.substringAfter("gsrsearch=").substringBefore("&") } shouldContainExactly listOf(
                "Kondre+filetype%3Abitmap",
                "Plantain+kondre+filetype%3Abitmap",
            )
        }

        /** Returns one page of a search answer: the file [title] with its [mime], [licence] and [description]. */
        private fun page(
            title: String,
            index: Int,
            mime: String = "image/jpeg",
            licence: String = "CC BY-SA 4.0",
            description: String = "Ethiopian bread",
        ) = """
            {"title": "$title", "index": $index, "imageinfo": [{
              "thumburl": "https://upload.wikimedia.org/$title",
              "descriptionurl": "https://commons.wikimedia.org/wiki/$title",
              "mime": "$mime", "extmetadata": {"ImageDescription": {"value": "$description"},
              "Artist": {"value": "my-author"}, "LicenseShortName": {"value": "$licence"}}
            }]}
        """
    }
}
