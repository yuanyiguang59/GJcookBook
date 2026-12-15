package com.example.gjcookbook.data.repository

import com.example.gjcookbook.data.model.Recipe
import kotlinx.coroutines.flow.Flow

interface RecipeRepository {
    fun observeRecipes(): Flow<List<Recipe>>
    fun observeFavorites(): Flow<List<Recipe>>
    fun observeUserCreated(): Flow<List<Recipe>>
    fun observeRecipe(id: String): Flow<Recipe?>
    suspend fun getRecipe(id: String): Recipe?
    suspend fun upsert(recipe: Recipe)
    suspend fun delete(id: String)
    suspend fun setFavorite(id: String, favorite: Boolean)
    suspend fun ensureSeeded()
}
