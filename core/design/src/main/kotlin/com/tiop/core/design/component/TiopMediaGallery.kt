package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val PhotoHeight = 220.dp
private val PlayButtonSize = 56.dp
private val DotSize = 6.dp
private val SelectedDotWidth = 18.dp
private val CounterHeight = 28.dp

// The counter and the dots sit on the photo: ink at 60 % behind white, white at 60 % for the dots not selected.
private const val COUNTER_ALPHA = 0.6f
private const val DOT_ALPHA = 0.6f

/**
 * The pictures at the top of a recipe, 220 dp high, swiped from left to right: the video first, then the photos. The
 * position shows as « 2 / 4 » at the top right and as dots at the bottom, the current one longer. Touching the play
 * button of the video opens it with [onPlayVideo]. With one picture, there is nothing to swipe.
 *
 * @param videoLabel What TalkBack says of the play button, such as « Vidéo ».
 */
@Composable
fun TiopMediaGallery(
    items: List<GalleryItem>,
    videoLabel: String,
    onPlayVideo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pager = rememberPagerState { items.size.coerceAtLeast(1) }
    val shape = RoundedCornerShape(TiopRadius.large)
    Box(modifier = modifier.fillMaxWidth().height(PhotoHeight).clip(shape)) {
        HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
            val item = items.getOrNull(page) ?: GalleryItem(photoUrl = null, video = false)
            Box(modifier = Modifier.fillMaxSize()) {
                TiopRecipeMedia(photoUrl = item.photoUrl, shape = shape, modifier = Modifier.fillMaxSize())
                if (item.video) {
                    CookButton(
                        size = PlayButtonSize,
                        contentDescription = videoLabel,
                        onClick = onPlayVideo,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }
        }
        if (items.size > 1) {
            Counter(
                text = "${pager.currentPage + 1} / ${items.size}",
                modifier = Modifier.align(Alignment.TopEnd),
            )
            Dots(count = items.size, selected = pager.currentPage, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}

/** Draws the position of the picture shown, such as « 2 / 4 », in a dark pill. */
@Composable
private fun Counter(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(TiopSpacing.space3)
            .height(CounterHeight)
            .background(TiopTheme.palette.ink.copy(alpha = COUNTER_ALPHA), CircleShape)
            .padding(horizontal = TiopSpacing.space2),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = TiopTheme.type.pill, color = Color.White)
    }
}

/** Draws one dot per picture, the [selected] one longer. */
@Composable
private fun Dots(count: Int, selected: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(bottom = TiopSpacing.space3),
        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space1),
    ) {
        repeat(count) { index ->
            Box(
                modifier = Modifier
                    .height(DotSize)
                    .width(if (index == selected) SelectedDotWidth else DotSize)
                    .background(Color.White.copy(alpha = if (index == selected) 1f else DOT_ALPHA), CircleShape),
            )
        }
    }
}

@Preview
@Composable
private fun TiopMediaGalleryPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopMediaGallery(
                items = listOf(GalleryItem(photoUrl = null, video = true), GalleryItem(photoUrl = null, video = false)),
                videoLabel = "Vidéo",
                onPlayVideo = {},
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
