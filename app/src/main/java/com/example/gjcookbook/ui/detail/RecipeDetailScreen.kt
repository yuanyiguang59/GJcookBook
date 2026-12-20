package com.example.gjcookbook.ui.detail

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gjcookbook.R
import com.example.gjcookbook.data.model.CookTimePresets
import com.example.gjcookbook.data.model.Recipe
import com.example.gjcookbook.data.model.StepTimeParser
import com.example.gjcookbook.data.repository.RecipeRepository
import com.example.gjcookbook.ui.components.RecipeImage
import com.example.gjcookbook.ui.components.SectionHeader
import com.example.gjcookbook.ui.components.SoftTagChip
import com.example.gjcookbook.ui.timer.ActiveTimersPanel
import com.example.gjcookbook.ui.timer.StartTimerDialog

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun RecipeDetailScreen(
    recipeId: String,
    repository: RecipeRepository,
    currentUser: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onRequestDelete: (Recipe) -> Unit,
    onAddIngredientsToShopping: ((List<String>, String, String) -> Unit)? = null,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier = Modifier,
) {
    val viewModel: RecipeDetailViewModel = viewModel(
        factory = RecipeDetailViewModel.Factory(recipeId, repository),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val recipe = uiState.recipe
    var menuExpanded by remember { mutableStateOf(false) }
    var cookMode by rememberSaveable { mutableStateOf(false) }
    var checkedSteps by rememberSaveable { mutableStateOf(setOf<Int>()) }
    var showShoppingDialog by remember { mutableStateOf(false) }
    var pendingShoppingToast by remember { mutableStateOf(false) }
    var generalTimerVisible by remember { mutableStateOf(false) }
    var stepTimerRequest by remember { mutableStateOf<Pair<String, Int>?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(pendingShoppingToast) {
        if (pendingShoppingToast) {
            snackbarHostState.showSnackbar(
                message = "已加入购物清单",
            )
            pendingShoppingToast = false
        }
    }

    KeepScreenOn(enabled = cookMode)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (cookMode) {
                            stringResource(R.string.recipe_detail_cook_mode)
                        } else {
                            recipe?.title
                                ?: stringResource(R.string.recipe_detail_not_found_title)
                        },
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (cookMode) cookMode = false else onBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.recipe_detail_back),
                        )
                    }
                },
                actions = {
                    if (recipe != null) {
                        IconButton(onClick = viewModel::toggleFavorite) {
                            Icon(
                                imageVector = if (recipe.isFavorite) {
                                    Icons.Filled.Favorite
                                } else {
                                    Icons.Filled.FavoriteBorder
                                },
                                contentDescription = stringResource(
                                    if (recipe.isFavorite) {
                                        R.string.recipe_detail_unfavorite
                                    } else {
                                        R.string.recipe_detail_favorite
                                    },
                                ),
                                tint = if (recipe.isFavorite) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                        IconButton(onClick = { cookMode = !cookMode }) {
                            Icon(
                                imageVector = Icons.Filled.Restaurant,
                                contentDescription = stringResource(
                                    if (cookMode) {
                                        R.string.recipe_detail_exit_cook_mode
                                    } else {
                                        R.string.recipe_detail_cook_mode
                                    },
                                ),
                            )
                        }
                        if (cookMode) {
                            IconButton(onClick = { generalTimerVisible = true }) {
                                Icon(
                                    imageVector = Icons.Filled.Timer,
                                    contentDescription = stringResource(R.string.timer_title),
                                )
                            }
                        }
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = stringResource(R.string.recipe_detail_menu),
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.shopping_add_from_recipe)) },
                                onClick = {
                                    menuExpanded = false
                                    showShoppingDialog = true
                                },
                            )
                            if (recipe.canModify(currentUser)) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.recipe_detail_edit)) },
                                    onClick = {
                                        menuExpanded = false
                                        onEdit(recipe.id)
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.recipe_detail_delete)) },
                                    onClick = {
                                        menuExpanded = false
                                        onRequestDelete(recipe)
                                    },
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        when {
            recipe == null && !uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.recipe_detail_not_found),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            recipe != null && cookMode -> {
                CookModeContent(
                    recipe = recipe,
                    checkedSteps = checkedSteps,
                    onToggleStep = { index ->
                        checkedSteps = if (index in checkedSteps) {
                            checkedSteps - index
                        } else {
                            checkedSteps + index
                        }
                    },
                    onStartStepTimer = { stepIndex, stepText ->
                        val minutes = StepTimeParser.defaultMinutes(stepText) ?: 5
                        stepTimerRequest = "步骤 ${stepIndex + 1}" to minutes
                    },
                    contentPadding = innerPadding,
                )
            }
            recipe != null -> {
                RecipeDetailContent(
                    recipe = recipe,
                    contentPadding = innerPadding,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                )
            }
        }
    }

    if (showShoppingDialog && recipe != null) {
        AddToShoppingDialog(
            ingredients = recipe.ingredients,
            onConfirm = { selected ->
                onAddIngredientsToShopping?.invoke(selected, recipe.id, recipe.title)
                showShoppingDialog = false
                pendingShoppingToast = true
            },
            onDismiss = { showShoppingDialog = false },
        )
    }
    if (generalTimerVisible) {
        StartTimerDialog(
            title = stringResource(R.string.timer_title),
            defaultMinutes = 5,
            onDismiss = { generalTimerVisible = false },
        )
    }
    stepTimerRequest?.let { (label, minutes) ->
        StartTimerDialog(
            title = label,
            defaultMinutes = minutes,
            onDismiss = { stepTimerRequest = null },
        )
    }
}

