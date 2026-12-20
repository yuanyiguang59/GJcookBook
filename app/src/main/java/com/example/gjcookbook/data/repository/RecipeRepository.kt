package com.example.gjcookbook.data.repository

import com.example.gjcookbook.data.model.Recipe
import kotlinx.coroutines.flow.Flow

interface RecipeRepository {
    fun observeRecipes(): Flow<List<Recipe>>
    fun observeFavorites(): Flow<List<Recipe>>
    fun observeUserCreated(): Flow<List<Recipe>>
    fun observeRecipe(id: String): Flow<Recipe?>
    fun observeCustomTags(): Flow<List<String>>
    fun observeAllTags(): Flow<List<String>>
    suspend fun getRecipe(id: String): Recipe?
    suspend fun getAllRecipes(): List<Recipe>
    suspend fun upsert(recipe: Recipe)
    suspend fun delete(id: String)
    suspend fun setFavorite(id: String, favorite: Boolean)
    suspend fun addCustomTag(name: String): Result<Unit>
    suspend fun deleteCustomTag(name: String): Result<Unit>
    suspend fun isTagInUse(name: String): Boolean
    suspend fun ensureSeeded()
    suspend fun claimUnownedRecipes(ownerId: String)
    suspend fun applyImported(recipe: Recipe)
}
