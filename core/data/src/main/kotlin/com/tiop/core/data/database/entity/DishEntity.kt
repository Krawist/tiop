package com.tiop.core.data.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A dish of one user's catalogue.
 *
 * @property id Stable identifier.
 * @property userId Identifier of the user whose catalogue holds it.
 * @property name Name shown to the user.
 * @property servings How many portions the recipe makes as written.
 * @property prepMinutes Total time in minutes; `null` when unknown or bought.
 * @property keepsDays How many days a leftover stays good.
 * @property tags Free labels.
 * @property area Cuisine of the dish; `null` when unknown.
 * @property category Kind of dish; `null` when unknown.
 * @property bought Whether it is bought rather than cooked.
 * @property photoUrl Photo of the dish; `null` for none.
 * @property videoUrl Video of the recipe; `null` for none.
 * @property userEdited Whether the user changed it.
 * @property userRemoved Whether the user removed it.
 * @property photoAuthor Who took the photo, when it does not come from the recipe's source; `null` otherwise.
 * @property photoLicence The licence of that photo, such as « CC BY-SA 4.0 »; `null` with no [photoAuthor].
 * @property photoPage The page of that photo, with its full credit; `null` with no [photoAuthor].
 * @property language The language of its name, lines and steps, as an ISO 639-1 code; `null` when unknown.
 */
@Entity(tableName = "dishes", indices = [Index("userId")])
internal data class DishEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val servings: Int,
    val prepMinutes: Int?,
    val keepsDays: Int,
    val tags: Set<String>,
    val area: String?,
    val category: String?,
    val bought: Boolean,
    val photoUrl: String?,
    val videoUrl: String?,
    val userEdited: Boolean,
    val userRemoved: Boolean,
    val photoAuthor: String?,
    val photoLicence: String?,
    val photoPage: String?,
    val language: String? = null,
)
