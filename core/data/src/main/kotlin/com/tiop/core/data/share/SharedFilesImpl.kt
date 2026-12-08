package com.tiop.core.data.share

import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.collection.CollectionRepository
import com.tiop.core.data.place.PlaceRepository
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.place.GeoPoint
import com.tiop.core.engine.place.Place
import com.tiop.core.engine.text.parseTime
import com.tiop.core.sources.share.ShareCodec
import com.tiop.core.sources.share.SharedBundle
import com.tiop.core.sources.share.SharedCollection
import com.tiop.core.sources.share.SharedPlace
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

private const val FORMAT = 1

/** Default implementation for [SharedFiles]. */
@Singleton
internal class SharedFilesImpl @Inject constructor(
    private val dishes: DishRepository,
    private val collections: CollectionRepository,
    private val places: PlaceRepository,
    private val codec: ShareCodec,
) : SharedFiles {
    override suspend fun ofRecipe(dishId: String): String? =
        dishes.getRecipe(dishId)?.let { codec.write(bundleOf(recipes = listOf(it))) }

    override suspend fun ofCollection(collectionId: String): String? =
        collections.collections.first().firstOrNull { it.id == collectionId }?.let { collection ->
            val recipes = collection.dishIds.mapNotNull { dishes.getRecipe(it) }
            codec.write(
                bundleOf(
                    recipes = recipes,
                    collections = listOf(
                        SharedCollection(
                            name = collection.name,
                            dishIds = recipes.map {
                                it.dish.id
                            },
                        ),
                    ),
                ),
            )
        }

    override suspend fun ofPlaces(): String = codec.write(
        bundleOf(
            places = places.places.first().map {
                SharedPlace(
                    name = it.name,
                    latitude = it.position.latitude,
                    longitude = it.position.longitude,
                    opensAt = it.opensAt?.toString(),
                    closesAt = it.closesAt?.toString(),
                )
            },
        ),
    )

    override fun read(text: String): SharedBundle? = codec.read(text)

    override suspend fun import(
        bundle: SharedBundle,
        dishIds: Set<String>,
        collections: Set<String>,
        places: Set<String>,
    ): Int {
        val recipes = bundle.recipes.filter { it.dish.id in dishIds && dishes.getRecipe(it.dish.id) == null }
        // A friend's recipe is a recipe of the user: an update of the catalogue never changes it.
        recipes.forEach { dishes.saveRecipe(it.copy(dish = it.dish.copy(userEdited = true, userRemoved = false))) }
        val chosen = bundle.collections.filter { it.name in collections }
        chosen.forEach { shared ->
            val id = this.collections.create(shared.name)
            val held = shared.dishIds.filter { dishes.getRecipe(it) != null }.toSet()
            held.forEach { dish ->
                this.collections.place(dishId = dish, collectionIds = setOf(id) + collectionsOf(dish))
            }
        }
        val known = this.places.places.first().map { it.name.lowercase() }.toSet()
        val newPlaces = bundle.places.filter { it.name in places && it.name.lowercase() !in known }
        newPlaces.forEach { this.places.save(placeOf(it)) }
        return recipes.size + chosen.size + newPlaces.size
    }

    /** Returns the collections that already hold the dish [dishId], so that adding it to one keeps it in the others. */
    private suspend fun collectionsOf(dishId: String): Set<String> =
        collections.collections.first().filter { dishId in it.dishIds }.map { it.id }.toSet()
}

/** Returns a Tiop file of these [recipes], [collections] and [places]. */
private fun bundleOf(
    recipes: List<Recipe> = emptyList(),
    collections: List<SharedCollection> = emptyList(),
    places: List<SharedPlace> = emptyList(),
) = SharedBundle(version = FORMAT, recipes = recipes, collections = collections, places = places)

/** Reads a [shared] place and creates the [Place] the user will try. */
private fun placeOf(shared: SharedPlace) = Place(
    id = UUID.randomUUID().toString(),
    name = shared.name,
    position = GeoPoint(latitude = shared.latitude, longitude = shared.longitude),
    opensAt = shared.opensAt?.let(::parseTime),
    closesAt = shared.closesAt?.let(::parseTime),
    toTry = true,
)
