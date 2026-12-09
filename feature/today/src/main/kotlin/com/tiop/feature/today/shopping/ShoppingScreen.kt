package com.tiop.feature.today.shopping

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.data.shopping.ShoppingItem
import com.tiop.core.design.component.TiopAskField
import com.tiop.core.design.component.TiopBottomSheet
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopNote
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.component.TiopSaveField
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.component.TiopSection
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.component.priceText
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.shopping.Shop
import com.tiop.feature.today.R
import java.text.NumberFormat

private const val GRAMS_PER_KILO = 1_000.0

/** « Courses » with its view model; [onBack] leaves it. */
@Composable
internal fun ShoppingRoute(onBack: () -> Unit, viewModel: ShoppingViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
    ) {
        TiopTopBar(
            title = stringResource(R.string.shopping_title),
            backLabel = stringResource(R.string.plan_back),
            onBack = onBack,
        )
        state?.let { list ->
            Totals(items = list.items)
            TiopAskField(
                value = list.adding,
                onValueChange = viewModel::onAddingChange,
                labels = stringResource(R.string.shopping_add) to stringResource(R.string.shopping_add),
                onSubmit = viewModel::onAdd,
                onDictate = null,
            )
            Shop.entries.forEach { shop ->
                val items = list.items.filter { it.shop == shop }
                if (items.isNotEmpty()) ShopSection(shop = shop, items = items, onOpen = viewModel::onEdit)
            }
            if (list.items.isEmpty()) {
                Text(
                    text = stringResource(R.string.shopping_empty),
                    style = TiopTheme.type.bodySmall,
                    color = TiopTheme.inkMuted,
                )
            }
            if (list.cauriConnected) {
                TiopSecondaryButton(text = stringResource(R.string.shopping_send), onClick = viewModel::onSendToCauri)
                TiopNote(
                    text = list.sent?.let { pluralStringResource(R.plurals.shopping_sent, it, it) }
                        ?: stringResource(R.string.shopping_send_note),
                )
            }
            list.items.firstOrNull { it.key == list.editing }?.let { ItemSheet(item = it, viewModel = viewModel) }
        }
    }
}

/** Draws « Total prévu », « Déjà acheté » and « Reste », from the prices of the [items]. */
@Composable
private fun Totals(items: List<ShoppingItem>) {
    val total = items.sumOf { it.priceFcfa ?: 0 }
    val bought = items.filter { it.ticked }.sumOf { it.priceFcfa ?: 0 }
    TiopCard {
        Column(modifier = Modifier.fillMaxWidth().padding(TiopSpacing.space4)) {
            Text(
                text = stringResource(R.string.shopping_total),
                style = TiopTheme.type.label,
                color = TiopTheme.inkMuted,
            )
            Text(text = priceText(total), style = TiopTheme.type.figure, color = TiopTheme.palette.ink)
            Row(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space4)) {
                Text(
                    text = stringResource(R.string.shopping_bought, priceText(bought)),
                    style = TiopTheme.type.bodySmall,
                    color = TiopTheme.inkMuted,
                )
                Text(
                    text = stringResource(R.string.shopping_left, priceText(total - bought)),
                    style = TiopTheme.type.bodySmall,
                    color = TiopTheme.inkMuted,
                )
            }
        }
    }
}

/** Draws the items of the [shop] with their total; [onOpen] opens the sheet of an item, by its key. */
@Composable
private fun ShopSection(shop: Shop, items: List<ShoppingItem>, onOpen: (String) -> Unit) {
    val name = stringResource(if (shop == Shop.Market) R.string.shopping_market else R.string.shopping_supermarket)
    TiopSection(
        title = stringResource(
            R.string.shopping_shop_total,
            name,
            priceText(
                items.sumOf {
                    it.priceFcfa ?: 0
                },
            ),
        ),
    ) {
        TiopCard {
            items.forEachIndexed { index, item ->
                TiopListRow(
                    label = item.name,
                    subtitle = listOfNotNull(
                        quantityText(item),
                        stringResource(R.string.shopping_ticked).takeIf { item.ticked },
                    ).joinToString(" · ").ifEmpty { null },
                    value = item.priceFcfa?.let { priceText(it) } ?: stringResource(R.string.shopping_no_price),
                    valueColor = TiopTheme.palette.greenInk.takeIf { item.ticked },
                    last = index == items.lastIndex,
                    onClick = { onOpen(item.key) },
                )
            }
        }
    }
}

/** Draws the sheet of the [item]: its price, « Acheté » or not, and « Retirer » for an item added by hand. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ItemSheet(item: ShoppingItem, viewModel: ShoppingViewModel) {
    val notAPrice = stringResource(R.string.shopping_not_price)
    TiopBottomSheet(title = item.name, onDismiss = { viewModel.onEdit(null) }) {
        TiopSaveField(
            label = stringResource(R.string.shopping_price),
            initial = item.priceFcfa?.toString().orEmpty(),
            onSave = { text -> notAPrice.takeUnless { viewModel.savePrice(item, text) } },
            onSaved = {},
            suffix = stringResource(R.string.shopping_fcfa),
            keyboardType = KeyboardType.Number,
            focus = false,
        )
        TiopPrimaryButton(
            text = stringResource(if (item.ticked) R.string.shopping_untick else R.string.shopping_tick),
            onClick = {
                viewModel.onTick(item = item, ticked = !item.ticked)
                viewModel.onEdit(null)
            },
        )
        if (item.custom) {
            TiopSecondaryButton(text = stringResource(R.string.shopping_remove), onClick = { viewModel.onRemove(item) })
        }
    }
}

/** Returns how much of the [item] to buy, such as « 3 », « 250 g » or « 1,2 kg »; `null` when unknown. */
@Composable
private fun quantityText(item: ShoppingItem): String? {
    val format = NumberFormat.getNumberInstance(LocalConfiguration.current.locales[0]).apply {
        maximumFractionDigits = 1
    }
    val grams = item.grams
    return item.quantity ?: item.pieces?.toString() ?: grams?.let {
        if (it >= GRAMS_PER_KILO) {
            stringResource(R.string.shopping_kilos, format.format(it / GRAMS_PER_KILO))
        } else {
            stringResource(R.string.shopping_grams, it.toInt())
        }
    }
}
