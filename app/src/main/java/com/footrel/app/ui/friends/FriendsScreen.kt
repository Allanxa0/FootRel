package com.footrel.app.ui.friends

import androidx.annotation.StringRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.R
import com.footrel.app.data.Friend
import com.footrel.app.data.RequestResult
import com.footrel.app.data.sampleUserId
import com.footrel.app.ui.components.AuthTextField
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.components.PrimaryButton
import com.footrel.app.ui.components.SecondaryButton
import com.footrel.app.ui.components.SectionScreen
import com.footrel.app.ui.components.UserAvatar
import com.footrel.app.ui.components.appear
import com.footrel.app.ui.components.shareText

private val RequestResult.message: Int
    @StringRes get() = when (this) {
        RequestResult.Sent -> R.string.friends_sent
        RequestResult.InvalidId -> R.string.friends_invalid
        RequestResult.OwnId -> R.string.friends_own
        RequestResult.AlreadyFriend -> R.string.friends_already
        RequestResult.AlreadySent -> R.string.friends_pending_already
    }

/**
 * Friend list, invitations, requests by ID and a points ranking.
 * Backend: create personal invite links that add the sender as a friend when opened.
 */
@Composable
fun FriendsScreen(viewModel: FriendsViewModel, username: String?, points: Int, onBack: () -> Unit) {
    val friends by viewModel.friends.collectAsStateWithLifecycle()
    val requests by viewModel.requests.collectAsStateWithLifecycle()
    val incoming by viewModel.incoming.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var removing by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val invite = stringResource(R.string.invite_text)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    SectionScreen(stringResource(R.string.friends_title), onBack) {
        GlassCard(Modifier.fillMaxWidth().appear()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.friends_invite_title), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.friends_invite_about), color = muted)
                PrimaryButton(stringResource(R.string.friends_invite), { context.shareText(invite) })
            }
        }

        if (username != null && incoming.isNotEmpty()) {
            Heading(stringResource(R.string.friends_incoming, incoming.size))
            GlassCard(Modifier.fillMaxWidth()) {
                Column {
                    incoming.forEach { person ->
                        Row(
                            Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            UserAvatar(person.username, size = 40.dp)
                            Column(Modifier.weight(1f)) {
                                Text(person.username, fontWeight = FontWeight.Bold)
                                if (person.sample) Text(stringResource(R.string.friends_sample), color = muted)
                            }
                            TextButton(onClick = { viewModel.answer(person.id, false) }) {
                                Text(stringResource(R.string.friends_decline))
                            }
                            TextButton(onClick = { viewModel.answer(person.id, true) }) {
                                Text(stringResource(R.string.friends_accept))
                            }
                        }
                    }
                }
            }
        }

        Heading(stringResource(R.string.friends_list, friends.size))
        if (friends.isEmpty()) Text(stringResource(R.string.friends_empty), color = muted)
        if (friends.isNotEmpty()) {
            GlassCard(Modifier.fillMaxWidth().appear(1)) {
                Column(Modifier.animateContentSize()) {
                    friends.forEach { friend -> FriendRow(friend) { selected = friend.id } }
                }
            }
        }

        Heading(stringResource(R.string.friends_add))
        if (username == null) {
            Text(stringResource(R.string.friends_guest), color = muted)
        } else {
            val ownId = sampleUserId(username)
            AuthTextField(
                value = form.id,
                onValueChange = viewModel::onId,
                label = stringResource(R.string.friends_id),
                error = form.result?.takeIf { it != RequestResult.Sent }?.let { stringResource(it.message) },
                imeAction = ImeAction.Done,
                onDone = { viewModel.send(ownId) },
            )
            SecondaryButton(stringResource(R.string.friends_send), { viewModel.send(ownId) })
            if (form.result == RequestResult.Sent) {
                Text(stringResource(R.string.friends_sent), color = MaterialTheme.colorScheme.primary)
            }
            if (form.failed) Text(stringResource(R.string.error_network), color = MaterialTheme.colorScheme.error)
            Text(stringResource(R.string.friends_your_id, ownId), color = muted)
        }

        if (requests.isNotEmpty()) {
            Heading(stringResource(R.string.friends_pending))
            GlassCard(Modifier.fillMaxWidth()) {
                Column {
                    requests.forEach { id ->
                        Row(Modifier.padding(start = 18.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(id, Modifier.weight(1f))
                            TextButton(onClick = { viewModel.cancel(id) }) { Text(stringResource(R.string.action_cancel)) }
                        }
                    }
                }
            }
        }

        if (friends.isNotEmpty()) {
            Heading(stringResource(R.string.friends_ranking))
            val you = username ?: stringResource(R.string.home_guest)
            val ranking = (friends.map { it.username to it.points } + (you to points)).sortedByDescending { it.second }
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                    ranking.forEachIndexed { i, (name, score) ->
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 48.dp).semantics(mergeDescendants = true) {},
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("${i + 1}", Modifier.width(28.dp), color = MaterialTheme.colorScheme.primary)
                            Text(name, Modifier.weight(1f), fontWeight = if (name == you) FontWeight.Bold else null)
                            Text(stringResource(R.string.friends_points, score))
                        }
                    }
                }
            }
        }
    }

    friends.find { it.id == selected }?.let { friend ->
        val challenge = stringResource(R.string.friends_challenge_text, friend.username, points)
        FriendSheet(
            friend = friend,
            onChallenge = { context.shareText(challenge) },
            onRemove = {
                selected = null
                removing = friend.id
            },
            onDismiss = { selected = null },
        )
    }

    removing?.let { id ->
        AlertDialog(
            onDismissRequest = { removing = null },
            title = { Text(stringResource(R.string.friends_remove)) },
            text = { Text(stringResource(R.string.friends_remove_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.remove(id)
                    removing = null
                }) { Text(stringResource(R.string.friends_remove)) }
            },
            dismissButton = {
                TextButton(onClick = { removing = null }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@Composable
private fun Heading(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}

@Composable
private fun FriendRow(friend: Friend, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Avatar(friend)
        Column(Modifier.weight(1f)) {
            Text(friend.username, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                listOfNotNull(
                    stringResource(if (friend.online) R.string.friends_online else R.string.friends_offline),
                    friend.favoriteTeam?.name,
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (friend.sample) {
            Text(
                stringResource(R.string.friends_sample),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun Avatar(friend: Friend) {
    Box {
        UserAvatar(friend.username, size = 48.dp)
        if (friend.online) {
            Box(
                Modifier.align(Alignment.BottomEnd).size(14.dp).background(Color(0xFF2ECC40), CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FriendSheet(friend: Friend, onChallenge: () -> Unit, onRemove: () -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            UserAvatar(friend.username, size = 80.dp)
            Text(friend.username, style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.profile_id, friend.id), color = MaterialTheme.colorScheme.onSurfaceVariant)
            friend.favoriteTeam?.let { Text(stringResource(R.string.profile_club) + ": " + it.name) }
            Text(stringResource(R.string.friends_points, friend.points))
            PrimaryButton(stringResource(R.string.friends_challenge), onChallenge)
            SecondaryButton(stringResource(R.string.friends_remove), onRemove)
        }
    }
}
