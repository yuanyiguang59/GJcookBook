package com.example.gjcookbook.ui.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gjcookbook.R
import com.example.gjcookbook.data.auth.AuthRepository
import com.example.gjcookbook.data.image.RecipeImageStore
import com.example.gjcookbook.data.model.Recipe
import com.example.gjcookbook.data.pack.RecipePackService
import com.example.gjcookbook.data.repository.RecipeRepository
import com.example.gjcookbook.data.repository.ShoppingRepository
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gjcookbook.ui.category.CategoryScreen
import com.example.gjcookbook.ui.category.TagRecipesScreen
import com.example.gjcookbook.ui.components.ConfirmDialog
import com.example.gjcookbook.ui.detail.RecipeDetailScreen
import com.example.gjcookbook.ui.edit.RecipeEditScreen
import com.example.gjcookbook.ui.home.HomeScreen
import com.example.gjcookbook.ui.navigation.TopLevelDestination.Category
import com.example.gjcookbook.ui.navigation.TopLevelDestination.Home
import com.example.gjcookbook.ui.navigation.TopLevelDestination.Profile
import com.example.gjcookbook.ui.profile.ProfileScreen
import com.example.gjcookbook.ui.shopping.ShoppingScreen
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import kotlinx.coroutines.launch

private const val RecipeDetailRoute = "recipe/{recipeId}"
private const val RecipeEditRoute = "recipe_edit?recipeId={recipeId}"
private const val RecipeCreateRoute = "recipe_create"
private const val TagRecipesRoute = "tag/{tag}"
private const val ShoppingRoute = "shopping"
private const val RecipeIdArg = "recipeId"
private const val TagArg = "tag"

