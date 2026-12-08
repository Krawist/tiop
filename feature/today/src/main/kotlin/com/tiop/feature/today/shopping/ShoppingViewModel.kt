package com.tiop.feature.today.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.cauri.CauriLink
import com.tiop.core.data.cauri.CauriStatus
import com.tiop.core.data.shopping.ShoppingItem
import com.tiop.core.data.shopping.ShoppingReader
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L

/** « Courses »: the shopping list of the week, ticked and priced as the user buys. */
@HiltViewModel
internal class ShoppingViewModel @Inject constructor(
    private val reader: ShoppingReader,
    cauri: CauriLink,
    clock: Clock,
) : ViewModel() {
    private val today = LocalDate.now(clock)
    private val form = MutableStateFlow(Form(adding = "", sent = null, editing = null))

    val uiState: StateFlow<ShoppingUiState?> = combine(reader.items(today), cauri.status, form) { items, status, open ->
        ShoppingUiState(
            items = items,
            adding = open.adding,
            cauriConnected = status == CauriStatus.Connected,
            sent = open.sent,
            editing = open.editing,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    /** Keeps what the user types to add an item. */
    fun onAddingChange(text: String) {
        form.update { it.copy(adding = text) }
    }

    /** Adds the item the user typed. */
    fun onAdd() {
        val text = form.value.adding.trim()
        if (text.isNotEmpty()) {
            form.update { it.copy(adding = "") }
            viewModelScope.launch { reader.add(today = today, text = text) }
        }
    }

    /** Opens the sheet of the item [key], or closes it when `null`. */
    fun onEdit(key: String?) {
        form.update { it.copy(editing = key) }
    }

    /** Ticks the [item], or not, [ticked]. */
    fun onTick(item: ShoppingItem, ticked: Boolean) {
        viewModelScope.launch { reader.tick(today = today, item = item, ticked = ticked) }
    }

    /** Saves the price the user typed for the [item]; returns whether it is a price. */
    fun savePrice(item: ShoppingItem, text: String): Boolean {
        val price = text.filter(Char::isDigit).toIntOrNull()
        val valid = price != null || text.isBlank()
        if (valid) viewModelScope.launch { reader.setPrice(today = today, item = item, priceFcfa = price) }
        return valid
    }

    /** Removes the [item] added by hand. */
    fun onRemove(item: ShoppingItem) {
        form.update { it.copy(editing = null) }
        viewModelScope.launch { reader.remove(today = today, item = item) }
    }

    /** « Envoyer à Cauri »: sends the items bought with a price. */
    fun onSendToCauri() {
        val items = uiState.value?.items.orEmpty()
        viewModelScope.launch {
            val sent = reader.sendToCauri(today = today, items = items)
            form.update { it.copy(sent = sent) }
        }
    }

    /**
     * What the user is doing on the page.
     *
     * @property adding What they type to add an item.
     * @property sent How many expenses the last send gave Cauri; `null` before any.
     * @property editing The key of the item whose sheet is open; `null` when none is.
     */
    private data class Form(val adding: String, val sent: Int?, val editing: String?)
}
