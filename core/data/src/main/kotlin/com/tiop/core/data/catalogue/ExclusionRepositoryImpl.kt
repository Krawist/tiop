package com.tiop.core.data.catalogue

import com.tiop.core.data.database.LOCAL_USER_ID
import com.tiop.core.data.database.dao.ExclusionDao
import com.tiop.core.data.database.entity.ExclusionEntity
import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.Preparation
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Default implementation for [ExclusionRepository]. */
@Singleton
internal class ExclusionRepositoryImpl @Inject constructor(private val dao: ExclusionDao) : ExclusionRepository {
    override val exclusions: Flow<List<Exclusion>> = dao.observeExclusions(LOCAL_USER_ID).map { rows ->
        rows.map {
            Exclusion(
                ingredientId = it.ingredientId,
                ingredientName = it.ingredientName,
                preparation = it.preparation,
                // A row saved before groups existed is its own group.
                group = it.groupName.ifEmpty { it.ingredientName },
            )
        }
    }

    override suspend fun add(ingredientIds: Collection<String>, preparation: Preparation?, group: String) {
        dao.insert(
            ingredientIds.map {
                ExclusionEntity(
                    id = exclusionId(it, preparation),
                    userId = LOCAL_USER_ID,
                    ingredientId = it,
                    preparation = preparation,
                    groupName = group,
                )
            },
        )
    }

    override suspend fun remove(exclusions: Collection<Exclusion>) {
        dao.delete(exclusions.map { exclusionId(it.ingredientId, it.preparation) })
    }
}

/** Returns the identifier of the exclusion of [ingredientId] in [preparation], such as « fao-02_001:any ». */
private fun exclusionId(ingredientId: String, preparation: Preparation?) = "$ingredientId:${preparation?.name ?: "any"}"
