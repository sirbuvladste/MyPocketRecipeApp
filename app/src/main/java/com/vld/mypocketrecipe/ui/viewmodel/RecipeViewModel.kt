package com.vld.mypocketrecipe.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vld.mypocketrecipe.data.local.UserRecipeEntity
import com.vld.mypocketrecipe.data.model.Ingredient
import com.vld.mypocketrecipe.data.model.RecipeDetail
import com.vld.mypocketrecipe.data.model.RecipeSummary
import com.vld.mypocketrecipe.data.repository.RecipeRepository
import com.vld.mypocketrecipe.util.InputSanitizer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

@HiltViewModel
class RecipeViewModel @Inject constructor(
    private val repository: RecipeRepository
) : ViewModel() {

    private val _recipesState = MutableStateFlow<UiState<List<RecipeSummary>>>(UiState.Loading)
    val recipesState: StateFlow<UiState<List<RecipeSummary>>> = _recipesState

    private val _recipeDetailState = MutableStateFlow<UiState<RecipeDetail>>(UiState.Loading)
    val recipeDetailState: StateFlow<UiState<RecipeDetail>> = _recipeDetailState

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite

    fun searchRecipes(category: String) {
        viewModelScope.launch {
            _recipesState.value = UiState.Loading
            try {
                val results = repository.searchRecipes(category, null)
                _recipesState.value = UiState.Success(results)
            } catch (e: Exception) {
                _recipesState.value = UiState.Error(e.localizedMessage ?: "Unknown Error")
            }
        }
    }

    fun getRecipeDetail(id: Int, isUserRecipe: Boolean = false) {
        viewModelScope.launch {
            _recipeDetailState.value = UiState.Loading
            try {
                if (isUserRecipe) {
                    val userRecipe = repository.getUserRecipeById(id)
                    if (userRecipe != null) {
                        val detail = RecipeDetail(
                            id = userRecipe.id,
                            title = userRecipe.title,
                            image = userRecipe.imageUri ?: "",
                            summary = userRecipe.category,
                            instructions = userRecipe.instructions,
                            extendedIngredients = userRecipe.ingredients.split(",").map { 
                                Ingredient(0, it.trim(), it.trim(), 0.0, "")
                            },
                            nutrition = null
                        )
                        _recipeDetailState.value = UiState.Success(detail)
                        _isFavorite.value = false // User recipes aren't "favorites" in the same way, or handle as needed
                    } else {
                        _recipeDetailState.value = UiState.Error("Recipe not found")
                    }
                } else {
                    // Serve from the local offline copy if available (saved when the recipe was
                    // favourited), falling back to the network only when no copy exists.
                    val localCopy = repository.getUserRecipeBySourceApiId(id)
                    if (localCopy != null) {
                        val detail = RecipeDetail(
                            id           = id,           // keep API id so favourite toggle works
                            title        = localCopy.title,
                            image        = localCopy.imageUri ?: "",
                            summary      = localCopy.category,
                            instructions = localCopy.instructions,
                            extendedIngredients = localCopy.ingredients
                                .split("\n")
                                .filter { it.isNotBlank() }
                                .map { Ingredient(0, it.trim(), it.trim(), 0.0, "") },
                            nutrition    = null
                        )
                        _recipeDetailState.value = UiState.Success(detail)
                        checkIfFavorite(id)
                    } else {
                        val detail = repository.getRecipeDetail(id)
                        _recipeDetailState.value = UiState.Success(detail)
                        checkIfFavorite(id)
                    }
                }
            } catch (e: Exception) {
                _recipeDetailState.value = UiState.Error(e.localizedMessage ?: "Unknown Error")
            }
        }
    }

    private fun checkIfFavorite(id: Int) {
        viewModelScope.launch {
            _isFavorite.value = repository.isFavorite(id)
        }
    }

    fun toggleFavorite(recipe: RecipeDetail) {
        viewModelScope.launch {
            val entity = com.vld.mypocketrecipe.data.local.FavoriteRecipeEntity(recipe.id, recipe.title, recipe.image)
            if (_isFavorite.value) {
                repository.removeFavorite(entity)
                // Local copy is intentionally kept — the user can still access it under My Creations
            } else {
                repository.addFavorite(entity)
                saveApiRecipeLocally(recipe)
            }
            _isFavorite.value = !_isFavorite.value
        }
    }

    /**
     * Persists a Spoonacular API recipe into the local user_recipes table so it appears
     * under "My Creations" even when the device is offline.
     * Skips the insert if the recipe has already been saved (idempotent).
     */
    private suspend fun saveApiRecipeLocally(recipe: RecipeDetail) {
        // Duplicate guard — do nothing if we already have a local copy
        if (repository.getUserRecipeBySourceApiId(recipe.id) != null) return

        val ingredients = recipe.extendedIngredients
            .joinToString("\n") { it.original }

        // Instructions arrive as HTML from the API; sanitizer strips all tags
        val rawInstructions = recipe.instructions ?: ""

        val userRecipe = UserRecipeEntity(
            title        = InputSanitizer.sanitizeTitle(recipe.title),
            ingredients  = InputSanitizer.sanitizeMultiline(ingredients),
            instructions = InputSanitizer.sanitizeMultiline(rawInstructions),
            category     = "Favourites",
            imageUri     = recipe.image.ifBlank { null },
            sourceApiId  = recipe.id
        )
        repository.addUserRecipe(userRecipe)
    }
}
