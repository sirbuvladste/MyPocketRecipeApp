package com.vld.mypocketrecipe.data.repository

import com.vld.mypocketrecipe.data.local.EncryptedKeyStorage
import com.vld.mypocketrecipe.data.local.FavoriteRecipeEntity
import com.vld.mypocketrecipe.data.local.RecipeDao
import com.vld.mypocketrecipe.data.local.UserRecipeEntity
import com.vld.mypocketrecipe.data.model.RecipeDetail
import com.vld.mypocketrecipe.data.model.RecipeSummary
import com.vld.mypocketrecipe.data.remote.SpoonacularApi
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecipeRepository @Inject constructor(
    private val api: SpoonacularApi,
    private val dao: RecipeDao,
    private val keyStorage: EncryptedKeyStorage
) {
    // API key is read from AES-256-GCM encrypted storage, not from plain BuildConfig.
    private val apiKey get() = keyStorage.apiKey

    suspend fun searchRecipes(type: String?, query: String?): List<RecipeSummary> {
        return api.complexSearch(type, query, apiKey).results
    }

    suspend fun getRecipeDetail(id: Int): RecipeDetail {
        return api.getRecipeInformation(id, apiKey = apiKey)
    }

    suspend fun getUserRecipeById(id: Int): UserRecipeEntity? {
        return dao.getUserRecipeById(id)
    }

    /** Returns the locally-saved copy of an API recipe, or null if not yet saved. */
    suspend fun getUserRecipeBySourceApiId(sourceApiId: Int): UserRecipeEntity? {
        return dao.getUserRecipeBySourceApiId(sourceApiId)
    }

    fun getFavorites(): Flow<List<FavoriteRecipeEntity>> = dao.getAllFavorites()

    suspend fun addFavorite(recipe: FavoriteRecipeEntity) = dao.insertFavorite(recipe)

    suspend fun removeFavorite(recipe: FavoriteRecipeEntity) = dao.deleteFavorite(recipe)

    suspend fun isFavorite(id: Int): Boolean = dao.isFavorite(id)

    fun getUserRecipes(): Flow<List<UserRecipeEntity>> = dao.getAllUserRecipes()

    /** Only user-created recipes (excludes auto-saved API favourites). */
    fun getUserCreations(): Flow<List<UserRecipeEntity>> = dao.getUserCreations()

    suspend fun addUserRecipe(recipe: UserRecipeEntity) = dao.insertUserRecipe(recipe)

    suspend fun deleteUserRecipe(recipe: UserRecipeEntity) = dao.deleteUserRecipe(recipe)

    fun searchUserRecipes(query: String): Flow<List<UserRecipeEntity>> = dao.searchUserRecipes(query)
}
