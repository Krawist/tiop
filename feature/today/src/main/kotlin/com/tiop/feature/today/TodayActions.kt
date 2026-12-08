package com.tiop.feature.today

/** What the user does on « Aujourd'hui ». */
internal interface TodayActions {
    /** Opens or closes the sheet « Autre chose ». */
    fun onChoosing(open: Boolean)

    /** Makes the alternative [dish] the dish of the day. */
    fun onChoose(dish: SuggestedDish)

    /** Keeps what the user tells Tiop they have, as typed. */
    fun onAskChange(text: String)

    /** Suggests again with what the user said they have: the foods named and the minutes, such as « 25 min ». */
    fun onAskSubmit()
}
