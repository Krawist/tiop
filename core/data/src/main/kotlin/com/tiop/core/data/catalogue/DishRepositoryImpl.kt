package com.tiop.core.data.catalogue

import com.tiop.core.data.database.LOCAL_USER_ID
import com.tiop.core.data.database.dao.DishDao
import com.tiop.core.data.database.entity.DishEntity
import com.tiop.core.data.database.entity.DishIngredientEntity
import com.tiop.core.data.database.entity.DishStepEntity
import com.tiop.core.data.database.entity.RecipeOriginEntity
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.DishStep
import com.tiop.core.engine.model.DishSummary
import com.tiop.core.engine.model.DishTags
import com.tiop.core.engine.model.PhotoCredit
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.model.RecipeOrigin
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

// Android before 11 takes 999 values at most in one query.
private const val QUERY_CHUNK = 500

/** Default implementation for [DishRepository]. */
@Singleton
internal class DishRepositoryImpl @Inject constructor(private val dao: DishDao) : DishRepository {
    override val dishes: Flow<List<Dish>> = dao.observeDishes(LOCAL_USER_ID).map { dishes ->
        dishes.map { it.toDish() }
    }

    override val summaries: Flow<List<DishSummary>>
        get() = allSummaries.map { all -> all.filterNot { DishTags.DISCOVERED in it.dish.tags } }

    override val discovered: Flow<List<DishSummary>>
        get() = allSummaries.map { all -> all.filter { DishTags.DISCOVERED in it.dish.tags } }

    private val allSummaries: Flow<List<DishSummary>> = combine(
        dao.observeDishes(LOCAL_USER_ID),
        dao.observeIngredientLines(LOCAL_USER_ID),
        dao.observePrimaryOrigins(LOCAL_USER_ID),
    ) { dishes, lines, origins ->
        val linesByDish = lines.groupBy { it.dishId }
        val sourceByDish = origins.associate { it.dishId to it.source }
        dishes.map { dish ->
            DishSummary(
                dish = dish.toDish(),
                source = sourceByDish[dish.id],
                ingredients = linesByDish[dish.id].orEmpty().map { it.toDishIngredient() },
            )
        }
    }

    override suspend fun getRecipe(id: String): Recipe? = dao.get(id)?.let { dish ->
        Recipe(
            dish = dish.toDish(),
            ingredients = dao.getIngredients(id).map { it.toDishIngredient() },
            steps = dao.getSteps(id).map { DishStep(text = it.text, durationSeconds = it.durationSeconds) },
            origins = dao.getOrigins(id).map {
                RecipeOrigin(
                    source = it.source,
                    externalId = it.externalId,
                    url = it.url,
                    licence = it.licence,
                    attribution = it.attribution,
                    revision = it.revision,
                )
            },
        )
    }

    override suspend fun saveRecipe(recipe: Recipe) {
        val dishId = recipe.dish.id
        dao.saveRecipe(
            dish = recipe.dish.toEntity(),
            ingredients = recipe.ingredients.mapIndexed { position, line ->
                DishIngredientEntity(
                    dishId = dishId,
                    position = position,
                    ingredientId = line.ingredientId,
                    gramsPerPortion = line.gramsPerPortion,
                    preparation = line.preparation,
                    text = line.text,
                )
            },
            steps = recipe.steps.mapIndexed { position, step ->
                DishStepEntity(
                    dishId = dishId,
                    position = position,
                    text = step.text,
                    durationSeconds = step.durationSeconds,
                )
            },
            origins = recipe.origins.mapIndexed { position, origin ->
                RecipeOriginEntity(
                    dishId = dishId,
                    position = position,
                    source = origin.source,
                    externalId = origin.externalId,
                    url = origin.url,
                    licence = origin.licence,
                    attribution = origin.attribution,
                    revision = origin.revision,
                )
            },
        )
    }

    override suspend fun keep(id: String) {
        getRecipe(id)?.takeIf { DishTags.DISCOVERED in it.dish.tags }?.let { recipe ->
            saveRecipe(recipe.copy(dish = recipe.dish.copy(tags = recipe.dish.tags - DishTags.DISCOVERED)))
        }
    }

    override suspend fun retire(ids: Collection<String>) {
        ids.chunked(QUERY_CHUNK).forEach { dao.deleteUnused(it) }
    }

    override suspend fun remove(id: String) {
        dao.setRemoved(id = id, removed = true)
    }

    override suspend fun hasAllIngredients(id: String): Boolean = dao.countUnmatched(id) == 0
}

/** Reads this stored ingredient line and creates its [DishIngredient]. */
private fun DishIngredientEntity.toDishIngredient() = DishIngredient(
    ingredientId = ingredientId,
    gramsPerPortion = gramsPerPortion,
    preparation = preparation,
    text = text,
)

/** Reads this stored dish and creates its [Dish]. */
private fun DishEntity.toDish() = Dish(
    id = id,
    name = name,
    servings = servings,
    prepMinutes = prepMinutes,
    keepsDays = keepsDays,
    tags = tags,
    area = area,
    category = category,
    bought = bought,
    photoUrl = photoUrl,
    videoUrl = videoUrl,
    userEdited = userEdited,
    userRemoved = userRemoved,
    photoCredit = if (photoAuthor != null && photoLicence != null && photoPage != null) {
        PhotoCredit(author = photoAuthor, licence = photoLicence, url = photoPage)
    } else {
        null
    },
)

/** Reads this dish and creates the row that stores it in the local user's catalogue. */
private fun Dish.toEntity() = DishEntity(
    id = id,
    userId = LOCAL_USER_ID,
    name = name,
    servings = servings,
    prepMinutes = prepMinutes,
    keepsDays = keepsDays,
    tags = tags,
    area = area,
    category = category,
    bought = bought,
    photoUrl = photoUrl,
    videoUrl = videoUrl,
    userEdited = userEdited,
    userRemoved = userRemoved,
    photoAuthor = photoCredit?.author,
    photoLicence = photoCredit?.licence,
    photoPage = photoCredit?.url,
)
