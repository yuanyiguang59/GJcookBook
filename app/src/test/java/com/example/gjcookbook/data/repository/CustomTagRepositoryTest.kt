package com.example.gjcookbook.data.repository

import com.example.gjcookbook.data.model.Recipe
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CustomTagRepositoryTest {
    @Test
    fun addAndListCustomTag() = runTest {
        val repository = FakeRecipeRepository(initial = emptyList())
        assertTrue(repository.addCustomTag("减脂").isSuccess)
        assertTrue(repository.observeAllTags().first().contains("减脂"))
    }

    @Test
    fun deleteBlockedWhenInUse() = runTest {
        val repository = FakeRecipeRepository(
            initial = listOf(
                Recipe(
                    id = "1",
                    title = "沙拉",
                    cookTimeMinutes = 10,
                    tags = listOf("减脂"),
                    imageRefs = emptyList(),
                    ingredients = listOf("生菜"),
                    steps = listOf("拌"),
                    isUserCreated = true,
                ),
            ),
            initialCustomTags = listOf("减脂"),
        )
        val result = repository.deleteCustomTag("减脂")
        assertTrue(result.isFailure)
        assertTrue(repository.observeCustomTags().first().contains("减脂"))
    }

    @Test
    fun deleteAllowedWhenUnused() = runTest {
        val repository = FakeRecipeRepository(
            initial = emptyList(),
            initialCustomTags = listOf("减脂"),
        )
        assertTrue(repository.deleteCustomTag("减脂").isSuccess)
        assertFalse(repository.observeCustomTags().first().contains("减脂"))
    }
}
