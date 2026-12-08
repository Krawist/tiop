package com.tiop.core.data.importing

import com.tiop.core.sources.http.HttpGetter
import com.tiop.core.sources.importing.PageReader
import com.tiop.core.sources.youtube.YouTubeFeed
import javax.inject.Inject

/**
 * What an import reads a link with, together.
 *
 * @property http Reads the web pages.
 * @property pages Reads their title, text and structured recipe.
 * @property feed Tells the YouTube links and reads their video.
 */
internal class ImportReaders @Inject constructor(val http: HttpGetter, val pages: PageReader, val feed: YouTubeFeed)
