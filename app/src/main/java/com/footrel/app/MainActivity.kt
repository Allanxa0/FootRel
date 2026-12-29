package com.footrel.app

import android.content.Context
import android.content.pm.ApplicationInfo
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.data.AppLanguage
import com.footrel.app.data.AppTheme
import com.footrel.app.data.LocalSettingsRepository
import com.footrel.app.data.SampleFriendRepository
import com.footrel.app.data.LocalUserRepository
import com.footrel.app.data.SampleMvpRepository
import com.footrel.app.data.SettingsRepository
import com.footrel.app.ui.components.withLanguage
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

    // The language this activity was created with; a different choice recreates it.
    private var language = AppLanguage.System

    override fun attachBaseContext(newBase: Context) {
        language = settingsRepository(newBase).settings.value.language
        super.attachBaseContext(newBase.withLanguage(language))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The app is always dark, so system bar icons must stay light.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        val settingsRepository = settingsRepository(this)
        val userRepository = userRepository(this)
        val predictionRepository = SamplePredictionRepository(userRepository)
        val mvpRepository = SampleMvpRepository(matchRepository, userRepository)
        setContent {
            val settings by settingsRepository.settings.collectAsStateWithLifecycle()
            LaunchedEffect(settings.language) {
                if (settings.language != language) recreate()
            }
            FootrelTheme(
                pureBlack = settings.theme == AppTheme.Black,
                reduceMotion = settings.reduceMotion,
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavHost(
                        authRepository = authRepository,
                        userRepository = userRepository,
                        matchRepository = matchRepository,
                        chatRepository = chatRepository,
                        predictionRepository = predictionRepository,
                        mvpRepository = mvpRepository,
                        newsRepository = newsRepository,
                        friendRepository = friendRepository,
                        scoreRepository = userRepository,
                        settingsRepository = settingsRepository,
                    )
                }
            }
        }
    }

    // Kept for the whole process: these samples hold state that must survive activity recreation.
    private companion object {
        val matchRepository: MatchRepository = SampleMatchRepository()
        val chatRepository = SampleChatRepository()
        val newsRepository = SampleNewsRepository()
        val friendRepository = SampleFriendRepository()

        private var settings: SettingsRepository? = null

        private var users: LocalUserRepository? = null

        fun userRepository(context: Context): LocalUserRepository = users
            ?: LocalUserRepository(context.getSharedPreferences("account", Context.MODE_PRIVATE))
                .also { users = it }

        fun settingsRepository(context: Context): SettingsRepository = settings
            ?: LocalSettingsRepository(context.getSharedPreferences("settings", Context.MODE_PRIVATE))
                .also { settings = it }
    }
}
