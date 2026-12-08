package com.tiop.feature.settings

/**
 * A Claude model the user can choose, from the most capable to the cheapest.
 *
 * @property id Its identifier on the API.
 * @property title Its name, as Anthropic writes it.
 */
internal enum class ClaudeModel(val id: String, val title: String) {
    Fable(id = "claude-fable-5-2", title = "Claude Fable 5.2"),
    Opus(id = "claude-opus-5-5", title = "Claude Opus 5.5"),
    Sonnet(id = "claude-sonnet-5-5", title = "Claude Sonnet 5.5"),
    Haiku(id = "claude-haiku-5-5", title = "Claude Haiku 5.5"),
}
