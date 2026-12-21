package com.footrel.app.ui.home

import androidx.compose.ui.res.stringResource
import com.footrel.app.R
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.footrel.app.data.League
import com.footrel.app.ui.theme.BrandEnd
import com.footrel.app.ui.theme.BrandStart
import com.footrel.app.ui.theme.GlassBorder
import com.footrel.app.ui.theme.GlassFill

@Composable
fun LeagueChips(
    selected: League?,
    onSelect: (League?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "following") {
            LeagueChip("★", stringResource(R.string.chip_following), selected == null) { onSelect(null) }
        }
        items(League.entries, key = { it.name }) { league ->
            LeagueChip(league.abbreviation, league.displayName, league == selected) { onSelect(league) }
        }
    }
}

/** Soft pill with a round badge. The brand gradient fades in when the chip is selected. */
@Composable
private fun LeagueChip(
    abbreviation: String,
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val fill by animateFloatAsState(if (selected) 1f else 0f, label = "chipFill")
    val content by animateColorAsState(if (selected) colors.onPrimary else colors.onSurface, label = "chipContent")
    val badge = lerp(Color.White.copy(alpha = 0.10f), colors.onPrimary.copy(alpha = 0.14f), fill)
    val shape = CircleShape

    Row(
        modifier = Modifier
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(GlassFill)
            .drawBehind {
                drawRect(Brush.horizontalGradient(listOf(BrandStart, BrandEnd)), alpha = fill)
            }
            .border(1.dp, lerp(GlassBorder, Color.Transparent, fill), shape)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(start = 8.dp, end = 20.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(badge),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = abbreviation,
                color = content,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium,
            color = content,
            maxLines = 1,
        )
    }
}
