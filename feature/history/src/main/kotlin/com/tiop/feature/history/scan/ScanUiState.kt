package com.tiop.feature.history.scan

/** What « Scanner un emballage » shows. */
internal sealed interface ScanUiState {
    /** The camera looks for a barcode. */
    data object Scanning : ScanUiState

    /**
     * Tiop looks the product up.
     *
     * @property barcode The barcode read.
     */
    data class Looking(val barcode: String) : ScanUiState

    /**
     * Open Food Facts does not know the product: the user describes it.
     *
     * @property barcode The barcode read.
     */
    data class Unknown(val barcode: String) : ScanUiState

    /**
     * Open Food Facts could not be reached.
     *
     * @property barcode The barcode read.
     */
    data class Offline(val barcode: String) : ScanUiState

    /**
     * The product is found or described: its dish goes back to « Enregistrer un repas ».
     *
     * @property dishId The dish of the product.
     */
    data class Found(val dishId: String) : ScanUiState
}
