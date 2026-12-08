package com.tiop.feature.history.scan

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.product.PackagedFoods
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.product.PackagedProduct
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "ScanViewModel"

// The category a product described as sweet gets, so that its sugars count as added.
private const val SWEET_CATEGORY = "en:sweet-snacks"

/**
 * « Scanner un emballage »: looks the barcode read up in Open Food Facts, or lets the user describe a product it does
 * not know, and gives the dish of the product back.
 */
@HiltViewModel
internal class ScanViewModel @Inject constructor(private val foods: PackagedFoods) : ViewModel() {
    private val state = MutableStateFlow<ScanUiState>(ScanUiState.Scanning)
    private val described = MutableStateFlow(ProductForm())

    /** Where the scan stands. */
    val uiState: StateFlow<ScanUiState> = state.asStateFlow()

    /** What the user writes of an unknown product. */
    val form: StateFlow<ProductForm> = described.asStateFlow()

    /** Looks the [barcode] read up, once: the camera reads it many times a second. */
    fun onScanned(barcode: String) {
        if (state.value == ScanUiState.Scanning) lookUp(barcode)
    }

    /** Looks the barcode up again, after Open Food Facts could not be reached. */
    fun onRetry() {
        (state.value as? ScanUiState.Offline)?.let { lookUp(it.barcode) }
    }

    /** Describes the product by hand, as Open Food Facts could not tell. */
    fun onDescribe() {
        (state.value as? ScanUiState.Offline)?.let { offline -> state.value = ScanUiState.Unknown(offline.barcode) }
    }

    /** Keeps what the user writes of the product. */
    fun onFormChange(form: ProductForm) {
        described.value = form
    }

    /** Saves the product described; returns whether it has a name, which it needs. */
    fun onSaveDescribed(): Boolean {
        val unknown = state.value as? ScanUiState.Unknown
        val form = described.value
        val valid = unknown != null && form.name.isNotBlank()
        if (valid && unknown != null) {
            viewModelScope.launch {
                state.value =
                    ScanUiState.Found(foods.saveDescribed(productOf(unknown.barcode, form)))
            }
        }
        return valid
    }

    /** Looks the [barcode] up in Open Food Facts. */
    private fun lookUp(barcode: String) {
        state.value = ScanUiState.Looking(barcode)
        viewModelScope.launch {
            state.update {
                try {
                    foods.dishOf(barcode)?.let { ScanUiState.Found(it) } ?: ScanUiState.Unknown(barcode)
                } catch (e: IOException) {
                    Log.w(TAG, "Open Food Facts could not be reached", e)
                    ScanUiState.Offline(barcode)
                }
            }
        }
    }

    /** Reads what the user wrote of the product of [barcode] and creates the product. */
    private fun productOf(barcode: String, form: ProductForm) = PackagedProduct(
        barcode = barcode,
        name = form.name.trim(),
        per100g = listOf(
            Nutrient.Energy to form.energy,
            Nutrient.Protein to form.protein,
            Nutrient.Carbohydrates to form.carbohydrates,
            Nutrient.Fat to form.fat,
            Nutrient.Salt to form.salt,
        ).mapNotNull { (nutrient, text) -> numberOf(text)?.let { nutrient to it } }.toMap(),
        sugars = numberOf(form.sugars),
        addedSugars = null,
        servingGrams = numberOf(form.servingGrams),
        categories = if (form.sweet) listOf(SWEET_CATEGORY) else emptyList(),
    )

    /** Reads a number as people write it, with a comma or a dot; `null` when it is not one. */
    private fun numberOf(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()
}
