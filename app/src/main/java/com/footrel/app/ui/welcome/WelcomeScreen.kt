package com.footrel.app.ui.welcome

import com.footrel.app.ui.components.SubtleLink
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.ui.components.BrandLogo
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.components.PrimaryButton
import com.footrel.app.ui.components.ScreenBackground
import com.footrel.app.ui.components.SecondaryButton

@Composable
fun WelcomeScreen(
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onGuest: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    ScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // The brand block takes the free space above the card and stays centered in it.
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    BrandLogo(size = 112.dp)
                    Text(
                        text = stringResource(R.string.brand_wordmark),
                        style = MaterialTheme.typography.displaySmall,
                    )
                }
            }
            GlassCard(modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.welcome_headline),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = stringResource(R.string.welcome_tagline),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Start,
                    )
                    Spacer(Modifier.height(8.dp))
                    PrimaryButton(text = stringResource(R.string.action_register), onClick = onRegister)
                    SecondaryButton(text = stringResource(R.string.action_login), onClick = onLogin)
                    SubtleLink(text = stringResource(R.string.action_guest), onClick = onGuest)
                }
            }
        }
    }
}
