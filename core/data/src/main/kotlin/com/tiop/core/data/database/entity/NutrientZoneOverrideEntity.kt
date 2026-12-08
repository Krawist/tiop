package com.tiop.core.data.database.entity

import androidx.room.Entity
import com.tiop.core.engine.model.Nutrient

/**
 * A good zone one user set by hand for one nutrient.
 *
 * @property userId Identifier of the user it belongs to.
 * @property nutrient The nutrient whose zone is replaced.
 * @property min Lowest good amount, in the nutrient's unit; `null` for no minimum.
 * @property max Highest good amount, in the nutrient's unit; `null` for no maximum.
 */
@Entity(tableName = "nutrient_zone_overrides", primaryKeys = ["userId", "nutrient"])
internal data class NutrientZoneOverrideEntity(
    val userId: String,
    val nutrient: Nutrient,
    val min: Double?,
    val max: Double?,
)
