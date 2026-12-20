package com.footrel.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.ui.theme.Lime

/** The FOOTREL logo over a soft lime glow. The layout box is twice the logo size. */
@Composable
fun BrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
) {
    Box(
        modifier = modifier
            .size(size * 2)
            .drawBehind {
                drawCircle(Brush.radialGradient(listOf(Lime.copy(alpha = 0.26f), Color.Transparent)))
            },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.logo),
            contentDescription = stringResource(R.string.logo_description),
            modifier = Modifier.size(size),
        )
    }
}
