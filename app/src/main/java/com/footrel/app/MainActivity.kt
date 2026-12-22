package com.footrel.app

import android.content.pm.ApplicationInfo
import com.footrel.app.data.TestAuthRepository
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.footrel.app.data.AuthRepository
import com.footrel.app.data.MatchRepository
import com.footrel.app.data.SampleChatRepository
import com.footrel.app.data.SampleMatchRepository
import com.footrel.app.data.SampleNewsRepository
import com.footrel.app.data.SamplePredictionRepository
import com.footrel.app.data.UnavailableAuthRepository
import com.footrel.app.navigation.AppNavHost
import com.footrel.app.ui.theme.FootrelTheme

class MainActivity : ComponentActivity() {
    private val authRepository: AuthRepository by lazy {
        val debuggable = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        if (debuggable) TestAuthRepository() else UnavailableAuthRepository()
    }
    private val matchRepository: MatchRepository = SampleMatchRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The app is always dark, so system bar icons must stay light.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            FootrelTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavHost(
                        authRepository = authRepository,
                        matchRepository = matchRepository,
                        chatRepository = chatRepository,
                        predictionRepository = predictionRepository,
                        newsRepository = newsRepository,
                    )
                }
            }
        }
    }

    // Kept for the whole process: these samples hold messages and votes that must survive rotation.
    private companion object {
        val chatRepository = SampleChatRepository()
        val predictionRepository = SamplePredictionRepository()
        val newsRepository = SampleNewsRepository()
    }
}
