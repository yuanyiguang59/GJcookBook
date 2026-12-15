package com.example.gjcookbook.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gjcookbook.data.model.Recipe
import com.example.gjcookbook.data.repository.RecipeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ProfileUiState(
    val favorites: List<Recipe> = emptyList(),
    val myRecipes: List<Recipe> = emptyList(),
)

class ProfileViewModel(
    repository: RecipeRepository,
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        repository.observeFavorites(),
        repository.observeUserCreated(),
    ) { favorites, mine ->
        ProfileUiState(favorites = favorites, myRecipes = mine)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState(),
    )

    class Factory(
        private val repository: RecipeRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ProfileViewModel::class.java))
            return ProfileViewModel(repository) as T
        }
    }
}
