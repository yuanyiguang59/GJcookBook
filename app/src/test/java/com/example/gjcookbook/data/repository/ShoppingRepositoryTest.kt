package com.example.gjcookbook.data.repository

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingRepositoryTest {
    private val repository = FakeShoppingRepository()

    @Test
    fun addToggleClearAndDelete() = runTest {
        repository.addItems(listOf("鸡蛋", "番茄"), recipeId = "tomato-egg")
        var items = repository.observeItems().first()
        assertEquals(2, items.size)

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
}
