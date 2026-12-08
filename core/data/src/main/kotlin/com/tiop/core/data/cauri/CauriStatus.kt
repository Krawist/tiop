package com.tiop.core.data.cauri

/** Where the link with Cauri stands. */
enum class CauriStatus {
    /** Cauri is not on the phone. */
    NotInstalled,

    /** Cauri is on the phone but does not let Tiop in: signed with another key, or too old for the link. */
    NotAllowed,

    /** Cauri lets Tiop in, but the user turned the link off. */
    Off,

    /** The link is on: Tiop sends the expenses of « J'y vais » and reads the food expenses. */
    Connected,
}
