package com.example.gjcookbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gjcookbook.ui.auth.LoginScreen
import com.example.gjcookbook.ui.navigation.AppNavHost
import com.example.gjcookbook.ui.theme.GJcookBookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as GJcookBookApp
        setContent {
            GJcookBookTheme(dynamicColor = false) {
                val session by app.container.authRepository.session.collectAsStateWithLifecycle()
                if (session.isNullOrBlank()) {
                    LoginScreen(
                        authRepository = app.container.authRepository,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    AppNavHost(
                        repository = app.container.recipeRepository,
                        shoppingRepository = app.container.shoppingRepository,
                        imageStore = app.container.imageStore,
                        authRepository = app.container.authRepository,
                        packService = app.container.packService,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}
