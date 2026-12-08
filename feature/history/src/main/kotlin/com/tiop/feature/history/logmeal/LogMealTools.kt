package com.tiop.feature.history.logmeal

import com.tiop.core.data.place.LocationReader
import com.tiop.core.data.place.PlaceRepository
import com.tiop.core.data.recognize.MealPhotos
import com.tiop.core.data.recognize.MealRecognizer
import com.tiop.core.engine.place.PlaceRules
import javax.inject.Inject

/**
 * What « Enregistrer un repas » uses besides the meals, together.
 *
 * @property places The places to eat, for « Où ? ».
 * @property location Where the phone is.
 * @property rules How far the places are.
 * @property recognizer Tells the dish of the photo of a plate.
 * @property photos Keeps the photos of the plates.
 */
internal class LogMealTools @Inject constructor(
    val places: PlaceRepository,
    val location: LocationReader,
    val rules: PlaceRules,
    val recognizer: MealRecognizer,
    val photos: MealPhotos,
)
