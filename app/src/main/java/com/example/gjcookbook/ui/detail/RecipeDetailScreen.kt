package com.example.gjcookbook.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.gjcookbook.R
import com.example.gjcookbook.data.model.Difficulty
import com.example.gjcookbook.data.model.Recipe
import com.example.gjcookbook.data.repository.FakeRecipeRepository
import com.example.gjcookbook.data.repository.RecipeRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipeId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    repository: RecipeRepository? = null,
) {
    val fallbackRepository = remember { FakeRecipeRepository() }
    val recipeRepository = repository ?: fallbackRepository
    val recipe = remember(recipeId, recipeRepository) {
        recipeRepository.getRecipeById(recipeId)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = recipe?.title
                            ?: stringResource(R.string.recipe_detail_not_found_title),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.recipe_detail_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (recipe == null) {
            RecipeNotFoundContent(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )
        } else {
            RecipeDetailContent(
                recipe = recipe,
                contentPadding = innerPadding,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun RecipeNotFoundContent(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.recipe_detail_not_found),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun RecipeDetailContent(
    recipe: Recipe,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(Color(recipe.coverColor)),
            )
        }
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = recipe.title,
                style = MaterialTheme.typography.headlineSmall,
            )
        }
        item {
            Text(
                text = stringResource(
                    R.string.recipe_meta,
                    recipe.cookTimeMinutes,
                    difficultyLabel(recipe.difficulty),
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            Text(
                text = recipe.summary,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        item {
            SectionHeader(text = stringResource(R.string.recipe_detail_ingredients))
        }
        items(recipe.ingredients) { ingredient ->
            Text(
                text = stringResource(R.string.recipe_detail_bullet_item, ingredient),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
            SectionHeader(text = stringResource(R.string.recipe_detail_steps))
        }
        itemsIndexed(recipe.steps) { index, step ->
            Text(
                text = stringResource(R.string.recipe_detail_step_item, index + 1, step),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = modifier.padding(top = 8.dp, bottom = 4.dp),
    )
}

@Composable
private fun difficultyLabel(difficulty: Difficulty): String {
    val resId = when (difficulty) {
        Difficulty.EASY -> R.string.difficulty_easy
        Difficulty.MEDIUM -> R.string.difficulty_medium
        Difficulty.HARD -> R.string.difficulty_hard
    }
    return stringResource(resId)
}
