package com.tiop.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.tiop.core.data.database.entity.NutrientZoneOverrideEntity
import com.tiop.core.data.database.entity.NutritionProfileEntity
import com.tiop.core.engine.model.Nutrient
import kotlinx.coroutines.flow.Flow

/** The nutrition profile of a user and the zones they set by hand. */
@Dao
internal interface NutritionProfileDao {
    /** The profile of [userId], again after each change; `null` while it was never saved. */
    @Query("SELECT * FROM nutrition_profiles WHERE userId = :userId")
    fun observeProfile(userId: String): Flow<NutritionProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: NutritionProfileEntity)

    /** The zones [userId] set by hand, again after each change. */
    @Query("SELECT * FROM nutrient_zone_overrides WHERE userId = :userId")
    fun observeOverrides(userId: String): Flow<List<NutrientZoneOverrideEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveOverride(override: NutrientZoneOverrideEntity)

    @Query("DELETE FROM nutrient_zone_overrides WHERE userId = :userId AND nutrient = :nutrient")
    suspend fun deleteOverride(userId: String, nutrient: Nutrient)

    @Query("DELETE FROM nutrient_zone_overrides WHERE userId = :userId")
    suspend fun deleteOverrides(userId: String)

    /** Replaces all the zones [userId] set by hand with [overrides], in one go. */
    @Transaction
    suspend fun replaceOverrides(userId: String, overrides: Collection<NutrientZoneOverrideEntity>) {
        deleteOverrides(userId)
        overrides.forEach { saveOverride(it) }
    }
}
