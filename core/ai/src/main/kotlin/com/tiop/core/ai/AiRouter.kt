package com.tiop.core.ai

import kotlinx.coroutines.flow.Flow

/** Picks the provider that does each kind of AI work, from the keys the user gave. */
interface AiRouter {
    /**
     * The provider for [capability], again when a key changes: Claude when its key is saved, Gemini for a video when
     * its key is saved, else nothing. A video without a Gemini key goes to Claude, which reads its title and
     * description.
     */
    fun routeFor(capability: AiCapability): Flow<AiRoute>
}
