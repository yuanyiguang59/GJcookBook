package com.example.gjcookbook.data.pack

import android.content.Context
import android.net.Uri
import com.example.gjcookbook.data.image.RecipeImageStore
import com.example.gjcookbook.data.model.PresetTags
import com.example.gjcookbook.data.repository.RecipeRepository
import java.io.File

class RecipePackService(
    private val context: Context,
    private val repository: RecipeRepository,
    private val imageStore: RecipeImageStore,
    private val currentUser: () -> String?,
) {
    suspend fun exportOwnPack(): File {
        val user = currentUser() ?: error("请先登录")
        val own = RecipePackSelector.ownExportable(repository.getAllRecipes(), user)
        val packed = own.map { recipe ->
            val bytes = recipe.imageRefs.mapNotNull { ref -> imageStore.readBytes(ref) }
            PackedRecipe(recipe = recipe.copy(isFavorite = false), imageBytes = bytes)
        }
        val dir = File(context.cacheDir, "exports").also { it.mkdirs() }
        val dest = File(dir, "gjcookbook-${user}-${System.currentTimeMillis()}.zip")
        RecipePackCodec.write(
            RecipePack(
                exportedAt = System.currentTimeMillis(),
                exporter = user,
                recipes = packed,
            ),
            dest,
        )
        return dest
    }

    suspend fun importPack(uri: Uri): ImportResult {
        val user = currentUser() ?: error("请先登录")
        val pack = context.contentResolver.openInputStream(uri)?.use { RecipePackCodec.read(it) }
            ?: error("无法读取所选文件")
        return merge(pack, user)
    }

    suspend fun importPack(file: File): ImportResult {
        val user = currentUser() ?: error("请先登录")
        return merge(RecipePackCodec.read(file), user)
    }

    private suspend fun merge(pack: RecipePack, currentUser: String): ImportResult {
        val incoming = pack.recipes.map { it.recipe.copy(ownerId = it.recipe.ownerId.ifBlank { pack.exporter }) }
        val plan = RecipePackMerger.plan(
            local = repository.getAllRecipes(),
            incoming = incoming,
            exporter = pack.exporter,
            currentUser = currentUser,
        )
        val packedById = pack.recipes.associateBy { it.recipe.id }
        plan.upserts.forEach { recipe ->
            val packed = packedById[recipe.id]
            val localPaths = packed?.imageBytes.orEmpty().map { bytes ->
                imageStore.writeImportedImage(bytes)
            }
            val previous = repository.getRecipe(recipe.id)
            repository.applyImported(
                recipe.copy(
                    imageRefs = localPaths.ifEmpty {
                        recipe.imageRefs.filter { it.startsWith("res:") }
                    },
                ),
            )
            previous?.imageRefs
                ?.filterNot { it.startsWith("res:") }
                ?.let { imageStore.deleteFiles(it) }
            recipe.tags.filterNot { it in PresetTags.ALL }.forEach { tag ->
                repository.addCustomTag(tag)
            }
        }
        val imported = plan.upserts.size
        val skipped = plan.skippedIds.size
        val message = when {
            imported == 0 && skipped == 0 -> "菜谱包是空的"
            skipped == 0 -> "已导入 $imported 道菜"
            else -> "已导入 $imported 道菜，跳过 $skipped 道"
        }
        return ImportResult(imported = imported, skipped = skipped, message = message)
    }
}
