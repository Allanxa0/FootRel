package com.footrel.app.ui.profile

import androidx.annotation.StringRes
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.R
import com.footrel.app.data.FollowSamples
import com.footrel.app.data.Pick
import com.footrel.app.data.Team
import com.footrel.app.data.UserData
import com.footrel.app.data.sampleUserId
import com.footrel.app.ui.components.*
import com.footrel.app.ui.home.TeamBadge
import java.time.format.DateTimeFormatter

private const val BioLimit = 120
private const val NameLimit = 40

private enum class ProfileTab(@StringRes val label: Int) {
    Overview(R.string.profile_tab_overview),
    Activity(R.string.profile_tab_activity),
    Badges(R.string.profile_tab_badges),
}

private val Badge.title: Int
    get() = when (this) {
        Badge.FirstPrediction -> R.string.badge_first
        Badge.Forecaster -> R.string.badge_forecaster
        Badge.Sharp -> R.string.badge_sharp
        Badge.Voter -> R.string.badge_voter
        Badge.Supporter -> R.string.badge_supporter
        Badge.Player -> R.string.badge_player
    }

private val Badge.about: Int
    get() = when (this) {
        Badge.FirstPrediction -> R.string.badge_first_about
        Badge.Forecaster -> R.string.badge_forecaster_about
        Badge.Sharp -> R.string.badge_sharp_about
        Badge.Voter -> R.string.badge_voter_about
        Badge.Supporter -> R.string.badge_supporter_about
        Badge.Player -> R.string.badge_player_about
    }

/**
 * The signed-in user's profile: identity, figures, favorites, history and badges.
 * Backend: load photo and ID from the account.
 */
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    username: String,
    onBack: () -> Unit,
    onMatch: (String) -> Unit,
    onTeam: (String) -> Unit,
    onClub: (String) -> Unit,
    onNation: (String) -> Unit,
    onEditFollowing: () -> Unit,
    onFriends: () -> Unit,
) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(ProfileTab.Overview) }
    var picking by rememberSaveable { mutableStateOf<Boolean?>(null) } // true: nation, false: club
    var editing by rememberSaveable { mutableStateOf(false) }
    val club = FollowSamples.clubs.find { it.code == data.favoriteClub }
    val nation = FollowSamples.nations.find { it.code == data.favoriteNation }

    LaunchedEffect(data.picks, data.ballots) { viewModel.load() }

    SectionScreen(stringResource(R.string.profile_title), onBack) {
        Header(username, data, onEdit = { editing = true })
        Row(Modifier.fillMaxWidth().appear(1).height(IntrinsicSize.Max), Arrangement.spacedBy(8.dp)) {
            val tile = Modifier.weight(1f).fillMaxHeight()
            Counter("${data.picks.size}", R.string.tab_predictions, tile)
            val hitRate = if (state.activity.settled == 0) "–"
            else "${state.activity.hits * 100 / state.activity.settled}%"
            Counter(hitRate, R.string.profile_hits, tile)
            Counter("${data.ballots.size}", R.string.profile_votes, tile)
            Counter("${data.scores.points}", R.string.profile_points, tile)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ProfileTab.entries.forEach { BrandChip(tab == it, stringResource(it.label), { tab = it }) }
        }
        when (tab) {
            ProfileTab.Overview -> {
                Favorite(R.string.profile_club, club, Modifier.appear()) { picking = false }
                Favorite(R.string.profile_nation, nation, Modifier.appear(1)) { picking = true }
                Following(data.followed, onTeam)
                SecondaryButton(stringResource(R.string.profile_edit_following), onEditFollowing)
                SecondaryButton(stringResource(R.string.friends_title), onFriends)
            }
            ProfileTab.Activity -> History(state, onMatch, viewModel::load)
            ProfileTab.Badges -> Badges(badges(data, state.activity.hits))
        }
    }

    picking?.let { isNation ->
        TeamPicker(
            title = if (isNation) R.string.profile_nation else R.string.profile_club,
            teams = if (isNation) FollowSamples.nations else FollowSamples.clubs,
            selected = (if (isNation) nation else club)?.code,
            onPick = {
                if (isNation) onNation(it) else onClub(it)
                picking = null
            },
            onDismiss = { picking = null },
        )
    }
    if (editing) {
        EditSheet(
            username = username,
            data = data,
            onSave = { name, bio, color ->
                viewModel.save(name, bio, color)
                editing = false
            },
            onDismiss = { editing = false },
        )
    }
}

@Composable
private fun Header(username: String, data: UserData, onEdit: () -> Unit) {
    val id = sampleUserId(username)
    val clipboard = LocalClipboardManager.current
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val profile = data.profile
    GlassCard(Modifier.fillMaxWidth().appear()) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            UserAvatar(profile.displayName.ifBlank { username }, size = 96.dp, color = profile.color)
            Text(profile.displayName.ifBlank { username }, style = MaterialTheme.typography.headlineMedium)
            Text("@$username", color = MaterialTheme.colorScheme.primary)
            if (profile.bio.isNotBlank()) Text(profile.bio, textAlign = TextAlign.Center)
            profile.joined?.let {
                val month = it.format(DateTimeFormatter.ofPattern("LLLL yyyy", appLocale()))
                Text(stringResource(R.string.profile_joined, month), style = MaterialTheme.typography.bodySmall, color = muted)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onEdit) { Text(stringResource(R.string.profile_edit)) }
                TextButton(onClick = { clipboard.setText(AnnotatedString(id)) }) {
                    Text("${stringResource(R.string.profile_copy_id)} · $id")
                }
            }
        }
    }
}

