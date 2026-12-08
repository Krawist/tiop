package com.tiop.core.data.place

import com.tiop.core.data.database.LOCAL_USER_ID
import com.tiop.core.data.database.dao.PlaceDao
import com.tiop.core.data.database.entity.PlaceEntity
import com.tiop.core.engine.place.GeoPoint
import com.tiop.core.engine.place.Place
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val SECONDS_PER_MINUTE = 60

/** Default implementation for [PlaceRepository], on Room. */
@Singleton
internal class PlaceRepositoryImpl @Inject constructor(private val dao: PlaceDao) : PlaceRepository {
    override val places: Flow<List<Place>> = dao.observe(LOCAL_USER_ID).map { places -> places.map { it.toPlace() } }

    override suspend fun save(place: Place) {
        dao.save(
            PlaceEntity(
                userId = LOCAL_USER_ID,
                id = place.id,
                name = place.name,
                latitude = place.position.latitude,
                longitude = place.position.longitude,
                opensAt = place.opensAt?.let { it.toSecondOfDay() / SECONDS_PER_MINUTE },
                closesAt = place.closesAt?.let { it.toSecondOfDay() / SECONDS_PER_MINUTE },
                toTry = place.toTry,
            ),
        )
    }
}

/** Reads this stored place and creates its [Place]. */
private fun PlaceEntity.toPlace() = Place(
    id = id,
    name = name,
    position = GeoPoint(latitude = latitude, longitude = longitude),
    opensAt = opensAt?.let { LocalTime.ofSecondOfDay(it.toLong() * SECONDS_PER_MINUTE) },
    closesAt = closesAt?.let { LocalTime.ofSecondOfDay(it.toLong() * SECONDS_PER_MINUTE) },
    toTry = toTry,
)
