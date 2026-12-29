package com.footrel.app.ui.home

import kotlinx.coroutines.launch
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.ui.components.GlassCard

/** Account menu as a bottom sheet, within thumb reach. Guests get a sign-in entry instead of account ones. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserMenu(
    user: String?,
    onDismiss: () -> Unit,
    onProfile: () -> Unit,
    onFavorites: () -> Unit,
    onNotifications: () -> Unit,
    onSettings: () -> Unit,
    onHelp: () -> Unit,
    onExit: () -> Unit,
    onFriends: () -> Unit,
) {
    val sheet = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    fun pick(action: () -> Unit) {
        // Let the sheet slide out before leaving.
        scope.launch { sheet.hide() }.invokeOnCompletion {
            onDismiss()
            action()
        }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(user ?: stringResource(R.string.home_guest), style = MaterialTheme.typography.titleLarge)
            GlassCard(Modifier.fillMaxWidth()) {
                Column {
                    if (user != null) {
                        MenuRow(Icons.Filled.Person, R.string.menu_profile) { pick(onProfile) }
                        MenuRow(Icons.Filled.Star, R.string.follow_title) { pick(onFavorites) }
                        MenuRow(Icons.Filled.Notifications, R.string.menu_notifications) { pick(onNotifications) }
                    } else {
                        MenuRow(Icons.Filled.Star, R.string.follow_title) { pick(onFavorites) }
                    }
                    MenuRow(Icons.Filled.Person, R.string.friends_title) { pick(onFriends) }
                    MenuRow(Icons.Filled.Settings, R.string.menu_settings) { pick(onSettings) }
                    MenuRow(Icons.Filled.Info, R.string.menu_help) { pick(onHelp) }
                }
            }
            GlassCard(Modifier.fillMaxWidth()) {
                val label = if (user == null) R.string.action_login else R.string.menu_logout
                MenuRow(Icons.AutoMirrored.Filled.ExitToApp, label) { pick(onExit) }
            }
        }
    }
}

@Composable
private fun MenuRow(icon: ImageVector, label: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(stringResource(label), style = MaterialTheme.typography.bodyLarge)
    }
}
