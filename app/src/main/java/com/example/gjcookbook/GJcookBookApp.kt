package com.example.gjcookbook

import android.app.Application
import com.example.gjcookbook.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GJcookBookApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.recipeRepository.ensureSeeded()
            container.authRepository.currentUser()?.let { user ->
                container.recipeRepository.claimUnownedRecipes(user)
            }
        }
    }
}
