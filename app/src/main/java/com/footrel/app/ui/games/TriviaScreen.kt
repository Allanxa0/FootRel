package com.footrel.app.ui.games

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.R
import com.footrel.app.ui.components.PrimaryButton
import com.footrel.app.ui.components.SectionScreen
import com.footrel.app.ui.components.appLocale

@Composable
fun TriviaScreen(viewModel: TriviaViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val language = appLocale().language
    SectionScreen(stringResource(R.string.game_trivia), onBack) {
        if (state.finished) {
            val title = stringResource(R.string.trivia_result, state.correct, state.rounds.size)
            GameOver(title, state.points, viewModel::restart, onBack)
            return@SectionScreen
        }
        val progress by animateFloatAsState((state.index + 1f) / state.rounds.size, label = "progress")
        Text(stringResource(R.string.games_round, state.index + 1, state.rounds.size))
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        AnimatedContent(
            targetState = state.index,
            transitionSpec = { (fadeIn() + slideInHorizontally { it / 6 }) togetherWith fadeOut() },
            label = "question",
        ) { index ->
            val round = state.rounds[index]
            // The outgoing question keeps no selection while it fades away.
            val picked = state.picked.takeIf { index == state.index }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(round.question.text.get(language), style = MaterialTheme.typography.titleLarge)
                round.order.forEach { option ->
                    AnswerOption(
                        text = round.question.options[option].get(language),
                        answered = picked != null,
                        right = option == 0,
                        picked = picked == option,
                    ) { viewModel.answer(option) }
                }
            }
        }
        if (state.picked != null) {
            val last = state.index == state.rounds.lastIndex
            PrimaryButton(stringResource(if (last) R.string.games_finish else R.string.games_next), viewModel::next)
        }
    }
}
