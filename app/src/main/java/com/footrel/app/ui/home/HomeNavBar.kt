package com.footrel.app.ui.home

import androidx.compose.ui.res.vectorResource
import androidx.annotation.StringRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.ui.components.GlassStroke
import com.footrel.app.ui.theme.BrandEnd
import com.footrel.app.ui.theme.BrandStart

enum class HomeTab(val icon: ImageVector?, @StringRes val label: Int) {
    Home(Icons.Filled.Home, R.string.tab_home),
    Favorites(Icons.Filled.Star, R.string.tab_favorites),
    Games(null, R.string.tab_games),
    News(null, R.string.tab_news),
    Settings(Icons.Filled.Settings, R.string.tab_settings),
}

/** Floating pill: the selected tab expands with its label, the others stay as round icons. */
@Composable
fun HomeNavBar(
    selected: HomeTab,
    onSelect: (HomeTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .shadow(16.dp, CircleShape)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
            .animateContentSize()
            .border(GlassStroke, CircleShape)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HomeTab.entries.forEach { tab ->
            NavItem(tab = tab, selected = tab == selected, onClick = { onSelect(tab) })
        }
    }
}

@Composable
private fun NavItem(tab: HomeTab, selected: Boolean, onClick: () -> Unit) {
    val label = stringResource(tab.label)
    val colors = MaterialTheme.colorScheme
    // The gamepad and newspaper are not part of the core icon set, so they ship as drawables.
    val icon = tab.icon
        ?: ImageVector.vectorResource(if (tab == HomeTab.News) R.drawable.ic_news else R.drawable.ic_gamepad)
    if (selected) {
        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(BrandStart, BrandEnd)))
                .selectable(selected = true, role = Role.Tab, onClick = onClick)
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = colors.onPrimary)
        }
    } else {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .selectable(selected = false, role = Role.Tab, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = colors.onSurfaceVariant, modifier = Modifier.size(22.dp))
        }
    }
}
