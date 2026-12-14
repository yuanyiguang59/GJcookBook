package com.example.gjcookbook.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeRecipeRepositoryTest {

    private val repository = FakeRecipeRepository()

    @Test
    fun getRecipes_returnsAtLeastEightItems() {
        assertTrue(repository.getRecipes().size >= 8)
    }

    @Test
    fun getRecipes_idsAreUnique() {
        val ids = repository.getRecipes().map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun getRecipes_eachHasNonEmptyIngredientsAndSteps() {
        repository.getRecipes().forEach { recipe ->
            assertTrue(recipe.id.isNotBlank())
            assertTrue(recipe.title.isNotBlank())
            assertTrue(recipe.ingredients.isNotEmpty())
            assertTrue(recipe.ingredients.all { it.isNotBlank() })
            assertTrue(recipe.steps.isNotEmpty())
            assertTrue(recipe.steps.all { it.isNotBlank() })
        }
    }

    @Test
    fun getRecipeById_returnsMatchingRecipe() {
        val first = repository.getRecipes().first()
        val found = repository.getRecipeById(first.id)
        assertNotNull(found)
        assertEquals(first, found)
    }
}
