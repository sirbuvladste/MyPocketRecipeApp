package com.vld.mypocketrecipe.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Query("SELECT * FROM favorite_recipes")
    fun getAllFavorites(): Flow<List<FavoriteRecipeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(recipe: FavoriteRecipeEntity)

    @Delete
    suspend fun deleteFavorite(recipe: FavoriteRecipeEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_recipes WHERE id = :id)")
    suspend fun isFavorite(id: Int): Boolean

    /** All user_recipes rows — used internally. */
    @Query("SELECT * FROM user_recipes ORDER BY createdAt DESC")
    fun getAllUserRecipes(): Flow<List<UserRecipeEntity>>

    /** Only recipes created by the user (excludes auto-saved API favourites). */
    @Query("SELECT * FROM user_recipes WHERE sourceApiId = 0 ORDER BY createdAt DESC")
    fun getUserCreations(): Flow<List<UserRecipeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserRecipe(recipe: UserRecipeEntity)

    @Delete
    suspend fun deleteUserRecipe(recipe: UserRecipeEntity)

    @Query("SELECT * FROM user_recipes WHERE id = :id")
    suspend fun getUserRecipeById(id: Int): UserRecipeEntity?

    @Query("SELECT * FROM user_recipes WHERE title LIKE '%' || :searchQuery || '%'")
    fun searchUserRecipes(searchQuery: String): Flow<List<UserRecipeEntity>>

    /** Returns the locally-saved copy of an API recipe (null if not yet saved). */
    @Query("SELECT * FROM user_recipes WHERE sourceApiId = :sourceApiId LIMIT 1")
    suspend fun getUserRecipeBySourceApiId(sourceApiId: Int): UserRecipeEntity?
}
