package com.example.gjcookbook.ui.home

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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeRecipeRepository
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeRecipeRepository(
            initial = listOf(
                Recipe(
                    id = "1",
                    title = "番茄炒蛋",
                    cookTimeMinutes = 15,
                    tags = listOf("家常", "快手"),
                    imageRefs = emptyList(),
                    ingredients = listOf("鸡蛋", "番茄"),
                    steps = listOf("炒"),
                ),
                Recipe(
                    id = "2",
                    title = "麻婆豆腐",
                    cookTimeMinutes = 30,
                    tags = listOf("川菜", "下饭"),
                    imageRefs = emptyList(),
                    ingredients = listOf("豆腐", "牛肉末"),
                    steps = listOf("焖"),
                ),
            ),
        )
        viewModel = HomeViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun queryByTitle_filtersRecipes() = runTest {
        viewModel.onQueryChange("番茄")
        advanceUntilIdle()
        val state = viewModel.uiState.first { !it.isLoading && it.query == "番茄" }
        assertEquals(1, state.recipes.size)
        assertEquals("番茄炒蛋", state.recipes.first().title)
    }

    @Test
    fun queryByIngredient_filtersRecipes() = runTest {
        viewModel.onQueryChange("豆腐")
        advanceUntilIdle()
        val state = viewModel.uiState.first { !it.isLoading && it.query == "豆腐" }
        assertEquals(1, state.recipes.size)
        assertEquals("麻婆豆腐", state.recipes.first().title)
    }

    @Test
    fun tagFilter_filtersRecipes() = runTest {
        viewModel.onTagSelected("川菜")
        advanceUntilIdle()
        val state = viewModel.uiState.first { !it.isLoading && it.selectedTag == "川菜" }
        assertEquals(1, state.recipes.size)
        assertTrue(state.recipes.first().tags.contains("川菜"))
    }

    @Test
    fun tagFilter_toggleOff_clearsFilter() = runTest {
        viewModel.onTagSelected("川菜")
        viewModel.onTagSelected("川菜")
        advanceUntilIdle()
        val state = viewModel.uiState.first { !it.isLoading && it.selectedTag == null }
        assertEquals(2, state.recipes.size)
    }
}
