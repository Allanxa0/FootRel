package com.footrel.app.ui.detail

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.data.EventType
import com.footrel.app.ui.theme.CardRed
import com.footrel.app.ui.theme.CardYellow

@get:StringRes
private val EventType.label: Int
    get() = when (this) {
        EventType.Goal -> R.string.event_goal
        EventType.Yellow -> R.string.event_yellow
        EventType.Red -> R.string.event_red
        EventType.Substitution -> R.string.event_substitution
    }

/** Vector icon for a match event. [ballTint] lets the goal icon follow the surface it sits on. */
@Composable
fun EventIcon(
    type: EventType,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    ballTint: Color = MaterialTheme.colorScheme.onSurface,
) {
    val (icon, tint) = when (type) {
        EventType.Goal -> R.drawable.ic_ball to ballTint
        EventType.Yellow -> R.drawable.ic_card to CardYellow
        EventType.Red -> R.drawable.ic_card to CardRed
        // The swap arrows carry their own green and red.
        EventType.Substitution -> R.drawable.ic_swap to Color.Unspecified
    }
    Icon(painterResource(icon), stringResource(type.label), modifier.size(size), tint)
}
