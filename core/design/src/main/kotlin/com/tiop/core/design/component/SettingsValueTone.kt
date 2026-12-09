package com.tiop.core.design.component

/** How the value on the right of a [TiopSettingsRow] reads. */
enum class SettingsValueTone {
    /** A plain value, such as « 72 kg », in muted ink. */
    Plain,

    /** A state that works, such as « Connecté », in green after a green dot of 7 dp. */
    Status,

    /** Something to do, such as « Ajouter une clé », in the colour of the links. */
    Action,
}
