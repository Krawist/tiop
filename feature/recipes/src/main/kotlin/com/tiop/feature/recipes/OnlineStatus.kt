package com.tiop.feature.recipes

/** Where a search or a discovery on the sources stands. */
internal enum class OnlineStatus {
    /** The sources are being asked. */
    Searching,

    /** The sources answered; the recipes found may be none. */
    Found,

    /** The sources cannot be reached: only the recipes of the phone are shown. */
    Offline,
}
