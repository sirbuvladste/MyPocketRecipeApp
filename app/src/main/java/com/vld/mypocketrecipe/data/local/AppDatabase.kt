package com.vld.mypocketrecipe.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [FavoriteRecipeEntity::class, UserRecipeEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao

    companion object {
        /**
         * v1 -> v2: adds the sourceApiId column (default 0 = user-created recipe;
         * non-zero = auto-saved from the Spoonacular API when favourited).
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE user_recipes ADD COLUMN sourceApiId INTEGER NOT NULL DEFAULT 0"
                )
            }
        }
    }
}
