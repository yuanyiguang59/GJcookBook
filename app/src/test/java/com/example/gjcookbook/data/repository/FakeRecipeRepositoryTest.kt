package com.example.gjcookbook.data.repository

import com.example.gjcookbook.data.model.Recipe
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeRecipeRepositoryTest {

    private val repository = FakeRecipeRepository()

    @Test
    fun observeRecipes_returnsAtLeastEightItems() = runTest {
        assertTrue(repository.observeRecipes().first().size >= 8)
    }

    @Test
    fun observeRecipes_idsAreUnique() = runTest {
        val ids = repository.observeRecipes().first().map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun observeRecipes_eachHasNonEmptyIngredientsAndSteps() = runTest {
        repository.observeRecipes().first().forEach { recipe ->
            assertTrue(recipe.id.isNotBlank())
            assertTrue(recipe.title.isNotBlank())
            assertTrue(recipe.ingredients.isNotEmpty())
            assertTrue(recipe.ingredients.all { it.isNotBlank() })
            assertTrue(recipe.steps.isNotEmpty())
            assertTrue(recipe.steps.all { it.isNotBlank() })
            assertTrue(recipe.tags.isNotEmpty())
        }
    }

    @Test
    fun getRecipe_returnsMatchingRecipe() = runTest {
        val first = repository.observeRecipes().first().first()
        val found = repository.getRecipe(first.id)
        assertNotNull(found)
        assertEquals(first, found)
    }

    @Test
    fun getRecipe_unknownId_returnsNull() = runTest {
        assertNull(repository.getRecipe("does-not-exist"))
    }

    @Test
    fun getRecipe_differentIds_returnDistinctContent() = runTest {
        val tomatoEgg = repository.getRecipe("tomato-egg")
        val braisedPork = repository.getRecipe("braised-pork")
        assertNotNull(tomatoEgg)
        assertNotNull(braisedPork)
        assertTrue(tomatoEgg!!.title != braisedPork!!.title)
        assertTrue(tomatoEgg.ingredients != braisedPork.ingredients)
        assertTrue(tomatoEgg.steps != braisedPork.steps)
    }

    @Test
    fun setFavorite_updatesFavoriteFlag() = runTest {
        repository.setFavorite("tomato-egg", true)
        val recipe = repository.getRecipe("tomato-egg")
        assertNotNull(recipe)
        assertTrue(recipe!!.isFavorite)
        assertEquals(1, repository.observeFavorites().first().size)
        repository.setFavorite("tomato-egg", false)
        assertFalse(repository.getRecipe("tomato-egg")!!.isFavorite)
    }

    @Test
    fun delete_removesRecipe() = runTest {
        repository.delete("tomato-egg")
        assertNull(repository.getRecipe("tomato-egg"))
    }

    @Test
    fun upsert_userRecipe_appearsInUserCreated() = runTest {
        repository.upsert(
            Recipe(
                id = "mine-1",
                title = "我的菜",
                cookTimeMinutes = 10,
                tags = listOf("家常"),
                imageRefs = emptyList(),
                ingredients = listOf("盐"),
                steps = listOf("撒盐"),
                isUserCreated = true,
            ),
        )
        val mine = repository.observeUserCreated().first()
        assertTrue(mine.any { it.id == "mine-1" })
    }
}
