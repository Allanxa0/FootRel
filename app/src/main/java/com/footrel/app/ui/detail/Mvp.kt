package com.footrel.app.ui.detail

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.data.*
import com.footrel.app.ui.components.*
import com.footrel.app.ui.home.TeamBadge
import com.footrel.app.ui.theme.LocalReduceMotion
import kotlin.math.roundToInt

private val Gold = Color(0xFFFFD43B)
private val Silver = Color(0xFFD5DBE1)
private val Bronze = Color(0xFFE0A070)

/** Voting while the match is live; the community count once it has finished. */
@Composable
fun MvpTab(
    detail: MatchDetail,
    state: MvpState,
    signedIn: Boolean,
    onToggle: (PlayerKey) -> Unit,
    onSubmit: () -> Unit,
    onRetry: () -> Unit,
    onPlayer: (PlayerKey) -> Unit,
    onSignIn: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (detail.match.status is MatchStatus.Finished) {
            Results(detail, state, onRetry, onPlayer)
        } else {
            Ballot(detail, state, signedIn, onToggle, onSubmit, onSignIn)
        }
    }
}

@Composable
private fun Ballot(
    detail: MatchDetail,
    state: MvpState,
    signedIn: Boolean,
    onToggle: (PlayerKey) -> Unit,
    onSubmit: () -> Unit,
    onSignIn: () -> Unit,
) {
    var home by rememberSaveable { mutableStateOf(true) }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    SectionTitle(stringResource(R.string.mvp_vote_title))
    Text(stringResource(R.string.mvp_vote_about, MvpPicks), color = muted)
    if (!signedIn) GuestPrompt(stringResource(R.string.mvp_guest), onSignIn)

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        BrandChip(home, detail.match.home.name, { home = true })
        BrandChip(!home, detail.match.away.name, { home = false })
    }
    GlassCard(Modifier.fillMaxWidth().animateContentSize()) {
        Column(Modifier.padding(vertical = 6.dp)) {
            detail.playersWhoPlayed().filter { it.key.home == home }
                .sortedByDescending { detail.ratings[it.key] ?: 0.0 }
                .forEach { participant ->
                    val selected = participant.key in state.selection
                    Candidate(
                        participant = participant,
                        rating = detail.ratings[participant.key],
                        selected = selected,
                        enabled = signedIn && (selected || state.selection.size < MvpPicks),
                        onToggle = { onToggle(participant.key) },
                    )
                }
        }
    }
    if (signedIn) {
        val upToDate = state.saved.isNotEmpty() && state.saved == state.selection
        Text(stringResource(R.string.mvp_selected, state.selection.size, MvpPicks), color = muted)
        if (upToDate) {
            Text(stringResource(R.string.mvp_saved), color = MaterialTheme.colorScheme.primary)
        } else if (state.selection.isNotEmpty()) {
            PrimaryButton(
                stringResource(if (state.saved.isEmpty()) R.string.mvp_send else R.string.mvp_update),
                onSubmit,
                loading = state.saving,
            )
        }
        if (state.failed) Text(stringResource(R.string.mvp_failed), color = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun Candidate(participant: Participant, rating: Double?, selected: Boolean, enabled: Boolean, onToggle: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp)
            .toggleable(selected, enabled = enabled, role = Role.Checkbox, onValueChange = { onToggle() })
            .background(if (selected) colors.primary.copy(alpha = 0.14f) else Color.Transparent)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PlayerAvatar(size = 42.dp)
        Column(Modifier.weight(1f)) {
            Text(participant.player.name, style = MaterialTheme.typography.titleMedium)
            PlayerFacts(participant)
        }
        rating?.let { RatingPill(it) }
        Box(
            Modifier.size(28.dp).clip(CircleShape)
                .background(if (selected) colors.primary else Color.Transparent)
                .border(1.5.dp, if (selected) colors.primary else colors.outline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) Icon(Icons.Filled.Check, null, Modifier.size(18.dp), colors.onPrimary)
        }
    }
}

