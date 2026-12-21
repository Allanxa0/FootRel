package com.footrel.app.ui.games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.components.SectionScreen

/** Entry point for football minigames; the games themselves are not built yet. */
@Composable
fun GamesScreen(onBack: () -> Unit) {
    SectionScreen(stringResource(R.string.games_title), onBack) {
        listOf(R.string.game_player, R.string.game_penalties, R.string.game_trivia).forEach { name ->
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(name), style = MaterialTheme.typography.titleLarge)
                    Text(stringResource(R.string.soon), color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
