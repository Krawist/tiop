package com.tiop.core.data.di

import com.tiop.core.data.recognize.MealPhotos
import com.tiop.core.data.recognize.MealPhotosImpl
import com.tiop.core.data.recognize.MealRecognizer
import com.tiop.core.data.recognize.MealRecognizerImpl
import com.tiop.core.engine.recognize.PhotoRules
import com.tiop.core.engine.recognize.PhotoRulesImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// Recognising a meal from the photo of its plate.
@Module
@InstallIn(SingletonComponent::class)
internal interface RecognizeModule {
    @Binds
    fun bindMealRecognizer(impl: MealRecognizerImpl): MealRecognizer

    @Binds
    fun bindMealPhotos(impl: MealPhotosImpl): MealPhotos

    @Binds
    fun bindPhotoRules(impl: PhotoRulesImpl): PhotoRules
}
