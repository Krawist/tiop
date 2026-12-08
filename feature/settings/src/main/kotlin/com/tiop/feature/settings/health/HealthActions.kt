package com.tiop.feature.settings.health

import com.tiop.core.engine.model.Sex
import java.time.DayOfWeek

/** What the user can change on « Santé et nutrition ». */
internal interface HealthActions {
    /** Saves the weight the user wrote, in kilograms; returns `false`, saving nothing, when it is not valid. */
    fun saveWeight(text: String): Boolean

    /** Saves the height the user wrote, in centimetres; returns `false`, saving nothing, when it is not valid. */
    fun saveHeight(text: String): Boolean

    /** Saves the age the user wrote, in years; returns `false`, saving nothing, when it is not valid. */
    fun saveAge(text: String): Boolean

    /** Saves the [sex] the needs are computed for. */
    fun onSexSelected(sex: Sex)

    /** Saves the [days] of the week the user does sport. */
    fun onSportDaysSelected(days: Set<DayOfWeek>)

    /** Turns the sending of meals to Health Connect on or off. */
    fun onSendToHealthConnectChanged(send: Boolean)
}
