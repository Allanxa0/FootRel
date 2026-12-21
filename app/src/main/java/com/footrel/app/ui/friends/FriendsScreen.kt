package com.footrel.app.ui.friends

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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import com.footrel.app.R
import com.footrel.app.ui.components.AuthTextField
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.components.PrimaryButton
import com.footrel.app.ui.components.SectionScreen
import com.footrel.app.ui.home.MenuRow

/**
 * Friends UI. Backend: send requests by user ID and create personal invite links
 * that add the sender as a friend when opened.
 */
@Composable
fun FriendsScreen(signedIn: Boolean, onBack: () -> Unit) {
    var adding by rememberSaveable { mutableStateOf(false) }
    var id by rememberSaveable { mutableStateOf("") }
    var sent by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val invite = stringResource(R.string.invite_text)

    SectionScreen(stringResource(R.string.friends_title), onBack) {
        GlassCard(Modifier.fillMaxWidth()) {
            Column {
                MenuRow(Icons.Filled.Add, R.string.friends_add) { adding = !adding }
                MenuRow(Icons.Filled.Share, R.string.friends_share) {
                    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, invite)
                    context.startActivity(Intent.createChooser(send, null))
                }
            }
        }
        AnimatedVisibility(adding) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (signedIn) {
                    AuthTextField(id, { id = it; sent = false }, stringResource(R.string.friends_id))
                    PrimaryButton(stringResource(R.string.friends_send), { sent = id.isNotBlank() })
                    if (sent) Text(stringResource(R.string.friends_unavailable))
                } else {
                    Text(stringResource(R.string.friends_guest))
                }
            }
        }
        Text(stringResource(R.string.friends_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
