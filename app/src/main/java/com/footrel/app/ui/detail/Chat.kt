package com.footrel.app.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.data.ChatMessage
import com.footrel.app.ui.components.UserAvatar
import com.footrel.app.ui.home.TeamBadge
import com.footrel.app.ui.theme.GlassBorder
import com.footrel.app.ui.theme.GlassFill
import java.time.format.DateTimeFormatter

private val TimeFormat = DateTimeFormatter.ofPattern("HH:mm")

// Light tints that keep contrast on the dark background; the name itself identifies the user.
private val NameColors = listOf(
    Color(0xFFB79CF2), Color(0xFF8FD3E8), Color(0xFFF2A0A0), Color(0xFF9BE3B0), Color(0xFFF0C987), Color(0xFFEFA0C8),
)

/** One chat line: picture, favorite team, then username, ID and time over the comment. */
@Composable
fun ChatRow(message: ChatMessage, modifier: Modifier = Modifier) {
    val author = message.author
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        UserAvatar(author.username, size = 36.dp)
        val team = author.favoriteTeam
        if (team != null) {
            TeamBadge(team, size = 28.dp)
        } else {
            Spacer(Modifier.size(28.dp))
        }
        Column(Modifier.weight(1f)) {
            val color = NameColors[author.id.hashCode().mod(NameColors.size)]
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold)) { append(author.username) }
                    withStyle(SpanStyle(color = muted)) { append("  ${author.id} · ${message.sentAt.format(TimeFormat)}") }
                },
                style = MaterialTheme.typography.labelMedium,
            )
            Text(message.text, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

/** Message box pinned under the chat. Guests can read but are asked to sign in to write. */
@Composable
fun ChatInput(state: ChatState, username: String?, onChange: (String) -> Unit, onSend: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        if (username == null) {
            Text(
                stringResource(R.string.chat_guest),
                modifier = Modifier.fillMaxWidth().background(GlassFill, CircleShape).padding(16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Column
        }
        if (state.failed) {
            Text(stringResource(R.string.chat_failed), color = MaterialTheme.colorScheme.error)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            UserAvatar(username, size = 40.dp)
            OutlinedTextField(
                value = state.draft,
                onValueChange = onChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text(stringResource(R.string.chat_hint)) },
                shape = CircleShape,
                maxLines = 3,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = GlassFill,
                    focusedContainerColor = GlassFill,
                    unfocusedBorderColor = GlassBorder,
                ),
            )
            FilledIconButton(
                onClick = onSend,
                enabled = state.draft.isNotBlank() && !state.sending,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, stringResource(R.string.chat_send))
            }
        }
    }
}
