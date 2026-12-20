package com.footrel.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.footrel.app.data.AuthRepository
import com.footrel.app.data.UnavailableAuthRepository
import com.footrel.app.navigation.AppNavHost
import com.footrel.app.ui.theme.FootrelTheme

class MainActivity : ComponentActivity() {
    private val authRepository: AuthRepository = UnavailableAuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FootrelTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    // The authenticated destination is wired in the next stage.
                    AppNavHost(authRepository = authRepository, onAuthenticated = {})
                }
            }
        }
    }
}
