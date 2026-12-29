package com.footrel.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.footrel.app.ui.theme.BrandEnd
import com.footrel.app.ui.theme.BrandStart
import com.footrel.app.ui.theme.Ink

/** Avatar backgrounds the user can pick; the first one is the brand gradient. All are light. */
val AvatarColors: List<List<Color>> = listOf(
    listOf(BrandStart, BrandEnd),
    listOf(Color(0xFF8FD3E8), Color(0xFF4DA3FF)),
    listOf(Color(0xFFFFE27A), Color(0xFFFFA94D)),
    listOf(Color(0xFFEFA0C8), Color(0xFFB79CF2)),
    listOf(Color(0xFFF2F2F2), Color(0xFFB8C2B6)),
)

/**
 * Initial on a gradient, decorative because the name is always shown beside it.
 * Backend: load the account's photo here and keep the initial as the fallback.
 */
@Composable
fun UserAvatar(username: String, size: Dp, modifier: Modifier = Modifier, color: Int = 0) {
    Box(
        modifier = modifier.size(size)
            .background(Brush.linearGradient(AvatarColors.getOrElse(color) { AvatarColors[0] }), CircleShape)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(
            username.take(1).uppercase(),
            color = Ink,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.42f).sp,
        )
    }
}
