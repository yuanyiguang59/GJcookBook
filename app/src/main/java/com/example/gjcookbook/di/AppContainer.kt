package com.example.gjcookbook.di

import android.content.Context
import com.example.gjcookbook.data.image.RecipeImageStore
import com.example.gjcookbook.data.local.AppDatabase
import com.example.gjcookbook.data.repository.RecipeRepository
import com.example.gjcookbook.data.repository.RoomRecipeRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = AppDatabase.getInstance(appContext)
    val imageStore = RecipeImageStore(appContext)
    val recipeRepository: RecipeRepository = RoomRecipeRepository(
        dao = database.recipeDao(),
        tagDao = database.tagDao(),
        imageStore = imageStore,
    )
}
