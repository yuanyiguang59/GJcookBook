package com.example.gjcookbook.data.repository

import com.example.gjcookbook.data.image.RecipeImageStore
import com.example.gjcookbook.data.local.RecipeDao
import com.example.gjcookbook.data.local.toEntity
import com.example.gjcookbook.data.local.toModel
import com.example.gjcookbook.data.model.Recipe
import com.example.gjcookbook.data.seed.SampleRecipes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class RoomRecipeRepository(
    private val dao: RecipeDao,
    private val imageStore: RecipeImageStore,
) : RecipeRepository {

    private val seedMutex = Mutex()

    override fun observeRecipes(): Flow<List<Recipe>> =
        dao.observeAll().map { list -> list.map { it.toModel() } }

    override fun observeFavorites(): Flow<List<Recipe>> =
        dao.observeFavorites().map { list -> list.map { it.toModel() } }

    override fun observeUserCreated(): Flow<List<Recipe>> =
        dao.observeUserCreated().map { list -> list.map { it.toModel() } }

    override fun observeRecipe(id: String): Flow<Recipe?> =
        dao.observeById(id).map { it?.toModel() }

    override suspend fun getRecipe(id: String): Recipe? = dao.getById(id)?.toModel()

    override suspend fun upsert(recipe: Recipe) {
        dao.upsert(recipe.toEntity())
    }

    override suspend fun delete(id: String) {
        val existing = dao.getById(id)
        if (existing != null) {
            imageStore.deleteFiles(existing.imageRefs)
            dao.deleteById(id)
        }
    }

    override suspend fun setFavorite(id: String, favorite: Boolean) {
        dao.setFavorite(id, favorite, System.currentTimeMillis())
    }

    override suspend fun ensureSeeded() = seedMutex.withLock {
        if (dao.count() == 0) {
            dao.insertAll(SampleRecipes.ALL.map { it.toEntity() })
        }
    }
}