/** Shirt number followed by an icon for each goal and card. */
@Composable
private fun PlayerFacts(participant: Participant) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            "${participant.player.number}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        repeat(participant.goals) { EventIcon(EventType.Goal, size = 14.dp) }
        repeat(participant.yellows) { EventIcon(EventType.Yellow, size = 14.dp) }
        repeat(participant.reds) { EventIcon(EventType.Red, size = 14.dp) }
        if (participant.assists > 0) {
            Text(
                stringResource(R.string.player_assists_short, participant.assists),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun RatingPill(rating: Double, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.player_rating_desc, "%.1f".format(rating))
    Text(
        "%.1f".format(rating),
        modifier = modifier.clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = if (rating >= 7.0) 1f else 0.25f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .semantics { contentDescription = label },
        color = if (rating >= 7.0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.labelLarge,
    )
}

@Composable
private fun Results(detail: MatchDetail, state: MvpState, onRetry: () -> Unit, onPlayer: (PlayerKey) -> Unit) {
    val results = state.results
    if (results == null) {
        if (state.failed) {
            Text(stringResource(R.string.mvp_error), color = MaterialTheme.colorScheme.error)
            SecondaryButton(stringResource(R.string.action_retry), onRetry)
        } else {
            CircularProgressIndicator()
        }
        return
    }
    Podium(detail, results, onPlayer)
    SectionTitle(stringResource(R.string.mvp_all_votes))
    GlassCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(vertical = 6.dp)) {
            results.entries.forEachIndexed { index, entry ->
                val participant = detail.participant(entry.key) ?: return@forEachIndexed
                val share = entry.share(results)
                Column(
                    Modifier.fillMaxWidth().clickable(role = Role.Button) { onPlayer(entry.key) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("${index + 1}", Modifier.width(24.dp), color = MaterialTheme.colorScheme.primary)
                        TeamBadge(if (entry.key.home) detail.match.home else detail.match.away, size = 24.dp)
                        Text(participant.player.name, Modifier.weight(1f))
                        if (entry.key in state.saved) {
                            Text(
                                stringResource(R.string.mvp_yours),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Text("${(share * 100).roundToInt()}%", fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { share },
                        modifier = Modifier.fillMaxWidth(),
                        drawStopIndicator = {},
                    )
                }
            }
        }
    }
}

private fun MvpEntry.share(results: MvpResults): Float =
    if (results.voters == 0) 0f else votes.toFloat() / results.voters

/** The three most voted players, the winner raised in the middle. */
@Composable
fun Podium(detail: MatchDetail, results: MvpResults, onPlayer: (PlayerKey) -> Unit, modifier: Modifier = Modifier) {
    val top = results.entries.take(3)
    if (top.isEmpty()) return
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(stringResource(R.string.mvp_title))
        GlassCard(Modifier.fillMaxWidth().appear()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 16.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                // Shown as second, first, third.
                listOf(1, 0, 2).forEach { place ->
                    val entry = top.getOrNull(place)
                    if (entry == null) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        PodiumPlace(detail, entry, entry.share(results), place, onPlayer, Modifier.weight(1f))
                    }
                }
            }
        }
        Text(
            stringResource(R.string.mvp_voters, results.voters),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PodiumPlace(
    detail: MatchDetail,
    entry: MvpEntry,
    share: Float,
    place: Int,
    onPlayer: (PlayerKey) -> Unit,
    modifier: Modifier,
) {
    val participant = detail.participant(entry.key) ?: return
    val medal = listOf(Gold, Silver, Bronze)[place]
    val avatar: Dp = if (place == 0) 76.dp else 60.dp
    val target: Dp = listOf(72.dp, 48.dp, 32.dp)[place]
    // The step rises on the first visit unless motion is reduced.
    val reduce = LocalReduceMotion.current
    var raised by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { raised = true }
    val height by animateDpAsState(if (raised || reduce) target else 0.dp, tween(500, delayMillis = 100), label = "step")

    Column(
        modifier.clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button) { onPlayer(entry.key) }
            .semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(Modifier.border(3.dp, medal, CircleShape).padding(3.dp)) { PlayerAvatar(size = avatar) }
        Text(
            participant.player.name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        TeamBadge(if (entry.key.home) detail.match.home else detail.match.away, size = 22.dp)
        detail.ratings[entry.key]?.let { RatingPill(it) }
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp).height(height)
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                .background(medal.copy(alpha = 0.22f)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // The position is written out, so it never depends on the medal color.
            Text("${place + 1}º · ${(share * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = medal)
        }
    }
}
