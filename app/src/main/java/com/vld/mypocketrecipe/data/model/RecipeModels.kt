package com.vld.mypocketrecipe.data.model

import com.google.gson.annotations.SerializedName

data class RecipeResponse(
    val results: List<RecipeSummary>
)

data class RecipeSummary(
    val id: Int,
    val title: String,
    val image: String
)

data class RecipeDetail(
    val id: Int,
    val title: String,
    val image: String,
    val summary: String,
    val instructions: String?,
    val extendedIngredients: List<Ingredient>,
    val nutrition: Nutrition?
)

data class Ingredient(
    val id: Int,
    val original: String,
    val name: String,
    val amount: Double,
    val unit: String
)

data class Nutrition(
    val nutrients: List<Nutrient>
)

data class Nutrient(
    val name: String,
    val amount: Double,
    val unit: String
)
