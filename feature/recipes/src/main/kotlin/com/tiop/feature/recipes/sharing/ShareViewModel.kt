package com.tiop.feature.recipes.sharing

import androidx.lifecycle.ViewModel
import com.tiop.core.data.share.SharedFiles
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** Makes the Tiop files of a recipe or of a collection, for the user to send a friend. */
@HiltViewModel
internal class ShareViewModel @Inject constructor(private val files: SharedFiles) : ViewModel() {
    /** Returns the text of the Tiop file of the recipe of the dish [dishId]; `null` when there is none. */
    suspend fun recipeFile(dishId: String): String? = files.ofRecipe(dishId)

    /** Returns the text of the Tiop file of the collection [collectionId]; `null` when there is none. */
    suspend fun collectionFile(collectionId: String): String? = files.ofCollection(collectionId)
}
