package com.footrel.app.ui.detail

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.data.FormMatch
import com.footrel.app.data.MatchDetail
import com.footrel.app.data.Pick
import com.footrel.app.data.Poll
import com.footrel.app.data.Team
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.components.GuestPrompt
import com.footrel.app.ui.components.SecondaryButton
import com.footrel.app.ui.components.appear
import com.footrel.app.ui.home.TeamBadge
import com.footrel.app.ui.theme.CardRed
import com.footrel.app.ui.theme.GlassBorder
import com.footrel.app.ui.theme.GlassFill
import com.footrel.app.ui.theme.Ink
import com.footrel.app.ui.theme.Lime
import kotlin.math.roundToInt

/** "Who will win?" vote plus each side's latest results as a reference. */
@Composable
fun Predictions(
    detail: MatchDetail,
    state: PollState,
    signedIn: Boolean,
    onVote: (Pick) -> Unit,
    onRetry: () -> Unit,
    onSignIn: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionTitle(stringResource(R.string.predictions_title))
        GlassCard(Modifier.fillMaxWidth().appear()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (state) {
                    PollState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                    PollState.Error -> {
                        Text(stringResource(R.string.predictions_error), color = MaterialTheme.colorScheme.error)
                        SecondaryButton(stringResource(R.string.action_retry), onRetry)
                    }
                    is PollState.Success -> Vote(detail, state.poll, signedIn, onVote)
                }
            }
        }
        if (!signedIn) GuestPrompt(stringResource(R.string.predictions_guest), onSignIn)
        SectionTitle(stringResource(R.string.form_title))
        FormCard(detail.match.home, detail.homeForm, Modifier.appear(1))
        FormCard(detail.match.away, detail.awayForm, Modifier.appear(2))
    }
}

@Composable
internal fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}

@Composable
private fun Vote(detail: MatchDetail, poll: Poll, signedIn: Boolean, onVote: (Pick) -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text(stringResource(R.string.predictions_question), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.predictions_votes, poll.total), style = MaterialTheme.typography.bodySmall, color = muted)
    }
    // Results stay hidden until the user votes, so they do not sway the choice.
    val showResults = poll.mine != null
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), Arrangement.spacedBy(8.dp)) {
        Pick.entries.forEach { pick ->
            val team = when (pick) {
                Pick.Home -> detail.match.home
                Pick.Draw -> null
                Pick.Away -> detail.match.away
            }
            val share = if (poll.total == 0) 0f else poll.votes(pick).toFloat() / poll.total
            VoteOption(
                team = team,
                selected = poll.mine == pick,
                share = share.takeIf { showResults },
                enabled = signedIn,
                onClick = { onVote(pick) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
    if (signedIn) {
        Text(
            stringResource(if (poll.mine != null) R.string.predictions_change else R.string.predictions_hint),
            style = MaterialTheme.typography.bodySmall,
            color = muted,
        )
    }
}

/** A null [team] is the draw. A null [share] hides the result. */
@Composable
private fun VoteOption(
    team: Team?,
    selected: Boolean,
    share: Float?,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val shape = RoundedCornerShape(20.dp)
    val border by animateColorAsState(if (selected) Lime else GlassBorder, label = "voteBorder")
    val progress by animateFloatAsState(share ?: 0f, tween(600), label = "voteShare")
    Column(
        modifier = modifier.clip(shape).background(GlassFill).border(if (selected) 2.dp else 1.dp, border, shape)
            .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (team != null) {
            TeamBadge(team, size = 40.dp)
        } else {
            Box(Modifier.size(40.dp).border(1.dp, GlassBorder, CircleShape), Alignment.Center) {
                Text("=", style = MaterialTheme.typography.titleLarge)
            }
        }
        Text(
            team?.name ?: stringResource(R.string.predictions_draw),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (share != null) {
            Text("${(share * 100).roundToInt()}%", style = MaterialTheme.typography.titleMedium)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
                trackColor = GlassBorder,
                drawStopIndicator = {},
            )
        }
        if (selected) Icon(Icons.Filled.Check, null, tint = Lime)
    }
}

@Composable
internal fun FormCard(team: Team, form: List<FormMatch>, modifier: Modifier) {
    GlassCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TeamBadge(team, size = 24.dp)
                Text(team.name, style = MaterialTheme.typography.labelLarge)
            }
            if (form.isEmpty()) {
                Text(stringResource(R.string.form_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Row(Modifier.fillMaxWidth()) { form.forEach { FormResult(it, Modifier.weight(1f)) } }
            }
        }
    }
}

/** Opponent, score and a G/E/P letter, so the outcome reads without color. */
@Composable
private fun FormResult(result: FormMatch, modifier: Modifier) {
    val (letter, word, color) = when {
        result.goalsFor > result.goalsAgainst -> Triple(R.string.standings_won, R.string.form_win, Lime)
        result.goalsFor == result.goalsAgainst -> Triple(R.string.standings_drawn, R.string.form_draw, Color.LightGray)
        else -> Triple(R.string.standings_lost, R.string.form_loss, CardRed)
    }
    val description = stringResource(
        R.string.form_desc, stringResource(word), result.goalsFor, result.goalsAgainst, result.opponent.name,
    )
    Column(
        modifier.clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        TeamBadge(result.opponent, size = 32.dp)
        Box(Modifier.size(28.dp).background(color, RoundedCornerShape(8.dp)), Alignment.Center) {
            Text(stringResource(letter), color = Ink, fontWeight = FontWeight.ExtraBold)
        }
        Text("${result.goalsFor}-${result.goalsAgainst}", style = MaterialTheme.typography.bodySmall)
    }
}
