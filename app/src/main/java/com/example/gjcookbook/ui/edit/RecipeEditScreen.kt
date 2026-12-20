package com.example.gjcookbook.ui.edit

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gjcookbook.R
import com.example.gjcookbook.data.image.RecipeImageStore
import com.example.gjcookbook.data.model.CookTimePresets
import com.example.gjcookbook.data.model.TagCatalog
import com.example.gjcookbook.data.repository.RecipeRepository
import com.example.gjcookbook.ui.components.EditableLineList
import com.example.gjcookbook.ui.components.RecipeImage
import com.example.gjcookbook.ui.components.SectionHeader
import com.example.gjcookbook.ui.components.SoftTagChip
import kotlinx.coroutines.launch

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalLayoutApi::class,
)
@Composable
fun RecipeEditScreen(
    recipeId: String?,
    repository: RecipeRepository,
    imageStore: RecipeImageStore,
    currentUser: String,
    onBack: () -> Unit,
    onSaved: (String) -> Unit,
    onRequestSaveConfirm: ((title: String, onConfirm: () -> Unit) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val viewModel: RecipeEditViewModel = viewModel(
        factory = RecipeEditViewModel.Factory(recipeId, repository, currentUser),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showCreateTag by remember { mutableStateOf(false) }
    var newTagName by remember { mutableStateOf("") }
    var pendingDeleteTag by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(9),
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                imageStore.copyFromUris(uris, context.contentResolver)
            }.onSuccess { paths ->
                viewModel.addImageRefs(paths)
            }.onFailure {
                snackbarHostState.showSnackbar(it.message ?: "图片导入失败")
            }
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        val msg = uiState.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearMessage()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            if (uiState.isEdit) R.string.edit_title_edit else R.string.edit_title_new,
                        ),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.recipe_detail_back),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            OutlinedTextField(
                value = uiState.title,
                onValueChange = viewModel::updateTitle,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(stringResource(R.string.edit_field_name)) },
                shape = RoundedCornerShape(12.dp),
            )
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(
                text = stringResource(R.string.edit_add_photos),
                icon = Icons.Filled.AddPhotoAlternate,
            )
            Text(
                text = stringResource(R.string.edit_photos_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                                picker.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly,
                                    ),
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddPhotoAlternate,
                            contentDescription = stringResource(R.string.edit_add_photos),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                itemsIndexed(uiState.imageRefs) { index, ref ->
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    ) {
                        RecipeImage(
                            imageRef = ref,
                            contentDescription = null,
                            coverColor = uiState.coverColor,
                            modifier = Modifier
                                .fillMaxSize()
                                .aspectRatio(1f),
                        )
                        IconButton(
                            onClick = { viewModel.removeImageAt(index) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.action_cancel),
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(
                text = stringResource(R.string.edit_field_time),
                icon = Icons.Filled.Schedule,
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CookTimePresets.ALL.forEach { minutes ->
                    FilterChip(
                        selected = uiState.cookTimeMinutes == minutes,
                        onClick = { viewModel.updateCookTime(minutes) },
                        label = { Text(CookTimePresets.label(minutes)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                        ),
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(
                text = stringResource(R.string.edit_field_tags),
                icon = Icons.AutoMirrored.Filled.Label,
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                uiState.availableTags.forEach { tag ->
                    SoftTagChip(
                        text = tag,
                        selected = tag in uiState.selectedTags,
                        onClick = { viewModel.toggleTag(tag) },
                        onLongClick = if (!TagCatalog.isPreset(tag)) {
                            { pendingDeleteTag = tag }
                        } else {
                            null
                        },
                    )
                }
                SoftTagChip(
                    text = stringResource(R.string.edit_create_tag),
                    selected = false,
                    onClick = { showCreateTag = true },
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(
                text = stringResource(R.string.edit_field_ingredients),
                icon = Icons.Filled.RestaurantMenu,
            )
            Spacer(modifier = Modifier.height(8.dp))
            EditableLineList(
                lines = uiState.ingredients,
                onLinesChange = viewModel::updateIngredients,
                singleLine = true,
                focusIndex = uiState.ingredientFocusIndex,
                onFocusConsumed = viewModel::consumeIngredientFocus,
                onLineInserted = viewModel::requestIngredientFocus,
            )
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(
                text = stringResource(R.string.edit_field_steps),
                icon = Icons.Filled.SoupKitchen,
            )
            Spacer(modifier = Modifier.height(8.dp))
            EditableLineList(
                lines = uiState.steps,
                onLinesChange = viewModel::updateSteps,
                singleLine = false,
                focusIndex = uiState.stepFocusIndex,
                onFocusConsumed = viewModel::consumeStepFocus,
                onLineInserted = viewModel::requestStepFocus,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    if (viewModel.validate() != null) {
                        viewModel.save(onSaved = onSaved)
                        return@Button
                    }
                    val doSave = { viewModel.save(onSaved = onSaved) }
                    if (uiState.isEdit && onRequestSaveConfirm != null) {
                        onRequestSaveConfirm(uiState.title.trim().ifBlank { "菜谱" }, doSave)
                    } else {
                        doSave()
                    }
                },
                enabled = !uiState.isSaving && !uiState.isLoading,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(
                    text = stringResource(
                        if (uiState.isEdit) R.string.action_save else R.string.action_publish,
                    ),
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showCreateTag) {
        AlertDialog(
            onDismissRequest = { showCreateTag = false },
            title = { Text(stringResource(R.string.edit_create_tag_title)) },
            text = {
                OutlinedTextField(
                    value = newTagName,
                    onValueChange = { newTagName = it.replace("\n", "") },
                    singleLine = true,
                    label = { Text(stringResource(R.string.edit_create_tag_hint)) },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.createCustomTag(newTagName)
                        newTagName = ""
                        showCreateTag = false
                    },
                ) { Text(stringResource(R.string.action_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateTag = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    pendingDeleteTag?.let { tag ->
        AlertDialog(
            onDismissRequest = { pendingDeleteTag = null },
            title = { Text(stringResource(R.string.edit_delete_tag_title)) },
            text = { Text(stringResource(R.string.edit_delete_tag_message, tag)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteCustomTag(tag)
                        pendingDeleteTag = null
                    },
                ) { Text(stringResource(R.string.action_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteTag = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}
