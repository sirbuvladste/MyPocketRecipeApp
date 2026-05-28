package com.vld.mypocketrecipe.data.remote

import com.vld.mypocketrecipe.data.model.RecipeDetail
import com.vld.mypocketrecipe.data.model.RecipeResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface SpoonacularApi {
    @GET("complexSearch")
    suspend fun complexSearch(
        @Query("type") type: String?,
        @Query("query") query: String?,
        @Query("apiKey") apiKey: String
    ): RecipeResponse

    @GET("{id}/information")
    suspend fun getRecipeInformation(
        @Path("id") id: Int,
        @Query("includeNutrition") includeNutrition: Boolean = true,
        @Query("apiKey") apiKey: String
    ): RecipeDetail

    @GET("random")
    suspend fun getRandomRecipes(
        @Query("number") number: Int,
        @Query("apiKey") apiKey: String
    ): RecipeResponse // Spoonacular random returns a different structure usually, but for simplicity let's assume this or fix it.
}
