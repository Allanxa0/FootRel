package com.footrel.app.ui.detail

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.footrel.app.R
import com.footrel.app.data.*
import com.footrel.app.ui.components.*
import com.footrel.app.ui.theme.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke

// A lighter turf than the usual score apps, with alternating mowing stripes.
private val TurfLight = Color(0xFF45B86A)
private val TurfDark = Color(0xFF3AA95E)

@Composable
fun Pitch(lineup: Lineup, events: List<MatchEvent>) {
    val rows = listOf(1, 4, 3, 3).runningFold(0, Int::plus).zipWithNext()
    Column(
        modifier = Modifier.fillMaxWidth().height(500.dp).clip(GlassCardShape).drawBehind {
            val stripe = size.height / 8
            repeat(8) {
                drawRect(if (it % 2 == 0) TurfLight else TurfDark, Offset(0f, stripe * it), Size(size.width, stripe))
            }
            val line = Color.White.copy(alpha = 0.55f)
            val stroke = Stroke(1.5.dp.toPx())
            drawRect(line, Offset(size.width * 0.22f, 0f), Size(size.width * 0.56f, size.height * 0.16f), style = stroke)
            drawRect(line, Offset(size.width * 0.36f, 0f), Size(size.width * 0.28f, size.height * 0.06f), style = stroke)
            drawCircle(line, size.width * 0.16f, Offset(size.width / 2, size.height), style = stroke)
        },
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        rows.forEach { (from, to) ->
            Row(Modifier.fillMaxWidth()) {
                lineup.starters.subList(from, to).forEach { player ->
                    val marks = events.filter { it.player == player.name }.joinToString("") { it.type.mark }
                    PlayerSpot(player, marks, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PlayerSpot(player: Player, marks: String, modifier: Modifier) {
    val ink = MaterialTheme.colorScheme.background
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(marks, style = MaterialTheme.typography.labelSmall)
        Box(Modifier.size(44.dp).clip(CircleShape).background(ink), contentAlignment = Alignment.Center) {
            Text("${player.number}", color = Color.White, style = MaterialTheme.typography.titleMedium)
        }
        // A dark pill keeps names readable on the light turf.
        Text(
            player.name,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            modifier = Modifier.padding(top = 4.dp).clip(CircleShape).background(ink.copy(alpha = 0.7f))
                .padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}
