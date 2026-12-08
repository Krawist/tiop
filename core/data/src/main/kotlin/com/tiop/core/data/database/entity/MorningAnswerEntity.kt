package com.tiop.core.data.database.entity

import androidx.room.Entity
import com.tiop.core.engine.meal.MorningAnswer
import java.time.LocalDate

/**
 * What one user answered to the morning question of a day.
 *
 * @property userId Identifier of the user.
 * @property date The day asked about.
 * @property answer The answer.
 */
@Entity(tableName = "morning_answers", primaryKeys = ["userId", "date"])
internal data class MorningAnswerEntity(val userId: String, val date: LocalDate, val answer: MorningAnswer)
