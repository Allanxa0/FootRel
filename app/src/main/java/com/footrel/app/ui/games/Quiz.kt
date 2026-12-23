package com.footrel.app.ui.games

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.components.PrimaryButton
import com.footrel.app.ui.components.SecondaryButton
import com.footrel.app.ui.components.appear
import com.footrel.app.ui.theme.CardRed
import com.footrel.app.ui.theme.GlassBorder
import com.footrel.app.ui.theme.GlassFill

/**
 * One answer of a quiz. Once [answered], the right one gets a check and a wrong pick a cross,
 * so the result never depends on color alone.
 */
@Composable
internal fun AnswerOption(text: String, answered: Boolean, right: Boolean, picked: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val border by animateColorAsState(
        when {
            answered && right -> colors.primary
            answered && picked -> CardRed
            else -> GlassBorder
        },
        label = "answerBorder",
    )
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(shape).background(GlassFill)
            .border(2.dp, border, shape)
            .clickable(enabled = !answered, role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        if (answered && right) {
            Icon(Icons.Filled.Check, stringResource(R.string.answer_right), tint = colors.primary)
        } else if (answered && picked) {
            Icon(Icons.Filled.Close, stringResource(R.string.answer_wrong), tint = CardRed)
        }
    }
}

/** Final score with the option to play again. */
@Composable
internal fun GameOver(title: String, points: Int, onRestart: () -> Unit, onExit: () -> Unit) {
    GlassCard(Modifier.fillMaxWidth().appear()) {
        Text(
            "$title\n" + stringResource(R.string.games_earned, points),
            Modifier.fillMaxWidth().padding(28.dp),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
    PrimaryButton(stringResource(R.string.games_again), onRestart)
    SecondaryButton(stringResource(R.string.games_more), onExit)
}
