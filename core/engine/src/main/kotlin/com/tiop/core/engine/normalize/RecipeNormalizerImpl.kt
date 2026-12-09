package com.tiop.core.engine.normalize

import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.DishStep
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.model.RecipeOrigin
import com.tiop.core.engine.source.RawRecipe
import java.text.Normalizer
import javax.inject.Inject
import javax.inject.Singleton

// A recipe without servings is assumed to serve 4, and flagged in the report.
private const val ASSUMED_SERVINGS = 4
private const val STANDARD_CAN_GRAMS = 400.0

// A seasoning « to taste », without quantity, counts as a gram for the whole recipe.
private const val TO_TASTE_GRAMS = 1.0

// Oil « for frying », without quantity, counts what the food absorbs: two spoons for the whole recipe.
private const val FRYING_GRAMS = 30.0

// Most recipes keep a day; the catalogue and the user correct it per dish.
private const val DEFAULT_KEEPS_DAYS = 1

// The model chooses among close candidates: surer than part of a name, less than a whole alias.
private const val MODEL_CONFIDENCE = 0.8

// A step that names a duration, such as « simmer for 10 minutes », gets a timer.
private val StepMinutes = Regex("""(\d+)\s*(?:minutes?|mins?)\b""", RegexOption.IGNORE_CASE)
private const val SECONDS_PER_MINUTE = 60

/** Default implementation for [RecipeNormalizer]. Public so that the app's Hilt modules and the tools can use it. */
@Singleton
class RecipeNormalizerImpl @Inject constructor() : RecipeNormalizer {
    override fun normalize(
        raw: RawRecipe,
        aliases: Collection<AliasEntry>,
        ingredients: Map<String, Ingredient>,
        picks: Map<String, String>,
    ): NormalizedRecipe {
        val index = AliasIndex(aliases)
        val servings = raw.servings?.takeIf { it > 0 } ?: ASSUMED_SERVINGS
        // A line without a letter, such as « – », is a blank of the source.
        val rawLines = raw.ingredients.filter { line -> line.text.any(Char::isLetter) }
        val lines = rawLines.map {
            match(text = it.text, index = index, ingredients = ingredients, picks = picks, servings = servings)
        }
        val recipe = Recipe(
            dish = Dish(
                id = dishId(raw.source, raw.externalId),
                name = raw.name,
                servings = servings,
                prepMinutes = raw.totalMinutes,
                keepsDays = DEFAULT_KEEPS_DAYS,
                tags = raw.tags,
                area = raw.area,
                category = raw.category,
                bought = false,
                photoUrl = raw.photoUrl,
                videoUrl = raw.videoUrl,
                userEdited = false,
                userRemoved = false,
                language = raw.language,
            ),
            ingredients = lines.zip(rawLines).map { (line, rawLine) ->
                DishIngredient(
                    ingredientId = line.ingredientId,
                    gramsPerPortion = line.gramsPerPortion,
                    preparation = parseLine(rawLine.text).preparation,
                    text = rawLine.text,
                )
            },
            steps = raw.steps.map { step ->
                DishStep(
                    text = step,
                    durationSeconds = StepMinutes.find(step)?.groupValues?.get(1)?.toInt()?.times(SECONDS_PER_MINUTE),
                )
            },
            origins = listOf(
                RecipeOrigin(
                    source = raw.source,
                    externalId = raw.externalId,
                    url = raw.url,
                    licence = raw.licence,
                    attribution = raw.attribution,
                    revision = raw.revision,
                ),
            ),
        )
        return NormalizedRecipe(recipe = recipe, servingsAssumed = raw.servings == null, lines = lines)
    }

    /**
     * Returns how the line [text] matches, through the [index] or else the model's [picks], with its grams per portion
     * for a recipe of [servings].
     */
    private fun match(
        text: String,
        index: AliasIndex,
        ingredients: Map<String, Ingredient>,
        picks: Map<String, String>,
        servings: Int,
    ): LineMatch {
        val parsed = parseLine(text)
        val found = index.find(parsed.name)
        val entry = found?.first
        val aliasIngredient = entry?.ingredientId?.let(ingredients::get)
        val pickedIngredient = picks[parsed.name]?.let(ingredients::get).takeIf { found == null }
        val method = when {
            entry != null && entry.ingredientId == null -> MatchMethod.Ignored
            aliasIngredient != null -> MatchMethod.Alias
            pickedIngredient != null -> MatchMethod.Model
            else -> MatchMethod.None
        }
        val ingredient = aliasIngredient ?: pickedIngredient
        val grams = when {
            // A line that brings no nutrient counts nothing, whatever its quantity.
            method == MatchMethod.Ignored -> 0.0
            ingredient != null -> grams(parsed = parsed, entry = entry, ingredient = ingredient)?.div(servings)
            else -> null
        }
        return LineMatch(
            text = text,
            name = parsed.name,
            ingredientId = ingredient?.id,
            gramsPerPortion = grams,
            method = method,
            confidence = when (method) {
                MatchMethod.Model -> MODEL_CONFIDENCE
                else -> found?.second ?: 0.0
            },
        )
    }

    /**
     * Returns the grams of the whole recipe that the [parsed] line gives of the [ingredient], with the weights of its
     * alias [entry] or else its own, or `null` when they cannot be known, such as « 2 chickens » without a weight per
     * piece.
     */
    private fun grams(parsed: ParsedLine, entry: AliasEntry?, ingredient: Ingredient): Double? {
        val quantity = parsed.quantity
        return when {
            quantity == null && ingredient.category == IngredientCategory.Condiment -> TO_TASTE_GRAMS
            quantity == null && parsed.forFrying -> FRYING_GRAMS
            quantity == null && parsed.optional -> 0.0
            quantity == null -> null
            else -> gramsOf(
                quantity = quantity,
                unit = parsed.unit,
                pieceGrams = entry?.pieceGrams ?: ingredient.pieceGrams,
                density = entry?.densityGramsPerMl ?: ingredient.densityGramsPerMl,
                canGrams = entry?.canGrams,
            )
        }
    }

    /**
     * Returns the grams of [quantity] [unit]s, or of [quantity] pieces without unit, with the given weights; `null`
     * for pieces of unknown weight.
     */
    private fun gramsOf(
        quantity: Double,
        unit: MeasureUnit?,
        pieceGrams: Double?,
        density: Double?,
        canGrams: Double?,
    ): Double? = when (unit?.kind) {
        null, UnitKind.Piece -> pieceGrams?.times(quantity)
        UnitKind.Mass -> quantity * unit.amount
        UnitKind.Volume -> quantity * unit.amount * (density ?: 1.0)
        UnitKind.Can -> quantity * (canGrams ?: STANDARD_CAN_GRAMS)
    }

    override fun unmatchedNames(raw: RawRecipe, aliases: Collection<AliasEntry>): Set<String> {
        val index = AliasIndex(aliases)
        return raw.ingredients.map {
            parseLine(it.text).name
        }.filter { it.isNotEmpty() && index.find(it) == null }.toSet()
    }
}

/** Returns the identifier of the dish of a recipe, such as « themealdb-52772 » or « wikibooks-cookbook-ndole ». */
internal fun dishId(source: String, externalId: String): String {
    val slug = Normalizer.normalize(externalId.lowercase(), Normalizer.Form.NFD)
        .replace(Regex("""\p{M}"""), "")
        .replace(Regex("""[^a-z0-9]+"""), "-")
        .trim('-')
    return "$source-$slug"
}
