package com.example.gjcookbook.data.pack

import com.example.gjcookbook.data.model.Recipe

object RecipePackSelector {
    fun ownExportable(recipes: List<Recipe>, ownerId: String): List<Recipe> =
        recipes.filter { recipe ->
            recipe.isUserCreated && recipe.ownerId == ownerId
        }
}
