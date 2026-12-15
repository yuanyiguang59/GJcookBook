package com.example.gjcookbook.ui.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gjcookbook.data.model.Recipe
import com.example.gjcookbook.data.repository.RecipeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class CategoryItem(
    val tag: String,
    val count: Int,
)

data class CategoryUiState(
    val items: List<CategoryItem> = emptyList(),
    val isLoading: Boolean = true,
)

class CategoryViewModel(
    repository: RecipeRepository,
) : ViewModel() {

    val uiState: StateFlow<CategoryUiState> = combine(
        repository.observeAllTags(),
        repository.observeRecipes(),
    ) { tags, recipes ->
        CategoryUiState(
            items = tags.map { tag ->
                CategoryItem(
                    tag = tag,
                    count = recipes.count { tag in it.tags },
                )
            },
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CategoryUiState(),
    )

    class Factory(
        private val repository: RecipeRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(CategoryViewModel::class.java))
            return CategoryViewModel(repository) as T
        }
    }
}

data class TagRecipesUiState(
    val tag: String,
    val recipes: List<Recipe> = emptyList(),
    val isLoading: Boolean = true,
)

class TagRecipesViewModel(
    private val tag: String,
    repository: RecipeRepository,
) : ViewModel() {

    val uiState: StateFlow<TagRecipesUiState> = repository.observeRecipes()
        .map { list ->
            TagRecipesUiState(
                tag = tag,
                recipes = list.filter { tag in it.tags },
                isLoading = false,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TagRecipesUiState(tag = tag),
        )

    class Factory(
        private val tag: String,
        private val repository: RecipeRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(TagRecipesViewModel::class.java))
            return TagRecipesViewModel(tag, repository) as T
        }
    }
}
