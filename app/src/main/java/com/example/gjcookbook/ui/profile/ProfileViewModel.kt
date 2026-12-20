package com.example.gjcookbook.ui.profile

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
import kotlinx.coroutines.flow.update

data class ProfileUiState(
    val favorites: List<Recipe> = emptyList(),
    val myRecipes: List<Recipe> = emptyList(),
    val message: String? = null,
    val busy: Boolean = false,
)

class ProfileViewModel(
    repository: RecipeRepository,
) : ViewModel() {

    private val extras = MutableStateFlow(ProfileUiState())

    val uiState: StateFlow<ProfileUiState> = combine(
        repository.observeFavorites(),
        repository.observeUserCreated(),
        extras,
    ) { favorites, mine, extra ->
        extra.copy(favorites = favorites, myRecipes = mine)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState(),
    )

    fun setBusy(busy: Boolean) = extras.update { it.copy(busy = busy) }

    fun showMessage(message: String) = extras.update { it.copy(message = message, busy = false) }

    fun clearMessage() = extras.update { it.copy(message = null) }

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
