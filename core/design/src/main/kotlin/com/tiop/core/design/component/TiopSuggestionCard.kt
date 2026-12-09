package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.LocalAccent
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

private val MediaHeight = 168.dp
private val BadgeHeight = 28.dp
private val BadgeInset = 12.dp
private val BadgePadding = 10.dp
private val ClockSize = 14.dp
private val TitleGap = 4.dp
private val CardElevation = 1.dp

// The time on the photo is white on ink at 60 %, readable on any photo.
private const val META_BACKGROUND_ALPHA = 0.6f

/**
 * The card of the day: the photo of the dish with the [content]'s label and time on it, then the dish, why Tiop
 * suggests it, the optional [highlights] (such as two status pills) and [detail] (such as a [TiopPlaceBox]), and the
 * [primary] action beside its [secondary] alternative, or alone without one. Radius 24. Classic: a white card. Glass:
 * a glass surface. The label takes the soft colour of the mood of the day.
 */
@Composable
fun TiopSuggestionCard(
    content: SuggestionCardContent,
    primary: Pair<String, () -> Unit>,
    secondary: Pair<String, () -> Unit>?,
    modifier: Modifier = Modifier,
    highlights: (@Composable () -> Unit)? = null,
    detail: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(TiopRadius.large)
    val glass = TiopTheme.style == TiopStyle.Glass
    GlassSurface(
        shape = shape,
        modifier = modifier.fillMaxWidth(),
        blur = glass,
        elevation = if (glass) 0.dp else CardElevation,
    ) {
        Column(modifier = Modifier.fillMaxWidth().clip(shape)) {
            SuggestionMedia(content = content)
            Column(
                modifier = Modifier.fillMaxWidth().padding(
                    start = TiopSpacing.space4,
                    end = TiopSpacing.space4,
                    top = TiopSpacing.space3,
                    bottom = TiopSpacing.space4,
                ),
                verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(TitleGap)) {
                    Text(
                        text = content.title,
                        style = TiopTheme.type.sheetTitle,
                        color = TiopTheme.palette.ink,
                        modifier = Modifier.semantics { heading() },
                    )
                    content.sentence?.let {
                        Text(text = it, style = TiopTheme.type.bodySmall, color = TiopTheme.inkMuted)
                    }
                }
                highlights?.invoke()
                detail?.invoke()
                secondary?.let {
                    TiopButtonPair(
                        primary = primary.first,
                        onPrimary = primary.second,
                        secondary = it.first,
                        onSecondary = it.second,
                    )
                } ?: TiopPrimaryButton(text = primary.first, onClick = primary.second)
            }
        }
    }
}

/** Draws the photo of the dish of [content], with its label at the top left and its time at the bottom right. */
@Composable
private fun SuggestionMedia(content: SuggestionCardContent) {
    val accent = LocalAccent.current
    Box(modifier = Modifier.fillMaxWidth().height(MediaHeight)) {
        TiopRecipeMedia(
            photoUrl = content.photoUrl,
            shape = RectangleShape,
            modifier = Modifier.fillMaxWidth().height(MediaHeight),
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(BadgeInset)
                .height(BadgeHeight)
                .background(accent.soft, CircleShape)
                .padding(horizontal = BadgePadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = content.label,
                style = TiopTheme.type.pill.copy(fontWeight = FontWeight.SemiBold),
                color = accent.ink,
                maxLines = 1,
            )
        }
        content.meta?.let { meta ->
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(BadgeInset)
                    .height(BadgeHeight)
                    .background(TiopTheme.palette.ink.copy(alpha = META_BACKGROUND_ALPHA), CircleShape)
                    .padding(horizontal = BadgePadding),
                horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space1),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_clock),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(ClockSize),
                )
                Text(text = meta, style = TiopTheme.type.pill, color = Color.White, maxLines = 1)
            }
        }
    }
}

@Preview
@Composable
private fun TiopSuggestionCardPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopSuggestionCard(
                content = SuggestionCardContent(
                    label = "Suggestion du jour",
                    title = "Spaghettis sautés au thon",
                    meta = "20 min",
                    sentence = "Riche en protéines. Ajoute une poignée d'épinards : ça fait trois jours sans vert.",
                    photoUrl = null,
                ),
                primary = "Je cuisine" to {},
                secondary = "Autre chose" to {},
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
