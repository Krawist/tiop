package com.tiop.core.data.health

import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.NutritionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.WeightRecord

/** The permissions Tiop asks Health Connect for, all together when the user links Tiop to Samsung Health. */
object HealthPermissions {
    /** Writing the meals: the link needs it. */
    val write: String = HealthPermission.getWritePermission(NutritionRecord::class)

    /** Reading the exercise sessions. */
    val readSessions: String = HealthPermission.getReadPermission(ExerciseSessionRecord::class)

    /** Reading the active calories burned. */
    val readActiveCalories: String = HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class)

    /** Reading the steps. */
    val readSteps: String = HealthPermission.getReadPermission(StepsRecord::class)

    /** Reading the weight. */
    val readWeight: String = HealthPermission.getReadPermission(WeightRecord::class)

    /** Every permission asked; each read can be refused, Tiop then works without it. */
    val all: Set<String> = setOf(write, readSessions, readActiveCalories, readSteps, readWeight)
}
