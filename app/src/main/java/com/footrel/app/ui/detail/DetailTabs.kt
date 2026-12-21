package com.footrel.app.ui.detail

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.footrel.app.R
import com.footrel.app.data.*
import com.footrel.app.ui.components.*
import com.footrel.app.ui.theme.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringArrayResource

@Composable
fun Events(events: List<MatchEvent>) {
    if (events.isEmpty()) Text(stringResource(R.string.not_started))
    events.asReversed().forEach { event ->
        GlassCard(Modifier.fillMaxWidth()) {
            Text(
                "${event.minute}'  ${event.type.mark}  ${event.player}",
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                textAlign = if (event.home) TextAlign.Start else TextAlign.End,
            )
        }
    }
}

@Composable
fun Stats(stats: List<Pair<Int, Int>>) {
    if (stats.isEmpty()) Text(stringResource(R.string.not_started))
    val names = stringArrayResource(R.array.stat_names)
    stats.forEachIndexed { i, (home, away) ->
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text("$home")
            Text(names[i])
            Text("$away")
        }
        LinearProgressIndicator(
            progress = { home.toFloat() / (home + away).coerceAtLeast(1) },
            modifier = Modifier.fillMaxWidth().height(8.dp),
        )
    }
}

@Composable
fun Comments(comments: List<String>, signedIn: Boolean, onSend: (String) -> Unit) {
    var draft by rememberSaveable { mutableStateOf("") }
    if (comments.isEmpty()) Text(stringResource(R.string.no_comments))
    comments.forEach { text ->
        GlassCard(Modifier.fillMaxWidth()) { Text(text, Modifier.padding(16.dp)) }
    }
    if (signedIn) {
        AuthTextField(draft, { draft = it.take(280) }, stringResource(R.string.comment_hint))
        PrimaryButton(stringResource(R.string.comment_send), {
            if (draft.isNotBlank()) {
                onSend(draft)
                draft = ""
            }
        })
    } else {
        Text(stringResource(R.string.comment_guest))
    }
}
