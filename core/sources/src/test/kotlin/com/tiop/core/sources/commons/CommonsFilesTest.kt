package com.tiop.core.sources.commons

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import org.junit.jupiter.api.Test

internal class CommonsFilesTest {
    @Test
    fun `should read each file with its image, page, author and licence, without markup`() {
        // given
        val answer = """
            {"query": {"pages": [{
              "title": "File:Injera 1.jpg", "index": 4,
              "imageinfo": [{
                "thumburl": "https://thumb.wikimedia.org/injera.jpg/800px-injera.jpg?utm_source=commons",
                "url": "https://upload.wikimedia.org/injera.jpg?utm_source=commons",
                "descriptionurl": "https://commons.wikimedia.org/wiki/File:Injera_1.jpg",
                "mime": "image/jpeg",
                "extmetadata": {
                  "ImageDescription": {"value": "<p>Injera &amp; wot</p>"},
                  "Artist": {"value": "<a href=\"//commons.wikimedia.org/wiki/User:Edsel\">Edsel  Little</a>"},
                  "LicenseShortName": {"value": "CC BY-SA 2.0"}
                }
              }]
            }]}}
        """

        // when
        val files = commonsFilesOf(answer)

        // then
        files shouldContainExactly listOf(
            CommonsFile(
                title = "File:Injera 1.jpg",
                description = "Injera & wot",
                mime = "image/jpeg",
                imageUrl = "https://thumb.wikimedia.org/injera.jpg/800px-injera.jpg",
                pageUrl = "https://commons.wikimedia.org/wiki/File:Injera_1.jpg",
                author = "Edsel Little",
                licence = "CC BY-SA 2.0",
                rank = 4,
            ),
        )
    }

    @Test
    fun `should read a file without metadata with no author nor licence`() {
        // given
        val answer = """
            {"query": {"pages": [{
              "title": "File:Koki.png", "index": 1,
              "imageinfo": [{
                "url": "https://upload.wikimedia.org/koki.png",
                "descriptionurl": "https://commons.wikimedia.org/wiki/File:Koki.png",
                "mime": "image/png"
              }]
            }]}}
        """

        // when
        val files = commonsFilesOf(answer)

        // then
        files shouldContainExactly listOf(
            CommonsFile(
                title = "File:Koki.png",
                description = "",
                mime = "image/png",
                imageUrl = "https://upload.wikimedia.org/koki.png",
                pageUrl = "https://commons.wikimedia.org/wiki/File:Koki.png",
                author = null,
                licence = "",
                rank = 1,
            ),
        )
    }

    @Test
    fun `should read no file from an answer without results`() {
        // when
        val files = commonsFilesOf("""{"batchcomplete": true}""")

        // then
        files.shouldBeEmpty()
    }
}
