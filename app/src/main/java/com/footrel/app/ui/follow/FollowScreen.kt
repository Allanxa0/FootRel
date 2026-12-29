package com.footrel.app.ui.follow

import androidx.activity.compose.BackHandler
import com.footrel.app.ui.components.pressScale
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.R
import com.footrel.app.data.FollowSamples
import com.footrel.app.data.plain
import com.footrel.app.ui.components.AuthTextField
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.text.input.ImeAction
import com.footrel.app.ui.components.GlassCardShape
import com.footrel.app.ui.components.PrimaryButton
import com.footrel.app.ui.components.ScreenBackground
import com.footrel.app.ui.home.TeamBadge
import com.footrel.app.ui.theme.GlassBorder
import com.footrel.app.ui.theme.GlassFill

@Composable
fun FollowScreen(viewModel: FollowViewModel, onDone: () -> Unit) {
    val followed by viewModel.followed.collectAsStateWithLifecycle()
    var nations by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val catalog = if (nations) FollowSamples.nations else FollowSamples.clubs
    val visible = catalog.filter { query.trim().plain() in it.name.plain() }
    val colors = MaterialTheme.colorScheme
    // Back from the national teams step returns to clubs instead of leaving the flow.
    BackHandler(enabled = nations) { nations = false }

    ScreenBackground {
        Column(
            modifier = Modifier.align(Alignment.TopCenter).widthIn(max = 640.dp)
                .fillMaxSize().safeDrawingPadding().imePadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.follow_title), style = MaterialTheme.typography.headlineMedium)
            Text(
                stringResource(R.string.follow_step_hint, if (nations) 2 else 1) + " · " +
                    stringResource(R.string.follow_count, followed.size),
                color = colors.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(false to R.string.follow_clubs, true to R.string.follow_nations).forEach { (value, label) ->
                    val selected = nations == value
                    Text(
                        text = stringResource(label),
                        color = if (selected) colors.onPrimary else colors.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f).clip(GlassCardShape)
                            .background(if (selected) colors.primary else GlassFill)
                            .selectable(selected, role = Role.Tab) { nations = value }
                            .padding(vertical = 14.dp),
                    )
                }
            }
            AuthTextField(
                value = query,
                onValueChange = { query = it },
                label = stringResource(R.string.follow_search),
                imeAction = ImeAction.Done,
            )
            if (visible.isEmpty()) Text(stringResource(R.string.follow_no_results), color = colors.onSurfaceVariant)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(100.dp),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(visible, key = { it.code }) { team ->
                    val checked = team.code in followed
                    val source = remember { MutableInteractionSource() }
                    val border by animateColorAsState(if (checked) colors.primary else GlassBorder, label = "border")
                    val mark by animateColorAsState(if (checked) colors.primary else Color.Transparent, label = "mark")
                    Column(
                        modifier = Modifier.animateItem().pressScale(source).clip(GlassCardShape).background(GlassFill)
                            .border(if (checked) 2.dp else 1.dp, border, GlassCardShape)
                            .toggleable(checked, source, LocalIndication.current, role = Role.Checkbox) { viewModel.toggle(team.code) }
                            .fillMaxWidth().padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TeamBadge(team)
                        Text(team.name, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, minLines = 2)
                        // The check mark keeps selection readable without relying on color.
                        Icon(Icons.Filled.Check, null, tint = mark)
                    }
                }
            }
            // Clubs come first; Continue leads to the national teams, and only that step finishes.
            PrimaryButton(
                text = stringResource(R.string.action_done),
                onClick = { if (nations) onDone() else nations = true },
            )
        }
    }
}
