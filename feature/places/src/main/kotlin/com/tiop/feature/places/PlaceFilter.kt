package com.tiop.feature.places

/** The filter chips of « Carte ». */
internal enum class PlaceFilter {
    /** « Ouvert »: the places not known to be closed now. */
    Open,

    /** « Moins de 10 min »: the places ten minutes or less away on foot. */
    Near,

    /** « À essayer »: the places the user wants to try. */
    ToTry,
}
