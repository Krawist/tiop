package com.tiop.core.data.catalogue

import com.tiop.core.data.database.LOCAL_USER_ID
import com.tiop.core.data.database.dao.DishDao
import com.tiop.core.data.database.entity.DishEntity
import com.tiop.core.data.database.entity.DishIngredientEntity
import com.tiop.core.data.database.entity.DishStepEntity
import com.tiop.core.data.database.entity.DishTextEntity
import com.tiop.core.data.database.entity.RecipeOriginEntity
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.DishStep
import com.tiop.core.engine.model.DishSummary
import com.tiop.core.engine.model.DishTags
import com.tiop.core.engine.model.PhotoCredit
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.model.RecipeOrigin
import com.tiop.core.engine.model.RecipeText
import com.tiop.core.engine.text.inLanguage
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

// Android before 11 takes 999 values at most in one query.
private const val QUERY_CHUNK = 500

// Lines and steps of a text are kept in one column, separated by the unit separator character, which no text holds.
private const val TEXT_SEPARATOR = "\u001F"

/** Default implementation for [DishRepository]. */
@Singleton
internal class DishRepositoryImpl @Inject constructor(private val dao: DishDao, private val appLanguage: AppLanguage) :
    DishRepository {
    override val dishes: Flow<List<Dish>> = combine(
        dao.observeDishes(LOCAL_USER_ID),
        dao.observeTexts(LOCAL_USER_ID),
    ) { dishes, texts ->
        val textsByDish = texts.groupBy { it.dishId }
        dishes.map { it.toDish().named(textsByDish[it.id].orEmpty()) }
    }

    override val summaries: Flow<List<DishSummary>>
        get() = allSummaries.map { all -> all.filterNot { DishTags.DISCOVERED in it.dish.tags } }

    override val discovered: Flow<List<DishSummary>>
        get() = allSummaries.map { all -> all.filter { DishTags.DISCOVERED in it.dish.tags } }

    private val allSummaries: Flow<List<DishSummary>> = combine(
        dao.observeDishes(LOCAL_USER_ID),
        dao.observeIngredientLines(LOCAL_USER_ID),
        dao.observePrimaryOrigins(LOCAL_USER_ID),
        dao.observeTexts(LOCAL_USER_ID),
    ) { dishes, lines, origins, texts ->
        val linesByDish = lines.groupBy { it.dishId }
        val sourceByDish = origins.associate { it.dishId to it.source }
        val textsByDish = texts.groupBy { it.dishId }
        dishes.map { dish ->
            val dishTexts = textsByDish[dish.id].orEmpty()
            val shown = dish.toDish().named(dishTexts)
            DishSummary(
                dish = shown,
                source = sourceByDish[dish.id],
                ingredients = linesByDish[dish.id].orEmpty().map { it.toDishIngredient() },
                otherNames = (dishTexts.map { it.name } + dish.name).distinct() - shown.name,
            )
        }
    }

    /** Returns this dish with its name in the language of the phone, when one of its [texts] is in it. */
    private fun Dish.named(texts: Collection<DishTextEntity>): Dish {
        val code = appLanguage.code
        val text = texts.firstOrNull { it.language == code }
        return if (this.language != null && text != null) copy(name = text.name, language = code) else this
    }

    override suspend fun getRecipe(id: String): Recipe? = dao.get(id)?.let { dish ->
        Recipe(
            dish = dish.toDish(),
            ingredients = dao.getIngredients(id).map { it.toDishIngredient() },
            steps = dao.getSteps(id).map { DishStep(text = it.text, durationSeconds = it.durationSeconds) },
            texts = dao.getTexts(id).map { it.toRecipeText() },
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
        ).inLanguage(appLanguage.code)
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
            texts = recipe.texts.map { text ->
                DishTextEntity(
                    dishId = dishId,
                    language = text.language,
                    name = text.name,
                    lines = text.lines.joinToString(separator = TEXT_SEPARATOR),
                    steps = text.steps.joinToString(separator = TEXT_SEPARATOR),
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

/** Reads this stored text and creates its [RecipeText]. */
private fun DishTextEntity.toRecipeText() = RecipeText(
    language = language,
    name = name,
    lines = lines.splitText(),
    steps = steps.splitText(),
)

/** Splits these lines or steps kept in one column, an empty column holding none. */
private fun String.splitText() = if (isEmpty()) emptyList() else split(TEXT_SEPARATOR)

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
    language = language,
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
    language = language,
)
