package com.example.gjcookbook.data.repository

import com.example.gjcookbook.data.model.Recipe
import com.example.gjcookbook.data.seed.SampleRecipes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** In-memory repository for unit tests and previews. */
class FakeRecipeRepository(
    initial: List<Recipe> = SampleRecipes.ALL,
) : RecipeRepository {

    private val recipes = MutableStateFlow(initial)

    override fun observeRecipes(): Flow<List<Recipe>> = recipes

    override fun observeFavorites(): Flow<List<Recipe>> =
        recipes.map { list -> list.filter { it.isFavorite } }

    override fun observeUserCreated(): Flow<List<Recipe>> =
        recipes.map { list -> list.filter { it.isUserCreated } }

    override fun observeRecipe(id: String): Flow<Recipe?> =
        recipes.map { list -> list.find { it.id == id } }

    override suspend fun getRecipe(id: String): Recipe? =
        recipes.value.find { it.id == id }

    override suspend fun upsert(recipe: Recipe) {
        recipes.update { current ->
            val without = current.filterNot { it.id == recipe.id }
            without + recipe
        }
    }

    override suspend fun delete(id: String) {
        recipes.update { current -> current.filterNot { it.id == id } }
    }

    override suspend fun setFavorite(id: String, favorite: Boolean) {
        recipes.update { current ->
            current.map {
                if (it.id == id) it.copy(isFavorite = favorite, updatedAt = System.currentTimeMillis())
                else it
            }
        }
    }

    override suspend fun ensureSeeded() {
        if (recipes.value.isEmpty()) {
            recipes.value = SampleRecipes.ALL
        }
    }
}
