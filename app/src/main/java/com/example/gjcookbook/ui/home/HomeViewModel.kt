package com.example.gjcookbook.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gjcookbook.data.model.Recipe
import com.example.gjcookbook.data.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val recipes: List<Recipe> = emptyList(),
    val availableTags: List<String> = emptyList(),
    val query: String = "",
    val selectedTag: String? = null,
    val isLoading: Boolean = true,
)

class HomeViewModel(
    private val repository: RecipeRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedTag = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeRecipes(),
        repository.observeAllTags(),
        query,
        selectedTag,
    ) { recipes, tags, q, tag ->
        val filtered = recipes.filter { recipe ->
            val matchesQuery = q.isBlank() ||
                recipe.title.contains(q, ignoreCase = true) ||
                recipe.ingredients.any { it.contains(q, ignoreCase = true) }
            val matchesTag = tag == null || recipe.tags.contains(tag)
            matchesQuery && matchesTag
        }
        HomeUiState(
            recipes = filtered,
            availableTags = tags,
            query = q,
            selectedTag = tag,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onTagSelected(tag: String?) {
        selectedTag.value = if (selectedTag.value == tag) null else tag
    }

    class Factory(
        private val repository: RecipeRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(HomeViewModel::class.java))
            return HomeViewModel(repository) as T
        }
    }
}
