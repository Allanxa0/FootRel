package com.footrel.app.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.data.FollowSamples
import com.footrel.app.data.Team
import com.footrel.app.data.sampleUserId
import com.footrel.app.ui.components.*
import com.footrel.app.ui.home.TeamBadge

data class ProfileUi(
    val username: String,
    val favoriteClub: Team?,
    val favoriteNation: Team?,
    val following: List<Team>,
    val favoriteMatches: Int,
    val predictions: Int,
)

/**
 * The signed-in user's profile.
 * Backend: load photo, ID, join date and counters from the account, and save changes there.
 */
@Composable
fun ProfileScreen(
    profile: ProfileUi,
    onBack: () -> Unit,
    onClub: (String) -> Unit,
    onNation: (String) -> Unit,
    onEditFollowing: () -> Unit,
    onFriends: () -> Unit,
) {
    var picking by rememberSaveable { mutableStateOf<Boolean?>(null) } // true: nation, false: club
    val id = sampleUserId(profile.username)
    val clipboard = LocalClipboardManager.current
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    SectionScreen(stringResource(R.string.profile_title), onBack) {
        GlassCard(Modifier.fillMaxWidth().appear()) {
            Column(
                Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                UserAvatar(profile.username, size = 96.dp)
                Text(profile.username, style = MaterialTheme.typography.headlineMedium)
                Text(stringResource(R.string.profile_id, id), color = muted)
                TextButton(onClick = { clipboard.setText(AnnotatedString(id)) }) {
                    Text(stringResource(R.string.profile_copy_id))
                }
            }
        }
        Row(Modifier.fillMaxWidth().appear(1).height(IntrinsicSize.Max), Arrangement.spacedBy(10.dp)) {
            val tile = Modifier.weight(1f).fillMaxHeight()
            Counter(profile.following.size, R.string.profile_following, tile)
            Counter(profile.favoriteMatches, R.string.tab_favorites, tile)
            Counter(profile.predictions, R.string.tab_predictions, tile)
        }
        Favorite(R.string.profile_club, profile.favoriteClub, Modifier.appear(2)) { picking = false }
        Favorite(R.string.profile_nation, profile.favoriteNation, Modifier.appear(3)) { picking = true }
        GlassCard(Modifier.fillMaxWidth().appear(4)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.follow_title), style = MaterialTheme.typography.titleMedium)
                if (profile.following.isEmpty()) {
                    Text(stringResource(R.string.profile_following_empty), color = muted)
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(profile.following, key = { it.code }) { team ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                TeamBadge(team, size = 44.dp)
                                Text(team.name, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
        SecondaryButton(stringResource(R.string.profile_edit_following), onEditFollowing)
        SecondaryButton(stringResource(R.string.friends_title), onFriends)
    }

    picking?.let { nation ->
        TeamPicker(
            title = if (nation) R.string.profile_nation else R.string.profile_club,
            teams = if (nation) FollowSamples.nations else FollowSamples.clubs,
            selected = (if (nation) profile.favoriteNation else profile.favoriteClub)?.code,
            onPick = {
                if (nation) onNation(it) else onClub(it)
                picking = null
            },
            onDismiss = { picking = null },
        )
    }
}

@Composable
private fun Counter(value: Int, label: Int, modifier: Modifier) {
    GlassCard(modifier) {
        Column(
            Modifier.fillMaxWidth().padding(12.dp).semantics(mergeDescendants = true) {},
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("$value", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text(stringResource(label), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun Favorite(label: Int, team: Team?, modifier: Modifier, onClick: () -> Unit) {
    GlassCard(modifier.fillMaxWidth()) {
        Surface(onClick = onClick, color = Color.Transparent) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (team != null) TeamBadge(team, size = 44.dp)
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(label),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        team?.name ?: stringResource(R.string.profile_choose),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Icon(Icons.Filled.Edit, stringResource(R.string.profile_change), tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TeamPicker(title: Int, teams: List<Team>, selected: String?, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleLarge)
            teams.forEach { team ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp)
                        .selectable(team.code == selected, role = Role.RadioButton) { onPick(team.code) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    TeamBadge(team, size = 32.dp)
                    Text(team.name, Modifier.weight(1f))
                    if (team.code == selected) Icon(Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
