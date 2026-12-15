package com.example.gjcookbook.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gjcookbook.data.model.Recipe
import com.example.gjcookbook.data.repository.RecipeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RecipeDetailUiState(
    val recipe: Recipe? = null,
    val isLoading: Boolean = true,
)

class RecipeDetailViewModel(
    private val recipeId: String,
    private val repository: RecipeRepository,
) : ViewModel() {

    val uiState: StateFlow<RecipeDetailUiState> = repository.observeRecipe(recipeId)
        .map { RecipeDetailUiState(recipe = it, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RecipeDetailUiState(),
        )

    fun toggleFavorite() {
        val recipe = uiState.value.recipe ?: return
        viewModelScope.launch {
            repository.setFavorite(recipe.id, !recipe.isFavorite)
        }
    }

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.delete(recipeId)
            onDone()
        }
    }

    class Factory(
        private val recipeId: String,
        private val repository: RecipeRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(RecipeDetailViewModel::class.java))
            return RecipeDetailViewModel(recipeId, repository) as T
        }
    }
}
