package com.example.gjcookbook.data.repository

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingRepositoryTest {
    private val repository = FakeShoppingRepository()

    @Test
    fun addToggleClearAndDelete() = runTest {
        repository.addItems(
            names = listOf("鸡蛋", "番茄"),
            recipeId = "tomato-egg",
            recipeName = "番茄炒蛋",
        )
        var items = repository.observeItems().first()
        assertEquals(2, items.size)
        assertEquals("番茄炒蛋", items.first { it.name == "鸡蛋" }.recipeName)

        val egg = items.first { it.name == "鸡蛋" }
        repository.setBought(egg.id, true)
        items = repository.observeItems().first()
        assertTrue(items.first { it.id == egg.id }.isBought)
        assertTrue(items.any { it.isBought })

        repository.clearBought()
        items = repository.observeItems().first()
        assertEquals(1, items.size)
        assertFalse(items.first().isBought)

        repository.delete(items.first().id)
        assertTrue(repository.observeItems().first().isEmpty())
    }

    @Test
    fun sameIngredientFromDifferentRecipesKeepsDistinctRecipeNames() = runTest {
        repository.addItems(
            names = listOf("鸡蛋"),
            recipeId = "tomato-egg",
            recipeName = "番茄炒蛋",
        )
        repository.addItems(
            names = listOf("鸡蛋"),
            recipeId = "egg-custard",
            recipeName = "蒸蛋羹",
        )
        repository.addItems(names = listOf("鸡蛋"))

        val eggs = repository.observeItems().first().filter { it.name == "鸡蛋" }
        assertEquals(3, eggs.size)
        assertEquals(
            setOf("番茄炒蛋", "蒸蛋羹", null),
            eggs.map { it.recipeName }.toSet(),
        )
        assertEquals(2, eggs.mapNotNull { it.recipeId }.distinct().size)
        assertNull(eggs.first { it.recipeName == null }.recipeId)
    }
}
