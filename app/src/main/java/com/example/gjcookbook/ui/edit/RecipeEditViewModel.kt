package com.example.gjcookbook.ui.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gjcookbook.data.model.CookTimePresets
import com.example.gjcookbook.data.model.Recipe
import com.example.gjcookbook.data.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class RecipeEditUiState(
    val id: String? = null,
    val title: String = "",
    val cookTimeMinutes: Int = CookTimePresets.ALL.first(),
    val selectedTags: Set<String> = emptySet(),
    val imageRefs: List<String> = emptyList(),
    val ingredientsText: String = "",
    val stepsText: String = "",
    val isFavorite: Boolean = false,
    val isUserCreated: Boolean = true,
    val coverColor: Long = 0xFFD7CCC8,
    val createdAt: Long = 0L,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
) {
    val isEdit: Boolean get() = id != null
}

class RecipeEditViewModel(
    private val recipeId: String?,
    private val repository: RecipeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipeEditUiState(isLoading = recipeId != null))
    val uiState: StateFlow<RecipeEditUiState> = _uiState.asStateFlow()

    init {
        if (recipeId != null) {
            viewModelScope.launch {
                val recipe = repository.getRecipe(recipeId)
                if (recipe != null) {
                    _uiState.value = RecipeEditUiState(
                        id = recipe.id,
                        title = recipe.title,
                        cookTimeMinutes = recipe.cookTimeMinutes,
                        selectedTags = recipe.tags.toSet(),
                        imageRefs = recipe.imageRefs,
                        ingredientsText = recipe.ingredients.joinToString("\n"),
                        stepsText = recipe.steps.joinToString("\n"),
                        isFavorite = recipe.isFavorite,
                        isUserCreated = recipe.isUserCreated,
                        coverColor = recipe.coverColor,
                        createdAt = recipe.createdAt,
                        isLoading = false,
                    )
                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "菜谱不存在") }
                }
            }
        }
    }

    fun updateTitle(value: String) = _uiState.update { it.copy(title = value, errorMessage = null) }

    fun updateCookTime(minutes: Int) = _uiState.update { it.copy(cookTimeMinutes = minutes) }

    fun toggleTag(tag: String) = _uiState.update { state ->
        val next = state.selectedTags.toMutableSet()
        if (!next.add(tag)) next.remove(tag)
        state.copy(selectedTags = next)
    }

    fun setImageRefs(refs: List<String>) = _uiState.update { it.copy(imageRefs = refs) }

    fun addImageRefs(refs: List<String>) = _uiState.update {
        it.copy(imageRefs = it.imageRefs + refs)
    }

    fun removeImageAt(index: Int) = _uiState.update { state ->
        state.copy(imageRefs = state.imageRefs.filterIndexed { i, _ -> i != index })
    }

    fun updateIngredients(value: String) = _uiState.update { it.copy(ingredientsText = value) }

    fun updateSteps(value: String) = _uiState.update { it.copy(stepsText = value) }

    fun validate(): String? {
        val state = _uiState.value
        if (state.title.isBlank()) return "请填写菜名"
        if (state.selectedTags.isEmpty()) return "请至少选择一个标签"
        if (state.ingredientsText.lines().map { it.trim() }.none { it.isNotEmpty() }) {
            return "请填写原料"
        }
        if (state.stepsText.lines().map { it.trim() }.none { it.isNotEmpty() }) {
            return "请填写步骤"
        }
        return null
    }

    fun save(onSaved: (String) -> Unit) {
        val error = validate()
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return
        }
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val now = System.currentTimeMillis()
            val id = state.id ?: UUID.randomUUID().toString()
            val recipe = Recipe(
                id = id,
                title = state.title.trim(),
                cookTimeMinutes = state.cookTimeMinutes,
                tags = PresetTagsOrder(state.selectedTags),
                imageRefs = state.imageRefs,
                ingredients = state.ingredientsText.lines().map { it.trim() }.filter { it.isNotEmpty() },
                steps = state.stepsText.lines().map { it.trim() }.filter { it.isNotEmpty() },
                isFavorite = state.isFavorite,
                isUserCreated = state.id?.let { state.isUserCreated } ?: true,
                coverColor = state.coverColor,
                createdAt = state.createdAt.takeIf { it > 0 } ?: now,
                updatedAt = now,
            )
            repository.upsert(recipe)
            _uiState.update { it.copy(isSaving = false) }
            onSaved(id)
        }
    }

    private fun PresetTagsOrder(selected: Set<String>): List<String> {
        return com.example.gjcookbook.data.model.PresetTags.ALL.filter { it in selected }
    }

    class Factory(
        private val recipeId: String?,
        private val repository: RecipeRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(RecipeEditViewModel::class.java))
            return RecipeEditViewModel(recipeId, repository) as T
        }
    }
}
