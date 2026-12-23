package com.footrel.app.data

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** A null [tag] follows the device language. */
enum class AppLanguage(val tag: String?) { System(null), Spanish("es"), English("en") }

/** Both are dark: the brand green backdrop, or plain black for OLED screens. */
enum class AppTheme { Green, Black }

enum class NotificationTopic { MatchStart, Goals, Results, News, Friends }

enum class PrivacyOption { PublicProfile, OnlineStatus, FriendRequests }

data class Settings(
    val language: AppLanguage = AppLanguage.System,
    val theme: AppTheme = AppTheme.Green,
    val reduceMotion: Boolean = false,
    val notifications: Boolean = true,
    val topics: Set<NotificationTopic> = NotificationTopic.entries.toSet(),
    val privacy: Set<PrivacyOption> = PrivacyOption.entries.toSet(),
)

/** Device preferences. Backend: notification and privacy choices also belong to the account. */
interface SettingsRepository {
    val settings: StateFlow<Settings>

    fun update(change: (Settings) -> Settings)
}

class LocalSettingsRepository(private val prefs: SharedPreferences) : SettingsRepository {
    private val _settings = MutableStateFlow(read())
    override val settings = _settings.asStateFlow()

    override fun update(change: (Settings) -> Settings) {
        val next = change(_settings.value)
        _settings.value = next
        // Disabled entries are stored, so options added later start enabled.
        prefs.edit()
            .putString(Language, next.language.name)
            .putString(Theme, next.theme.name)
            .putBoolean(ReduceMotion, next.reduceMotion)
            .putBoolean(Notifications, next.notifications)
            .putStringSet(TopicsOff, (NotificationTopic.entries - next.topics).map { it.name }.toSet())
            .putStringSet(PrivacyOff, (PrivacyOption.entries - next.privacy).map { it.name }.toSet())
            .apply()
    }

    private fun read(): Settings {
        val topicsOff = prefs.getStringSet(TopicsOff, null).orEmpty()
        val privacyOff = prefs.getStringSet(PrivacyOff, null).orEmpty()
        return Settings(
            language = AppLanguage.entries.find { it.name == prefs.getString(Language, null) } ?: AppLanguage.System,
            theme = AppTheme.entries.find { it.name == prefs.getString(Theme, null) } ?: AppTheme.Green,
            reduceMotion = prefs.getBoolean(ReduceMotion, false),
            notifications = prefs.getBoolean(Notifications, true),
            topics = NotificationTopic.entries.filterNot { it.name in topicsOff }.toSet(),
            privacy = PrivacyOption.entries.filterNot { it.name in privacyOff }.toSet(),
        )
    }

    private companion object {
        const val Language = "language"
        const val Theme = "theme"
        const val ReduceMotion = "reduce_motion"
        const val Notifications = "notifications"
        const val TopicsOff = "topics_off"
        const val PrivacyOff = "privacy_off"
    }
}
