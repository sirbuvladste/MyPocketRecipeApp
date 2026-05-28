package com.vld.mypocketrecipe.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_recipes")
data class FavoriteRecipeEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val image: String
)

@Entity(tableName = "user_recipes")
data class UserRecipeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val ingredients: String,
    val instructions: String,
    val category: String = "Main Course",
    val imageUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    /** Non-zero for recipes auto-saved from the Spoonacular API when favourited. */
    val sourceApiId: Int = 0
)
