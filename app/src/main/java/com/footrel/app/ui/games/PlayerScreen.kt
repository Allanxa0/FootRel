package com.footrel.app.ui.games

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.R
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.components.PrimaryButton
import com.footrel.app.ui.components.SecondaryButton
import com.footrel.app.ui.components.SectionScreen
import com.footrel.app.ui.components.appLocale
import com.footrel.app.ui.components.appear

@Composable
fun PlayerScreen(viewModel: PlayerViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val language = appLocale().language
    SectionScreen(stringResource(R.string.game_player), onBack) {
        if (state.finished) {
            GameOver(stringResource(R.string.player_result), state.points, viewModel::restart, onBack)
            return@SectionScreen
        }
        val round = state.rounds[state.index]
        Text(stringResource(R.string.games_round, state.index + 1, state.rounds.size))
        GlassCard(Modifier.fillMaxWidth()) {
            Column(
                Modifier.fillMaxWidth().animateContentSize().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                round.riddle.clues.take(state.clues).forEachIndexed { i, clue ->
                    key(state.index, i) {
                        Text(
                            "${i + 1}. ${clue.get(language)}",
                            Modifier.appear(),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
                Text(stringResource(R.string.player_reward, state.reward), color = MaterialTheme.colorScheme.primary)
            }
        }
        if (state.picked == null && state.clues < round.riddle.clues.size) {
            SecondaryButton(stringResource(R.string.player_hint), viewModel::hint)
        }
        round.order.forEach { option ->
            AnswerOption(
                text = round.riddle.options[option],
                answered = state.picked != null,
                right = option == 0,
                picked = state.picked == option,
            ) { viewModel.guess(option) }
        }
        if (state.picked != null) {
            val last = state.index == state.rounds.lastIndex
            PrimaryButton(stringResource(if (last) R.string.games_finish else R.string.games_next), viewModel::next)
        }
    }
}
