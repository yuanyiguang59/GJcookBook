package com.example.gjcookbook.data.repository

import com.example.gjcookbook.data.model.PresetTags
import com.example.gjcookbook.data.model.Recipe
import com.example.gjcookbook.data.model.TagCatalog
import com.example.gjcookbook.data.seed.SampleRecipes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** In-memory repository for unit tests and previews. */
class FakeRecipeRepository(
    initial: List<Recipe> = SampleRecipes.ALL,
    initialCustomTags: List<String> = emptyList(),
) : RecipeRepository {

    private val recipes = MutableStateFlow(initial)
    private val customTags = MutableStateFlow(initialCustomTags)

    override fun observeRecipes(): Flow<List<Recipe>> = recipes

    override fun observeFavorites(): Flow<List<Recipe>> =
        recipes.map { list -> list.filter { it.isFavorite } }

    override fun observeUserCreated(): Flow<List<Recipe>> =
        recipes.map { list -> list.filter { it.isUserCreated } }

    override fun observeRecipe(id: String): Flow<Recipe?> =
        recipes.map { list -> list.find { it.id == id } }

    override fun observeCustomTags(): Flow<List<String>> = customTags

    override fun observeAllTags(): Flow<List<String>> =
        customTags.map { TagCatalog.allAvailable(it) }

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

    override suspend fun addCustomTag(name: String): Result<Unit> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return Result.failure(IllegalArgumentException("标签不能为空"))
        if (trimmed in PresetTags.ALL) return Result.failure(IllegalArgumentException("该标签已在预置列表中"))
        customTags.update { current -> if (trimmed in current) current else current + trimmed }
        return Result.success(Unit)
    }

    override suspend fun deleteCustomTag(name: String): Result<Unit> {
        if (name in PresetTags.ALL) {
            return Result.failure(IllegalArgumentException("预置标签不可删除"))
        }
        if (isTagInUse(name)) {
            return Result.failure(IllegalStateException("有菜谱正在使用该标签，请先解除后再删除"))
        }
        customTags.update { it.filterNot { tag -> tag == name } }
        return Result.success(Unit)
    }

    override suspend fun isTagInUse(name: String): Boolean =
        recipes.value.any { name in it.tags }

    override suspend fun ensureSeeded() {
        if (recipes.value.isEmpty()) {
            recipes.value = SampleRecipes.ALL
        }
    }
}
