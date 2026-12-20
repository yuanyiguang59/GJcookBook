package com.example.gjcookbook.ui.edit

import com.example.gjcookbook.data.model.Recipe
import com.example.gjcookbook.data.repository.FakeRecipeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeEditViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeRecipeRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeRecipeRepository(initial = emptyList())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun validate_requiresTitleTagsIngredientsSteps() = runTest {
        val vm = RecipeEditViewModel(null, repository, "tester")
        assertEquals("请填写菜名", vm.validate())
        vm.updateTitle("番茄炒蛋")
        assertEquals("请至少选择一个标签", vm.validate())
        vm.toggleTag("家常")
        assertEquals("请填写原料", vm.validate())
        vm.updateIngredients(listOf("鸡蛋", "番茄"))
        assertEquals("请填写步骤", vm.validate())
        vm.updateSteps(listOf("炒一下"))
        assertNull(vm.validate())
    }

    @Test
    fun save_createsUserRecipe() = runTest {
        val vm = RecipeEditViewModel(null, repository, "tester")
        vm.updateTitle("新菜")
        vm.toggleTag("家常")
        vm.updateCookTime(20)
        vm.updateIngredients(listOf("盐"))
        vm.updateSteps(listOf("调味"))
        var savedId: String? = null
        vm.save { savedId = it }
        advanceUntilIdle()
        assertNotNull(savedId)
        val recipe = repository.getRecipe(savedId!!)
        assertNotNull(recipe)
        assertTrue(recipe!!.isUserCreated)
        assertEquals("新菜", recipe.title)
        assertEquals(20, recipe.cookTimeMinutes)
        assertEquals(listOf("家常"), recipe.tags)
    }

    @Test
    fun edit_loadsExistingRecipe() = runTest {
        repository.upsert(
            Recipe(
                id = "x1",
                title = "旧菜",
                cookTimeMinutes = 30,
                tags = listOf("川菜"),
                imageRefs = emptyList(),
                ingredients = listOf("辣椒"),
                steps = listOf("炒"),
                isUserCreated = true,
            ),
        )
        val vm = RecipeEditViewModel("x1", repository, "tester")
        advanceUntilIdle()
        val state = vm.uiState.value
        assertEquals("旧菜", state.title)
        assertEquals(setOf("川菜"), state.selectedTags)
        assertEquals(30, state.cookTimeMinutes)
        assertTrue(state.isEdit)
    }

    @Test
    fun createCustomTag_selectsAndLists() = runTest {
        val vm = RecipeEditViewModel(null, repository, "tester")
        vm.createCustomTag("减脂")
        advanceUntilIdle()
        assertTrue(repository.observeCustomTags().first().contains("减脂"))
        assertTrue(vm.uiState.value.selectedTags.contains("减脂"))
    }
}
