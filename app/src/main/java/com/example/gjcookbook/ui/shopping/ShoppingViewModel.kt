package com.example.gjcookbook.ui.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gjcookbook.data.model.ShoppingItem
import com.example.gjcookbook.data.repository.ShoppingRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShoppingUiState(
    val items: List<ShoppingItem> = emptyList(),
)

class ShoppingViewModel(
    private val repository: ShoppingRepository,
) : ViewModel() {

    val uiState: StateFlow<ShoppingUiState> = repository.observeItems()
        .map { ShoppingUiState(items = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ShoppingUiState(),
        )

    fun addItem(name: String) {
        viewModelScope.launch { repository.addItems(listOf(name)) }
    }

    fun toggleBought(item: ShoppingItem) {
        viewModelScope.launch { repository.setBought(item.id, !item.isBought) }
    }

    fun delete(id: String) {
        viewModelScope.launch { repository.delete(id) }
    }

    fun clearBought() {
        viewModelScope.launch { repository.clearBought() }
    }

    class Factory(
        private val repository: ShoppingRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ShoppingViewModel::class.java))
            return ShoppingViewModel(repository) as T
        }
    }
}
