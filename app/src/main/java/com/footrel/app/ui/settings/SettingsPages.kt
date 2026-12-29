package com.footrel.app.ui.settings

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.footrel.app.BuildConfig
import com.footrel.app.R
import com.footrel.app.data.NotificationTopic
import com.footrel.app.data.PrivacyOption
import com.footrel.app.data.Settings
import com.footrel.app.ui.components.BrandLogo
import com.footrel.app.ui.account.DeleteState
import com.footrel.app.ui.auth.message
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.components.InfoDialog
import com.footrel.app.ui.components.SecondaryButton
import com.footrel.app.ui.components.SectionScreen
import com.footrel.app.ui.components.SwitchRow
import com.footrel.app.ui.components.appear
import com.footrel.app.ui.components.shareText

private val NotificationTopic.label: Int
    @StringRes get() = when (this) {
        NotificationTopic.MatchStart -> R.string.notify_start
        NotificationTopic.Goals -> R.string.notify_goals
        NotificationTopic.Results -> R.string.notify_results
        NotificationTopic.News -> R.string.news_title
        NotificationTopic.Friends -> R.string.notify_friends
    }

private val PrivacyOption.label: Int
    @StringRes get() = when (this) {
        PrivacyOption.PublicProfile -> R.string.privacy_public
        PrivacyOption.OnlineStatus -> R.string.privacy_online
        PrivacyOption.FriendRequests -> R.string.privacy_requests
    }

private val Faq = listOf(
    R.string.faq_follow_q to R.string.faq_follow_a,
    R.string.faq_data_q to R.string.faq_data_a,
    R.string.faq_friends_q to R.string.faq_friends_a,
    R.string.faq_predictions_q to R.string.faq_predictions_a,
)

/** Backend: register the device for push and send only the enabled topics. */
@Composable
fun NotificationsScreen(settings: Settings, onChange: ((Settings) -> Settings) -> Unit, onBack: () -> Unit) {
    SectionScreen(stringResource(R.string.menu_notifications), onBack) {
        GlassCard(Modifier.fillMaxWidth().appear()) {
            SwitchRow(stringResource(R.string.notify_all), settings.notifications, { on ->
                onChange { it.copy(notifications = on) }
            })
        }
        Group(R.string.notify_topics, Modifier.appear(1)) {
            NotificationTopic.entries.forEach { topic ->
                SwitchRow(
                    title = stringResource(topic.label),
                    checked = topic in settings.topics,
                    onChange = { on -> onChange { it.copy(topics = if (on) it.topics + topic else it.topics - topic) } },
                    enabled = settings.notifications,
                )
            }
        }
        Text(stringResource(R.string.notify_note), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun PrivacyScreen(
    signedIn: Boolean,
    settings: Settings,
    onChange: ((Settings) -> Settings) -> Unit,
    blocked: Map<String, String>,
    onUnblock: (String) -> Unit,
    deletion: DeleteState,
    onDelete: () -> Unit,
    onDismissDelete: () -> Unit,
    onBack: () -> Unit,
) {
    var policy by rememberSaveable { mutableStateOf(false) }
    var confirming by rememberSaveable { mutableStateOf(false) }
    SectionScreen(stringResource(R.string.settings_privacy), onBack) {
        if (signedIn) {
            Group(R.string.privacy_visibility, Modifier.appear()) {
                PrivacyOption.entries.forEach { option ->
                    SwitchRow(stringResource(option.label), option in settings.privacy, { on ->
                        onChange { it.copy(privacy = if (on) it.privacy + option else it.privacy - option) }
                    })
                }
            }
        }
        if (blocked.isNotEmpty()) {
            Group(R.string.privacy_blocked, Modifier.appear(1)) {
                blocked.forEach { (id, name) ->
                    Row(Modifier.padding(start = 18.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(name, Modifier.weight(1f))
                        TextButton(onClick = { onUnblock(id) }) { Text(stringResource(R.string.privacy_unblock)) }
                    }
                }
            }
        }
        SecondaryButton(stringResource(R.string.privacy_policy), { policy = true })
        if (signedIn) {
            SecondaryButton(stringResource(R.string.account_delete), { confirming = true })
            deletion.failure?.let {
                Text(it.message(), color = MaterialTheme.colorScheme.error)
            }
        }
    }
    if (policy) {
        InfoDialog(stringResource(R.string.privacy_policy), stringResource(R.string.privacy_policy_pending)) {
            policy = false
        }
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = {
                confirming = false
                onDismissDelete()
            },
            title = { Text(stringResource(R.string.account_delete)) },
            text = { Text(stringResource(R.string.account_delete_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirming = false
                        onDelete()
                    },
                    enabled = !deletion.deleting,
                ) { Text(stringResource(R.string.account_delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirming = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@Composable
fun HelpScreen(onBack: () -> Unit) {
    SectionScreen(stringResource(R.string.menu_help), onBack) {
        Faq.forEachIndexed { i, (question, answer) -> Question(question, answer, Modifier.appear(i)) }
    }
}

@Composable
private fun Question(question: Int, answer: Int, modifier: Modifier) {
    var open by rememberSaveable(question) { mutableStateOf(false) }
    GlassCard(modifier.fillMaxWidth()) {
        Column(Modifier.clickable(role = Role.Button) { open = !open }.padding(18.dp)) {
            Text(stringResource(question), style = MaterialTheme.typography.titleMedium)
            AnimatedVisibility(open) {
                Text(
                    stringResource(answer),
                    Modifier.padding(top = 8.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val invite = stringResource(R.string.invite_text)
    SectionScreen(stringResource(R.string.settings_about), onBack) {
        Column(
            Modifier.fillMaxWidth().appear(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BrandLogo()
            Text(stringResource(R.string.brand_wordmark), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            Text(stringResource(R.string.about_version, BuildConfig.VERSION_NAME), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        GlassCard(Modifier.fillMaxWidth().appear(1)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.welcome_tagline))
                Text(stringResource(R.string.about_sample), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        SecondaryButton(stringResource(R.string.about_share), { context.shareText(invite) })
    }
}
