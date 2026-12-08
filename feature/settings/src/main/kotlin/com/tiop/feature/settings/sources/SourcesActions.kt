package com.tiop.feature.settings.sources

import com.tiop.core.engine.youtube.ChannelRole

/**
 * What « Sources de recettes » can do.
 *
 * @property onBack Leaves the page.
 * @property addChannel Follows the channel of a link or a handle; returns whether one was found.
 * @property onRoleSelected Gives a channel, by its ID, a role.
 * @property onRemove Stops following a channel, by its ID.
 * @property onSourceToggled Turns a source on or off.
 */
internal data class SourcesActions(
    val onBack: () -> Unit,
    val addChannel: suspend (String) -> Boolean,
    val onRoleSelected: (String, ChannelRole) -> Unit,
    val onRemove: (String) -> Unit,
    val onSourceToggled: (SourceSwitch, Boolean) -> Unit,
)
