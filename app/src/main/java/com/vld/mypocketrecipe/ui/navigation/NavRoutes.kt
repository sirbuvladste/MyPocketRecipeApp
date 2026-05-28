package com.vld.mypocketrecipe.ui.navigation

sealed class Screen(val route: String) {
    object CategoryExplorer : Screen("category_explorer")
    object RecipeList : Screen("recipe_list/{category}") {
        fun createRoute(category: String) = "recipe_list/$category"
    }
    object RecipeDetail : Screen("recipe_detail/{recipeId}?isUserRecipe={isUserRecipe}") {
        fun createRoute(recipeId: Int, isUserRecipe: Boolean = false) = "recipe_detail/$recipeId?isUserRecipe=$isUserRecipe"
    }
    object MyPocket : Screen("my_pocket")
    object CreateRecipe : Screen("create_recipe")
    object EditRecipe : Screen("edit_recipe/{recipeId}") {
        fun createRoute(recipeId: Int) = "edit_recipe/$recipeId"
    }
    object Settings : Screen("settings")
}
