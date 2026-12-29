package com.footrel.app.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.data.AppLanguage
import com.footrel.app.data.AppTheme
import com.footrel.app.data.Settings
import com.footrel.app.data.sampleUserId
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.components.InfoDialog
import com.footrel.app.ui.components.NavRow
import com.footrel.app.ui.components.PrimaryButton
import com.footrel.app.ui.components.SecondaryButton
import com.footrel.app.ui.components.SectionScreen
import com.footrel.app.ui.components.SwitchRow
import com.footrel.app.ui.components.UserAvatar
import com.footrel.app.ui.components.appear

enum class SettingsPage { Notifications, Privacy, Help, About }

private val AppLanguage.label: Int
    @StringRes get() = when (this) {
        AppLanguage.System -> R.string.language_system
        AppLanguage.Spanish -> R.string.language_spanish
        AppLanguage.English -> R.string.language_english
    }

private val AppTheme.label: Int
    @StringRes get() = when (this) {
        AppTheme.Green -> R.string.theme_green
        AppTheme.Black -> R.string.theme_black
    }

/** Settings hub. [user] is null for guests, who see a sign-in entry instead of the account. */
@Composable
fun SettingsScreen(
    user: String?,
    avatarColor: Int,
    settings: Settings,
    onChange: ((Settings) -> Settings) -> Unit,
    onBack: () -> Unit,
    onProfile: () -> Unit,
    onFollowing: () -> Unit,
    onPage: (SettingsPage) -> Unit,
    onSignOut: () -> Unit,
) {
    var pickingLanguage by rememberSaveable { mutableStateOf(false) }
    var pickingTheme by rememberSaveable { mutableStateOf(false) }
    var passwordInfo by rememberSaveable { mutableStateOf(false) }

    SectionScreen(stringResource(R.string.menu_settings), onBack) {
        Group(R.string.settings_account, Modifier.appear()) {
            if (user != null) {
                Row(
                    Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    UserAvatar(user, size = 56.dp, color = avatarColor)
                    Column {
                        Text(user, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            stringResource(R.string.profile_id, sampleUserId(user)),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                NavRow(Icons.Filled.Person, stringResource(R.string.menu_profile), onClick = onProfile)
                NavRow(Icons.Filled.Star, stringResource(R.string.follow_title), onClick = onFollowing)
                NavRow(Icons.Filled.Lock, stringResource(R.string.account_password)) { passwordInfo = true }
            } else {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.settings_guest))
                    PrimaryButton(stringResource(R.string.action_login), onSignOut)
                }
            }
        }
        Group(R.string.settings_preferences, Modifier.appear(1)) {
            NavRow(
                ImageVector.vectorResource(R.drawable.ic_globe),
                stringResource(R.string.settings_language),
                stringResource(settings.language.label),
            ) { pickingLanguage = true }
            NavRow(
                ImageVector.vectorResource(R.drawable.ic_palette),
                stringResource(R.string.settings_theme),
                stringResource(settings.theme.label),
            ) { pickingTheme = true }
            SwitchRow(stringResource(R.string.settings_reduce_motion), settings.reduceMotion, { on ->
                onChange { it.copy(reduceMotion = on) }
            })
            NavRow(Icons.Filled.Notifications, stringResource(R.string.menu_notifications)) {
                onPage(SettingsPage.Notifications)
            }
            NavRow(Icons.Filled.Lock, stringResource(R.string.settings_privacy)) { onPage(SettingsPage.Privacy) }
        }
        Group(R.string.settings_support, Modifier.appear(2)) {
            NavRow(Icons.Filled.Info, stringResource(R.string.menu_help)) { onPage(SettingsPage.Help) }
            NavRow(Icons.Filled.Info, stringResource(R.string.settings_about)) { onPage(SettingsPage.About) }
        }
        if (user != null) {
            SecondaryButton(stringResource(R.string.menu_logout), onSignOut, Modifier.appear(3))
        }
    }

    if (pickingLanguage) {
        Choices(
            title = R.string.settings_language,
            options = AppLanguage.entries.map { it to it.label },
            selected = settings.language,
            onPick = { picked ->
                pickingLanguage = false
                onChange { it.copy(language = picked) }
            },
            onDismiss = { pickingLanguage = false },
        )
    }
    if (pickingTheme) {
        Choices(
            title = R.string.settings_theme,
            options = AppTheme.entries.map { it to it.label },
            selected = settings.theme,
            onPick = { picked ->
                pickingTheme = false
                onChange { it.copy(theme = picked) }
            },
            onDismiss = { pickingTheme = false },
        )
    }
    if (passwordInfo) {
        InfoDialog(
            stringResource(R.string.account_password),
            stringResource(R.string.needs_server),
        ) { passwordInfo = false }
    }
}

/** A titled glass card holding related rows. */
@Composable
internal fun Group(@StringRes title: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        GlassCard(Modifier.fillMaxWidth()) { Column { content() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> Choices(
    title: Int,
    options: List<Pair<T, Int>>,
    selected: T,
    onPick: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding().padding(16.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleLarge)
            options.forEach { (value, label) ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp)
                        .selectable(value == selected, role = Role.RadioButton) { onPick(value) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RadioButton(selected = value == selected, onClick = null)
                    Text(stringResource(label))
                }
            }
        }
    }
}