private fun recipeDetailRoute(recipeId: String) = "recipe/$recipeId"
private fun recipeEditRoute(recipeId: String) = "recipe_edit?recipeId=$recipeId"
private fun tagRecipesRoute(tag: String): String {
    val encoded = URLEncoder.encode(tag, StandardCharsets.UTF_8.toString())
    return "tag/$encoded"
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppNavHost(
    repository: RecipeRepository,
    shoppingRepository: ShoppingRepository,
    imageStore: RecipeImageStore,
    authRepository: AuthRepository,
    packService: RecipePackService,
    modifier: Modifier = Modifier,
) {
    val currentUser by authRepository.session.collectAsStateWithLifecycle()
    val signedInUser = currentUser.orEmpty()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val showBottomBar = TopLevelDestination.entries.any { destination ->
        currentDestination?.hierarchy?.any { it.route == destination.route } == true
    }
    val showFab = currentRoute == Home.route
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    var pendingDelete by remember { mutableStateOf<Recipe?>(null) }
    var pendingSaveAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var pendingSaveTitle by remember { mutableStateOf("") }

    SharedTransitionLayout {
        Scaffold(
            modifier = modifier,
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        TopLevelDestination.entries.forEach { destination ->
                            val selected = currentDestination
                                ?.hierarchy
                                ?.any { it.route == destination.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(destination.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = destination.icon,
                                        contentDescription = stringResource(destination.labelRes),
                                    )
                                },
                                label = { Text(stringResource(destination.labelRes)) },
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (showFab) {
                    FloatingActionButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            navController.navigate(RecipeCreateRoute)
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.fab_add_recipe),
                        )
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                NavHost(
                    navController = navController,
                    startDestination = Home.route,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    composable(Home.route) {
                        HomeScreen(
                            repository = repository,
                            onRecipeClick = { recipeId ->
                                navController.navigate(recipeDetailRoute(recipeId))
                            },
                            sharedTransitionScope = this@SharedTransitionLayout,
                            animatedVisibilityScope = this,
                        )
                    }
                    composable(Category.route) {
                        CategoryScreen(
                            repository = repository,
                            onTagClick = { tag ->
                                navController.navigate(tagRecipesRoute(tag))
                            },
                        )
                    }
                    composable(
                        route = TagRecipesRoute,
                        arguments = listOf(
                            navArgument(TagArg) { type = NavType.StringType },
                        ),
                    ) { entry ->
                        val raw = entry.arguments?.getString(TagArg).orEmpty()
                        val tag = URLDecoder.decode(raw, StandardCharsets.UTF_8.toString())
                        TagRecipesScreen(
                            tag = tag,
                            repository = repository,
                            onBack = { navController.popBackStack() },
                            onRecipeClick = { recipeId ->
                                navController.navigate(recipeDetailRoute(recipeId))
                            },
                            sharedTransitionScope = this@SharedTransitionLayout,
                            animatedVisibilityScope = this,
                        )
                    }
                    composable(Profile.route) {
                        ProfileScreen(
                            repository = repository,
                            authRepository = authRepository,
                            packService = packService,
                            onRecipeClick = { recipeId ->
                                navController.navigate(recipeDetailRoute(recipeId))
                            },
                            onShoppingClick = { navController.navigate(ShoppingRoute) },
                        )
                    }
                    composable(ShoppingRoute) {
                        ShoppingScreen(
                            shoppingRepository = shoppingRepository,
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable(
                        route = RecipeDetailRoute,
                        arguments = listOf(
                            navArgument(RecipeIdArg) { type = NavType.StringType },
                        ),
                    ) { entry ->
                        val recipeId = entry.arguments?.getString(RecipeIdArg).orEmpty()
                        RecipeDetailScreen(
                            recipeId = recipeId,
                            repository = repository,
                            currentUser = signedInUser,
                            onBack = { navController.popBackStack() },
                            onEdit = { id -> navController.navigate(recipeEditRoute(id)) },
                            onRequestDelete = { recipe -> pendingDelete = recipe },
                            onAddIngredientsToShopping = { names, fromRecipeId, recipeName ->
                                scope.launch {
                                    shoppingRepository.addItems(
                                        names = names,
                                        recipeId = fromRecipeId,
                                        recipeName = recipeName,
                                    )
                                }
                            },
                            sharedTransitionScope = this@SharedTransitionLayout,
                            animatedVisibilityScope = this,
                        )
                    }
                    composable(RecipeCreateRoute) {
                        RecipeEditScreen(
                            recipeId = null,
                            repository = repository,
                            imageStore = imageStore,
                            currentUser = signedInUser,
                            onBack = { navController.popBackStack() },
                            onSaved = { id ->
                                navController.navigate(recipeDetailRoute(id)) {
                                    popUpTo(Home.route)
                                }
                            },
                        )
                    }
                    composable(
                        route = RecipeEditRoute,
                        arguments = listOf(
                            navArgument(RecipeIdArg) {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            },
                        ),
                    ) { entry ->
                        val recipeId = entry.arguments?.getString(RecipeIdArg)
                        RecipeEditScreen(
                            recipeId = recipeId,
                            repository = repository,
                            imageStore = imageStore,
                            currentUser = signedInUser,
                            onBack = { navController.popBackStack() },
                            onSaved = { id ->
                                navController.navigate(recipeDetailRoute(id)) {
                                    popUpTo(Home.route)
                                }
                            },
                            onRequestSaveConfirm = { title, confirm ->
                                pendingSaveTitle = title
                                pendingSaveAction = confirm
                            },
                        )
                    }
                }
            }
        }

        pendingDelete?.let { recipe ->
            ConfirmDialog(
                title = stringResource(R.string.recipe_delete_confirm_title),
                message = stringResource(R.string.recipe_delete_confirm_message, recipe.title),
                    onConfirm = {
                    val target = recipe
                    pendingDelete = null
                    scope.launch {
                        runCatching { repository.delete(target.id) }
                            .onSuccess { navController.popBackStack() }
                    }
                },
                onDismiss = { pendingDelete = null },
            )
        }

        pendingSaveAction?.let { action ->
            ConfirmDialog(
                title = stringResource(R.string.recipe_save_confirm_title),
                message = stringResource(
                    R.string.recipe_save_confirm_message,
                    pendingSaveTitle.ifBlank { "菜谱" },
                ),
                onConfirm = {
                    val run = action
                    pendingSaveAction = null
                    run()
                },
                onDismiss = { pendingSaveAction = null },
            )
        }
    }
}