@Composable
private fun Counter(value: String, @StringRes label: Int, modifier: Modifier) {
    GlassCard(modifier) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 4.dp)
                .semantics(mergeDescendants = true) {},
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Text(stringResource(label), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun Following(followed: Set<String>, onTeam: (String) -> Unit) {
    val teams = (FollowSamples.clubs + FollowSamples.nations).filter { it.code in followed }
    GlassCard(Modifier.fillMaxWidth().appear(2)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.follow_title), style = MaterialTheme.typography.titleMedium)
            if (teams.isEmpty()) {
                Text(
                    stringResource(R.string.profile_following_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(teams, key = { it.code }) { team ->
                        Column(
                            Modifier.clickable(role = Role.Button) { onTeam(team.code) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            TeamBadge(team, size = 48.dp)
                            Text(team.name, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun History(state: ProfileState, onMatch: (String) -> Unit, onRetry: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val activity = state.activity
    when {
        state.failed -> {
            Text(stringResource(R.string.profile_history_error), color = MaterialTheme.colorScheme.error)
            SecondaryButton(stringResource(R.string.action_retry), onRetry)
        }
        activity.predictions.isEmpty() && activity.ballots.isEmpty() ->
            if (state.loading) CircularProgressIndicator()
            else Text(stringResource(R.string.profile_history_empty), color = muted)
        else -> {
            activity.predictions.forEach { entry ->
                val pick = when (entry.pick) {
                    Pick.Home -> entry.match.home.name
                    Pick.Draw -> stringResource(R.string.predictions_draw)
                    Pick.Away -> entry.match.away.name
                }
                val result = when (entry.correct) {
                    true -> R.string.history_hit
                    false -> R.string.history_miss
                    null -> R.string.history_pending
                }
                HistoryCard(
                    title = "${entry.match.home.name} – ${entry.match.away.name}",
                    detail = stringResource(R.string.history_pick, pick),
                    status = stringResource(result),
                ) { onMatch(entry.match.id) }
            }
            activity.ballots.forEach { entry ->
                HistoryCard(
                    title = "${entry.match.home.name} – ${entry.match.away.name}",
                    detail = stringResource(R.string.history_mvp, entry.players.joinToString()),
                    status = stringResource(R.string.tab_mvp),
                ) { onMatch(entry.match.id) }
            }
        }
    }
}

@Composable
private fun HistoryCard(title: String, detail: String, status: String, onClick: () -> Unit) {
    GlassCard(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(status, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun Badges(earned: Set<Badge>) {
    Badge.entries.forEach { badge ->
        val unlocked = badge in earned
        val state = stringResource(if (unlocked) R.string.badge_unlocked else R.string.badge_locked)
        GlassCard(Modifier.fillMaxWidth()) {
            Row(
                Modifier.padding(16.dp).semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Icon shape and spoken state tell locked from unlocked without relying on color.
                Icon(
                    if (unlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                    contentDescription = state,
                    tint = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                )
                Column {
                    Text(stringResource(badge.title), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(badge.about),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun Favorite(@StringRes label: Int, team: Team?, modifier: Modifier, onClick: () -> Unit) {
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
private fun EditSheet(
    username: String,
    data: UserData,
    onSave: (String, String, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(data.profile.displayName) }
    var bio by rememberSaveable { mutableStateOf(data.profile.bio) }
    var color by rememberSaveable { mutableIntStateOf(data.profile.color) }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding().navigationBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.profile_edit), style = MaterialTheme.typography.titleLarge)
            Row(Modifier.align(Alignment.CenterHorizontally), Arrangement.spacedBy(8.dp)) {
                AvatarColors.indices.forEach { index ->
                    val label = stringResource(R.string.profile_color, index + 1)
                    Box(
                        Modifier.size(52.dp).clip(CircleShape)
                            .selectable(color == index, role = Role.RadioButton) { color = index }
                            .semantics { contentDescription = label },
                        contentAlignment = Alignment.Center,
                    ) {
                        UserAvatar(name.ifBlank { username }, size = 44.dp, color = index)
                        if (color == index) {
                            Box(Modifier.matchParentSize().border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape))
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                modifier = Modifier.align(Alignment.BottomEnd).size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
            AuthTextField(name, { name = it.take(NameLimit) }, stringResource(R.string.profile_display_name))
            AuthTextField(bio, { bio = it.take(BioLimit) }, stringResource(R.string.profile_bio))
            Text(
                "${bio.length}/$BioLimit",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PrimaryButton(stringResource(R.string.action_save), { onSave(name, bio, color) })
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
