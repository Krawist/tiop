package com.tiop.feature.history.scan

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.component.TiopButtonPair
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.mascot.LoaderKind
import com.tiop.core.design.mascot.TiopLoader
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.feature.history.R

private val CameraHeight = 360.dp
private val FrameSize = 220.dp
private val FrameBorder = 3.dp

/**
 * « Scanner un emballage » with its view model: [onDish] gives the dish of the product found or described back, and
 * [onClose] leaves without one.
 */
@Composable
internal fun ScanRoute(onDish: (String) -> Unit, onClose: () -> Unit, viewModel: ScanViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()
    LaunchedEffect(state) { (state as? ScanUiState.Found)?.let { onDish(it.dishId) } }
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
    ) {
        TiopTopBar(
            title = stringResource(R.string.scan_title),
            backLabel = stringResource(R.string.log_meal_close),
            onBack = onClose,
        )
        when (state) {
            ScanUiState.Scanning -> Scanner(onScanned = viewModel::onScanned)
            is ScanUiState.Looking, is ScanUiState.Found -> Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                TiopLoader(kind = LoaderKind.Recognizing)
            }
            is ScanUiState.Unknown -> ProductFormContent(
                form = form,
                onChange = viewModel::onFormChange,
                onSave = viewModel::onSaveDescribed,
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            )
            is ScanUiState.Offline -> Offline(onRetry = viewModel::onRetry, onDescribe = viewModel::onDescribe)
        }
    }
}

/** Draws the camera with a frame to aim at, and how to scan. */
@Composable
private fun Scanner(onScanned: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
        Box(
            modifier = Modifier.fillMaxWidth().height(CameraHeight).clip(RoundedCornerShape(TiopRadius.large)),
            contentAlignment = Alignment.Center,
        ) {
            BarcodeCamera(onScanned = onScanned, modifier = Modifier.fillMaxSize())
            Box(
                modifier = Modifier
                    .size(width = FrameSize, height = FrameSize / 2)
                    .border(FrameBorder, Color.White, RoundedCornerShape(TiopRadius.medium)),
            )
        }
        Text(
            text = stringResource(R.string.scan_hint),
            style = TiopTheme.type.body,
            color = TiopTheme.inkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Draws that Open Food Facts could not be reached, with « Réessayer » and « Le décrire ». */
@Composable
private fun Offline(onRetry: () -> Unit, onDescribe: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4)) {
        Text(text = stringResource(R.string.scan_offline), style = TiopTheme.type.body, color = TiopTheme.palette.ink)
        TiopButtonPair(
            primary = stringResource(R.string.scan_retry),
            onPrimary = onRetry,
            secondary = stringResource(R.string.scan_describe),
            onSecondary = onDescribe,
        )
    }
}
