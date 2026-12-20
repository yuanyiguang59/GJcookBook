package com.example.gjcookbook.ui.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gjcookbook.data.model.CookTimePresets
import com.example.gjcookbook.data.model.Recipe
import com.example.gjcookbook.data.model.TagCatalog
import com.example.gjcookbook.data.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class RecipeEditUiState(
    val id: String? = null,
    val title: String = "",
    val cookTimeMinutes: Int = CookTimePresets.ALL.first(),
    val selectedTags: Set<String> = emptySet(),
    val availableTags: List<String> = emptyList(),
    val customTags: List<String> = emptyList(),
    val imageRefs: List<String> = emptyList(),
    val ingredients: List<String> = listOf(""),
    val steps: List<String> = listOf(""),
    val ingredientFocusIndex: Int? = null,
    val stepFocusIndex: Int? = null,
    val isFavorite: Boolean = false,
    val isUserCreated: Boolean = true,
    val coverColor: Long = 0xFFD7CCC8,
    val createdAt: Long = 0L,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
) {
    val isEdit: Boolean get() = id != null
}

class RecipeEditViewModel(
    private val recipeId: String?,
    private val repository: RecipeRepository,
    private val currentUser: String,
) : ViewModel() {

    private val form = MutableStateFlow(RecipeEditUiState(isLoading = recipeId != null))

    val uiState: StateFlow<RecipeEditUiState> = combine(
        form,
        repository.observeCustomTags(),
    ) { state, customs ->
        state.copy(
            customTags = customs,
            availableTags = TagCatalog.allAvailable(customs),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = RecipeEditUiState(isLoading = recipeId != null),
    )

    init {
        if (recipeId != null) {
            viewModelScope.launch {
                val recipe = repository.getRecipe(recipeId)
                if (recipe != null && !recipe.canModify(currentUser)) {
                    form.update { it.copy(isLoading = false, errorMessage = "只能修改自己的菜") }
                } else if (recipe != null) {
                    form.value = RecipeEditUiState(
                        id = recipe.id,
                        title = recipe.title,
                        cookTimeMinutes = recipe.cookTimeMinutes,
                        selectedTags = recipe.tags.toSet(),
                        imageRefs = recipe.imageRefs,
                        ingredients = recipe.ingredients.ifEmpty { listOf("") },
                        steps = recipe.steps.ifEmpty { listOf("") },
                        isFavorite = recipe.isFavorite,
                        isUserCreated = recipe.isUserCreated,
                        coverColor = recipe.coverColor,
                        createdAt = recipe.createdAt,
                        isLoading = false,
                    )
                } else {
                    form.update { it.copy(isLoading = false, errorMessage = "菜谱不存在") }
                }
            }
        }
    }

    fun updateTitle(value: String) = form.update { it.copy(title = value, errorMessage = null) }

    fun updateCookTime(minutes: Int) = form.update { it.copy(cookTimeMinutes = minutes) }

    fun toggleTag(tag: String) = form.update { state ->
        val next = state.selectedTags.toMutableSet()
        if (!next.add(tag)) next.remove(tag)
        state.copy(selectedTags = next)
    }

    fun addImageRefs(refs: List<String>) = form.update {
        it.copy(imageRefs = it.imageRefs + refs)
    }

    fun removeImageAt(index: Int) = form.update { state ->
        state.copy(imageRefs = state.imageRefs.filterIndexed { i, _ -> i != index })
    }

    fun updateIngredients(lines: List<String>) = form.update {
        it.copy(ingredients = lines, errorMessage = null)
    }

    fun updateSteps(lines: List<String>) = form.update {
        it.copy(steps = lines, errorMessage = null)
    }

    fun requestIngredientFocus(index: Int) = form.update { it.copy(ingredientFocusIndex = index) }

    fun consumeIngredientFocus() = form.update { it.copy(ingredientFocusIndex = null) }

    fun requestStepFocus(index: Int) = form.update { it.copy(stepFocusIndex = index) }

    fun consumeStepFocus() = form.update { it.copy(stepFocusIndex = null) }

    fun createCustomTag(name: String) {
        viewModelScope.launch {
            val result = repository.addCustomTag(name)
            result.onSuccess {
                form.update {
                    it.copy(
                        selectedTags = it.selectedTags + name.trim(),
                        errorMessage = null,
                        infoMessage = null,
                    )
                }
            }.onFailure { e ->
                form.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun deleteCustomTag(name: String) {
        viewModelScope.launch {
            val result = repository.deleteCustomTag(name)
            result.onSuccess {
                form.update {
                    it.copy(
                        selectedTags = it.selectedTags - name,
                        infoMessage = null,
                        errorMessage = null,
                    )
                }
            }.onFailure { e ->
                form.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun clearMessage() = form.update { it.copy(errorMessage = null, infoMessage = null) }

    fun validate(): String? {
        val state = form.value
        if (state.title.isBlank()) return "请填写菜名"
        if (state.selectedTags.isEmpty()) return "请至少选择一个标签"
        if (state.ingredients.map { it.trim() }.none { it.isNotEmpty() }) return "请填写原料"
        if (state.steps.map { it.trim() }.none { it.isNotEmpty() }) return "请填写步骤"
        return null
    }

    fun save(onSaved: (String) -> Unit) {
        val error = validate()
        if (error != null) {
            form.update { it.copy(errorMessage = error) }
            return
        }
        val state = form.value
        viewModelScope.launch {
            form.update { it.copy(isSaving = true, errorMessage = null) }
            val now = System.currentTimeMillis()
            val id = state.id ?: UUID.randomUUID().toString()
            val recipe = Recipe(
                id = id,
                title = state.title.trim(),
                cookTimeMinutes = state.cookTimeMinutes,
                tags = TagCatalog.orderSelected(state.selectedTags, state.customTags),
                imageRefs = state.imageRefs,
                ingredients = state.ingredients.map { it.trim() }.filter { it.isNotEmpty() },
                steps = state.steps.map { it.trim() }.filter { it.isNotEmpty() },
                isFavorite = state.isFavorite,
                isUserCreated = state.id?.let { state.isUserCreated } ?: true,
                coverColor = state.coverColor,
                createdAt = state.createdAt.takeIf { it > 0 } ?: now,
                updatedAt = now,
                ownerId = if (state.id == null || state.isUserCreated) currentUser else "",
            )
            try {
                repository.upsert(recipe)
            } catch (e: Exception) {
                form.update { it.copy(isSaving = false, errorMessage = e.message ?: "保存失败") }
                return@launch
            }
            form.update { it.copy(isSaving = false) }
            onSaved(id)
        }
    }

    class Factory(
        private val recipeId: String?,
        private val repository: RecipeRepository,
        private val currentUser: String,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(RecipeEditViewModel::class.java))
            return RecipeEditViewModel(recipeId, repository, currentUser) as T
        }
    }
}
