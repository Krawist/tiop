package com.tiop

import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.TiopStyle

/** What the root of the app needs before showing its first screen. */
internal sealed interface MainUiState {
    /** The preferences are loading, for a few milliseconds. */
    data object Loading : MainUiState

    /**
     * The preferences are read.
     *
     * @property onboardingCompleted Whether the user went through « Bienvenue »: the app then opens on Aujourd'hui.
     * @property style How the screens look, chosen by the user.
     * @property mood The mood of the day, from the state of the week, which the accent of every screen follows.
     */
    data class Ready(val onboardingCompleted: Boolean, val style: TiopStyle, val mood: Mood) : MainUiState
}
