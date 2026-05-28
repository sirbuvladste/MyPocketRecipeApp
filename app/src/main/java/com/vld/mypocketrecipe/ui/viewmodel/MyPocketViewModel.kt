package com.vld.mypocketrecipe.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vld.mypocketrecipe.data.local.FavoriteRecipeEntity
import com.vld.mypocketrecipe.util.InputSanitizer
import com.vld.mypocketrecipe.data.local.UserRecipeEntity
import com.vld.mypocketrecipe.data.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class MyPocketViewModel @Inject constructor(
    private val repository: RecipeRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val favoriteRecipes: StateFlow<List<FavoriteRecipeEntity>> = repository.getFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Only truly user-created recipes (auto-saved API favourites are excluded)
    val userRecipes: StateFlow<List<UserRecipeEntity>> = repository.getUserCreations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _editingRecipe = MutableStateFlow<UserRecipeEntity?>(null)
    val editingRecipe: StateFlow<UserRecipeEntity?> = _editingRecipe

    fun loadRecipeForEdit(id: Int) {
        viewModelScope.launch {
            _editingRecipe.value = repository.getUserRecipeById(id)
        }
    }

    fun addUserRecipe(title: String, ingredients: String, instructions: String, category: String, imageUriStr: String?) {
        viewModelScope.launch {
            // Sanitize all free-text fields before persisting to the database.
            val cleanTitle = InputSanitizer.sanitizeTitle(title)
            val cleanIngredients = InputSanitizer.sanitizeMultiline(ingredients)
            val cleanInstructions = InputSanitizer.sanitizeMultiline(instructions)

            var finalImageUri: String? = null
            if (imageUriStr != null) {
                finalImageUri = saveImageToInternalStorage(Uri.parse(imageUriStr))
            }

            repository.addUserRecipe(
                UserRecipeEntity(
                    title = cleanTitle,
                    ingredients = cleanIngredients,
                    instructions = cleanInstructions,
                    category = category,
                    imageUri = finalImageUri
                )
            )
        }
    }

    fun updateUserRecipe(
        recipe: UserRecipeEntity,
        newTitle: String,
        newIngredients: String,
        newInstructions: String,
        newCategory: String,
        newImageUriStr: String?
    ) {
        viewModelScope.launch {
            val cleanTitle        = InputSanitizer.sanitizeTitle(newTitle)
            val cleanIngredients  = InputSanitizer.sanitizeMultiline(newIngredients)
            val cleanInstructions = InputSanitizer.sanitizeMultiline(newInstructions)

            val finalImageUri = when {
                newImageUriStr == null              -> null
                newImageUriStr == recipe.imageUri   -> recipe.imageUri   // unchanged
                newImageUriStr.startsWith("content://") ->               // new pick from gallery
                    saveImageToInternalStorage(Uri.parse(newImageUriStr))
                else -> newImageUriStr                                   // already a file path
            }

            repository.addUserRecipe(
                recipe.copy(
                    title        = cleanTitle,
                    ingredients  = cleanIngredients,
                    instructions = cleanInstructions,
                    category     = newCategory,
                    imageUri     = finalImageUri
                )
            )
        }
    }

    /**
     * Opens a favourite recipe. Always navigates as a regular API recipe (isUserRecipe = false)
     * so the favourite toggle FAB remains visible.
     * RecipeViewModel.getRecipeDetail will serve the content from the local offline copy
     * (if one was saved when the recipe was favourited) without any network call.
     */
    fun openFavoriteRecipe(apiId: Int, onNavigate: (Int, Boolean) -> Unit) {
        onNavigate(apiId, false)
    }

    fun deleteUserRecipe(recipe: UserRecipeEntity) {
        viewModelScope.launch {
            // Also delete the image file if it exists
            recipe.imageUri?.let { path ->
                try {
                    val file = File(path)
                    if (file.exists()) {
                        file.delete()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            repository.deleteUserRecipe(recipe)
        }
    }

    private suspend fun saveImageToInternalStorage(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val fileName = "recipe_${UUID.randomUUID()}.jpg"
            val file = File(context.filesDir, fileName)
            
            inputStream?.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
