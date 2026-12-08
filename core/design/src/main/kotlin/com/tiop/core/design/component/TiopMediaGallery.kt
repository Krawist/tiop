package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val PhotoHeight = 220.dp
private val ThumbnailHeight = 56.dp
private val ThumbnailRadius = 12.dp
private val SelectedBorder = 2.dp
private val PlayButtonSize = 56.dp
private val ThumbnailPlaySize = 18.dp
private val DotSize = 6.dp
private val SelectedDotWidth = 18.dp
private val CounterHeight = 28.dp
private const val MAX_THUMBNAILS = 4

// The counter and the dots sit on the photo: ink at 60 % behind white, white at 60 % for the dots not selected.
private const val COUNTER_ALPHA = 0.6f
private const val DOT_ALPHA = 0.6f

/**
 * The pictures at the top of a recipe: the selected one 220 dp high with its counter and its dots, then up to four
 * thumbnails, the video first, the selected one circled in terracotta. Touching the video opens it with [onPlayVideo].
 * With one picture, only the photo shows.
 *
 * @param videoLabel The word under the video thumbnail, such as « Vidéo ».
 */
@Composable
fun TiopMediaGallery(
    items: List<GalleryItem>,
    videoLabel: String,
    onPlayVideo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val shown = items.getOrNull(selected) ?: GalleryItem(photoUrl = null, video = false)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        Box(modifier = Modifier.fillMaxWidth().height(PhotoHeight)) {
            TiopRecipeMedia(
                photoUrl = shown.photoUrl,
                shape = RoundedCornerShape(TiopRadius.large),
                modifier = Modifier.fillMaxWidth().height(PhotoHeight),
            )
            if (shown.video) {
                CookButton(
                    size = PlayButtonSize,
                    contentDescription = videoLabel,
                    onClick = onPlayVideo,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            if (items.size > 1) {
                Counter(text = "${selected + 1} / ${items.size}", modifier = Modifier.align(Alignment.TopEnd))
                Dots(count = items.size, selected = selected, modifier = Modifier.align(Alignment.BottomCenter))
            }
        }
        if (items.size > 1) {
            Row(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
                items.take(MAX_THUMBNAILS).forEachIndexed { index, item ->
                    Thumbnail(
                        item = item,
                        selected = index == selected,
                        videoLabel = videoLabel,
                        onClick = { selected = index },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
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

/** Draws the thumbnail of [item], circled when [selected]; the video's shows a play triangle and [videoLabel]. */
@Composable
private fun Thumbnail(
    item: GalleryItem,
    selected: Boolean,
    videoLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(ThumbnailRadius)
    Box(
        modifier = modifier
            .height(ThumbnailHeight)
            .then(
                if (selected) Modifier.border(SelectedBorder, TiopTheme.palette.terracottaStrong, shape) else Modifier,
            )
            .clickable(role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        TiopRecipeMedia(
            photoUrl = item.photoUrl,
            shape = shape,
            modifier = Modifier.fillMaxWidth().height(ThumbnailHeight),
        )
        if (item.video) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    painter = painterResource(R.drawable.ic_play),
                    contentDescription = null,
                    tint = TiopTheme.palette.terracottaStrong,
                    modifier = Modifier.size(ThumbnailPlaySize),
                )
                Text(text = videoLabel, style = TiopTheme.type.tab, color = TiopTheme.inkMuted)
            }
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
