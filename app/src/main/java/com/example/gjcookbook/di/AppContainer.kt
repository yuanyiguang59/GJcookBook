package com.example.gjcookbook.di

import android.content.Context
import com.example.gjcookbook.data.image.RecipeImageStore
import com.example.gjcookbook.data.local.AppDatabase
import com.example.gjcookbook.data.repository.RecipeRepository
import com.example.gjcookbook.data.repository.RoomRecipeRepository
import com.example.gjcookbook.data.repository.RoomShoppingRepository
import com.example.gjcookbook.data.repository.ShoppingRepository
import com.example.gjcookbook.timer.CookTimerController

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = AppDatabase.getInstance(appContext)
    val imageStore = RecipeImageStore(appContext)
    val recipeRepository: RecipeRepository = RoomRecipeRepository(
        dao = database.recipeDao(),
        tagDao = database.tagDao(),
        imageStore = imageStore,
    )
    val shoppingRepository: ShoppingRepository = RoomShoppingRepository(
        dao = database.shoppingDao(),
    )
    val timerController: CookTimerController = CookTimerController.get(appContext)
}
