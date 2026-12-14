package com.example.gjcookbook.data.repository

import com.example.gjcookbook.data.model.Recipe

interface RecipeRepository {
    fun getRecipes(): List<Recipe>

    fun getRecipeById(id: String): Recipe?
}
