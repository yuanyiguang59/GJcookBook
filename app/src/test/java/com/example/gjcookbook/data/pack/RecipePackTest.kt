package com.example.gjcookbook.data.pack

import com.example.gjcookbook.data.model.Recipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class RecipePackTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun exportFields_roundTripKeepsRecipeContentAndOmitsFavorite() {
        val recipe = sample(
            id = "mine-1",
            title = "红烧排骨",
            ownerId = "alice",
            favorite = true,
        )
        val selected = RecipePackSelector.ownExportable(
            recipes = listOf(
                recipe,
                sample(id = "tomato-egg", title = "番茄炒蛋", ownerId = "", userCreated = false),
                sample(id = "bob-1", title = "糖醋鱼", ownerId = "bob"),
            ),
            ownerId = "alice",
        )
        assertEquals(listOf("mine-1"), selected.map { it.id })

        val zip = File(tempFolder.root, "pack.zip")
        RecipePackCodec.write(
            RecipePack(
                exportedAt = 100L,
                exporter = "alice",
                recipes = selected.map {
                    PackedRecipe(
                        recipe = it.copy(isFavorite = false),
                        imageBytes = listOf(byteArrayOf(1, 2, 3, 4)),
                    )
                },
            ),
            zip,
        )

        val loaded = RecipePackCodec.read(zip)
        assertEquals(RecipePack.FORMAT, loaded.format)
        assertEquals("alice", loaded.exporter)
        assertEquals(1, loaded.recipes.size)
        val packed = loaded.recipes.first().recipe
        assertEquals("mine-1", packed.id)
        assertEquals("红烧排骨", packed.title)
        assertEquals(25, packed.cookTimeMinutes)
        assertEquals(listOf("家常"), packed.tags)
        assertEquals(listOf("排骨"), packed.ingredients)
        assertEquals(listOf("炖"), packed.steps)
        assertEquals("alice", packed.ownerId)
        assertEquals(11L, packed.createdAt)
        assertEquals(22L, packed.updatedAt)
        assertFalse(packed.isFavorite)
        assertEquals(1, loaded.recipes.first().imageBytes.size)
        assertTrue(loaded.recipes.first().imageBytes.first().contentEquals(byteArrayOf(1, 2, 3, 4)))
    }

    @Test
    fun import_cannotOverwriteOthersRecipes() {
        val local = listOf(
            sample(id = "bob-1", title = "糖醋鱼", ownerId = "bob"),
            sample(id = "alice-1", title = "红烧排骨", ownerId = "alice"),
        )
        val incoming = listOf(
            sample(id = "bob-1", title = "被改掉的糖醋鱼", ownerId = "alice"),
            sample(id = "alice-2", title = "可乐鸡翅", ownerId = "alice"),
        )
        val plan = RecipePackMerger.plan(
            local = local,
            incoming = incoming,
            exporter = "alice",
            currentUser = "bob",
        )
        assertEquals(listOf("alice-2"), plan.upserts.map { it.id })
        assertTrue(plan.skippedIds.contains("bob-1"))
        assertEquals("糖醋鱼", local.first { it.id == "bob-1" }.title)
    }

    @Test
    fun import_ownConflict_laterImportOverwrites() {
        val local = listOf(
            sample(id = "mine-1", title = "旧版红烧排骨", ownerId = "alice", favorite = true),
        )
        val incoming = listOf(
            sample(id = "mine-1", title = "新版红烧排骨", ownerId = "alice"),
        )
        val plan = RecipePackMerger.plan(
            local = local,
            incoming = incoming,
            exporter = "alice",
            currentUser = "alice",
        )
        assertEquals(1, plan.upserts.size)
        assertEquals("新版红烧排骨", plan.upserts.first().title)
        assertTrue(plan.upserts.first().isFavorite)
        assertTrue(plan.skippedIds.isEmpty())
    }

    @Test
    fun import_otherPersonPack_updatesTheirRecipesButNotMine() {
        val local = listOf(
            sample(id = "alice-1", title = "旧排骨", ownerId = "alice"),
            sample(id = "bob-1", title = "糖醋鱼", ownerId = "bob"),
        )
        val incoming = listOf(
            sample(id = "alice-1", title = "新排骨", ownerId = "alice"),
        )
        val plan = RecipePackMerger.plan(
            local = local,
            incoming = incoming,
            exporter = "alice",
            currentUser = "bob",
        )
        assertEquals(listOf("alice-1"), plan.upserts.map { it.id })
        assertEquals("新排骨", plan.upserts.first().title)
    }

    private fun sample(
        id: String,
        title: String,
        ownerId: String,
        userCreated: Boolean = true,
        favorite: Boolean = false,
    ) = Recipe(
        id = id,
        title = title,
        cookTimeMinutes = 25,
        tags = listOf("家常"),
        imageRefs = emptyList(),
        ingredients = listOf("排骨"),
        steps = listOf("炖"),
        isFavorite = favorite,
        isUserCreated = userCreated,
        createdAt = 11L,
        updatedAt = 22L,
        ownerId = ownerId,
    )
}
