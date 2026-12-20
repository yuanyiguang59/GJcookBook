package com.example.gjcookbook.data.repository

import com.example.gjcookbook.data.image.RecipeImageStore
import com.example.gjcookbook.data.local.RecipeDao
import com.example.gjcookbook.data.local.TagDao
import com.example.gjcookbook.data.local.TagEntity
import com.example.gjcookbook.data.local.toEntity
import com.example.gjcookbook.data.local.toModel
import com.example.gjcookbook.data.model.PresetTags
import com.example.gjcookbook.data.model.Recipe
import com.example.gjcookbook.data.model.TagCatalog
import com.example.gjcookbook.data.seed.SampleRecipes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class RoomRecipeRepository(
    private val dao: RecipeDao,
    private val tagDao: TagDao,
    private val imageStore: RecipeImageStore,
    private val currentUser: () -> String?,
    private val sessionUser: Flow<String?>,
) : RecipeRepository {

    private val seedMutex = Mutex()

    override fun observeRecipes(): Flow<List<Recipe>> =
        dao.observeAll().map { list -> list.map { it.toModel() } }

    override fun observeFavorites(): Flow<List<Recipe>> =
        dao.observeFavorites().map { list -> list.map { it.toModel() } }

    override fun observeUserCreated(): Flow<List<Recipe>> =
        combine(sessionUser, dao.observeAll()) { user, list ->
            if (user.isNullOrBlank()) {
                emptyList()
            } else {
                list.filter { it.isUserCreated && it.ownerId == user }
                    .sortedByDescending { it.updatedAt }
                    .map { it.toModel() }
            }
        }

    override fun observeRecipe(id: String): Flow<Recipe?> =
        dao.observeById(id).map { it?.toModel() }

    override fun observeCustomTags(): Flow<List<String>> =
        tagDao.observeAll().map { list -> list.map { it.name } }

    override fun observeAllTags(): Flow<List<String>> =
        observeCustomTags().map { TagCatalog.allAvailable(it) }

    override suspend fun getRecipe(id: String): Recipe? = dao.getById(id)?.toModel()

    override suspend fun getAllRecipes(): List<Recipe> = dao.getAll().map { it.toModel() }

    override suspend fun upsert(recipe: Recipe) {
        val existing = dao.getById(recipe.id)?.toModel()
        if (existing != null && !existing.canModify(currentUser())) {
            throw IllegalStateException("只能修改自己的菜")
        }
        val user = currentUser()
        val toSave = if (recipe.isUserCreated) {
            val owner = recipe.ownerId.ifBlank { user.orEmpty() }
            if (user.isNullOrBlank() || owner != user) {
                throw IllegalStateException("只能保存自己的菜")
            }
            recipe.copy(ownerId = owner)
        } else {
            recipe
        }
        dao.upsert(toSave.toEntity())
    }

    override suspend fun delete(id: String) {
        val existing = dao.getById(id)?.toModel() ?: return
        if (!existing.canModify(currentUser())) {
            throw IllegalStateException("只能删除自己的菜")
        }
        imageStore.deleteFiles(existing.imageRefs.filterNot { it.startsWith("res:") })
        dao.deleteById(id)
    }

    override suspend fun setFavorite(id: String, favorite: Boolean) {
        dao.setFavorite(id, favorite, System.currentTimeMillis())
    }

    override suspend fun addCustomTag(name: String): Result<Unit> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return Result.failure(IllegalArgumentException("标签不能为空"))
        if (trimmed in PresetTags.ALL) return Result.failure(IllegalArgumentException("该标签已在预置列表中"))
        tagDao.insert(TagEntity(name = trimmed))
        return Result.success(Unit)
    }

    override suspend fun deleteCustomTag(name: String): Result<Unit> {
        if (name in PresetTags.ALL) {
            return Result.failure(IllegalArgumentException("预置标签不可删除"))
        }
        if (isTagInUse(name)) {
            return Result.failure(IllegalStateException("有菜谱正在使用该标签，请先解除后再删除"))
        }
        tagDao.delete(name)
        return Result.success(Unit)
    }

    override suspend fun isTagInUse(name: String): Boolean =
        dao.getAll().any { name in it.tags }

    override suspend fun ensureSeeded() = seedMutex.withLock {
        if (dao.count() == 0) {
            dao.insertAll(SampleRecipes.ALL.map { it.toEntity() })
        } else {
            syncSampleImages()
        }
    }

    override suspend fun claimUnownedRecipes(ownerId: String) {
        dao.claimUnowned(ownerId)
    }

    override suspend fun applyImported(recipe: Recipe) {
        dao.upsert(recipe.toEntity())
    }

    private suspend fun syncSampleImages() {
        SampleRecipes.ALL.forEach { sample ->
            val existing = dao.getById(sample.id) ?: return@forEach
            if (!existing.isUserCreated && existing.imageRefs != sample.imageRefs) {
                dao.upsert(
                    existing.copy(
                        imageRefs = sample.imageRefs,
                        updatedAt = System.currentTimeMillis(),
                    ),
                )
            }
        }
    }
}
