package com.example.gjcookbook.di

import android.content.Context
import com.example.gjcookbook.data.auth.AuthRepository
import com.example.gjcookbook.data.image.RecipeImageStore
import com.example.gjcookbook.data.local.AppDatabase
import com.example.gjcookbook.data.pack.RecipePackService
import com.example.gjcookbook.data.repository.RecipeRepository
import com.example.gjcookbook.data.repository.RoomRecipeRepository
import com.example.gjcookbook.data.repository.RoomShoppingRepository
import com.example.gjcookbook.data.repository.ShoppingRepository
import com.example.gjcookbook.timer.CookTimerController

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = AppDatabase.getInstance(appContext)
    val imageStore = RecipeImageStore(appContext)

    lateinit var recipeRepository: RecipeRepository
        private set

    val authRepository: AuthRepository = AuthRepository(
        context = appContext,
        userDao = database.userDao(),
        recipes = { recipeRepository },
    )

    val shoppingRepository: ShoppingRepository = RoomShoppingRepository(
        dao = database.shoppingDao(),
    )
    val timerController: CookTimerController = CookTimerController.get(appContext)
    val packService: RecipePackService

    init {
        recipeRepository = RoomRecipeRepository(
            dao = database.recipeDao(),
            tagDao = database.tagDao(),
            imageStore = imageStore,
            currentUser = { authRepository.currentUser() },
            sessionUser = authRepository.session,
        )
        packService = RecipePackService(
            context = appContext,
            repository = recipeRepository,
            imageStore = imageStore,
            currentUser = { authRepository.currentUser() },
        )
    }
}