@Composable
private fun KeepScreenOn(enabled: Boolean) {
    val view = LocalView.current
    DisposableEffect(enabled) {
        val window = (view.context as? Activity)?.window
        if (enabled && window != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalSharedTransitionApi::class)
@Composable
private fun RecipeDetailContent(
    recipe: Recipe,
    contentPadding: PaddingValues,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
) {
    val imageRefs = recipe.imageRefs.ifEmpty { listOf("") }
    val pagerState = rememberPagerState(pageCount = { imageRefs.size })

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
    ) {
        item {
            Text(
                text = recipe.title,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = contentPadding.calculateTopPadding() + 8.dp, bottom = 12.dp),
            )
        }
        item {
            with(sharedTransitionScope) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .sharedElement(
                            state = rememberSharedContentState(
                                key = "recipe-image-${recipe.id}",
                            ),
                            animatedVisibilityScope = animatedVisibilityScope,
                        ),
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                    ) { page ->
                        val ref = imageRefs[page]
                        if (ref.isBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(recipe.coverColor)),
                            )
                        } else {
                            RecipeImage(
                                imageRef = ref,
                                contentDescription = recipe.title,
                                coverColor = recipe.coverColor,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                    if (imageRefs.size > 1) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            repeat(imageRefs.size) { index ->
                                Box(
                                    modifier = Modifier
                                        .size(if (pagerState.currentPage == index) 8.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (pagerState.currentPage == index) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                Color.White.copy(alpha = 0.7f)
                                            },
                                        ),
                                )
                            }
                        }
                    }
                }
            }
        }
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                SectionHeader(
                    text = CookTimePresets.label(recipe.cookTimeMinutes),
                    icon = Icons.Filled.Schedule,
                )
                Spacer(modifier = Modifier.height(12.dp))
                SectionHeader(
                    text = stringResource(R.string.edit_field_tags),
                    icon = Icons.AutoMirrored.Filled.Label,
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    recipe.tags.forEach { tag ->
                        SoftTagChip(text = tag)
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                SectionHeader(
                    text = stringResource(R.string.recipe_detail_ingredients),
                    icon = Icons.Filled.RestaurantMenu,
                )
                Spacer(modifier = Modifier.height(6.dp))
                recipe.ingredients.forEach { ingredient ->
                    Text(
                        text = stringResource(R.string.recipe_detail_bullet_item, ingredient),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(vertical = 3.dp),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                SectionHeader(
                    text = stringResource(R.string.recipe_detail_steps),
                    icon = Icons.Filled.SoupKitchen,
                )
                Spacer(modifier = Modifier.height(6.dp))
                recipe.steps.forEachIndexed { index, step ->
                    Text(
                        text = stringResource(R.string.recipe_detail_step_item, index + 1, step),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CookModeContent(
    recipe: Recipe,
    checkedSteps: Set<Int>,
    onToggleStep: (Int) -> Unit,
    onStartStepTimer: (Int, String) -> Unit,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                text = recipe.title,
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = CookTimePresets.label(recipe.cookTimeMinutes),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ActiveTimersPanel()
            Spacer(modifier = Modifier.height(8.dp))
            SectionHeader(
                text = stringResource(R.string.recipe_detail_steps),
                icon = Icons.Filled.SoupKitchen,
            )
        }
        itemsIndexed(recipe.steps) { index, step ->
            val checked = index in checkedSteps
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { onToggleStep(index) },
                )
                Text(
                    text = "${index + 1}. $step",
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (checked) TextDecoration.LineThrough else null,
                    color = if (checked) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )
                FilledTonalIconButton(
                    onClick = { onStartStepTimer(index, step) },
                ) {
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = stringResource(R.string.timer_start),
                    )
                }
            }
        }
    }
}
