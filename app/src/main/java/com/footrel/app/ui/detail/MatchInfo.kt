package com.footrel.app.ui.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.footrel.app.ui.components.SecondaryButton
import java.time.ZoneId
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.footrel.app.R
import com.footrel.app.data.Match
import com.footrel.app.data.MatchStatus
import com.footrel.app.ui.components.GlassCard
import com.footrel.app.ui.components.appear
import com.footrel.app.ui.theme.GlassFill
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit
import com.footrel.app.ui.components.appLocale

private const val MatchMillis = 2 * 60 * 60 * 1000L
private val HourFormat = DateTimeFormatter.ofPattern("HH:mm")

/** Match facts as one card each. Backend: stadium and referee come with the match detail. */
@Composable
fun MatchInfo(match: Match) {
    val pending = stringResource(R.string.info_pending)
    val locale = appLocale()
    val dayFormat = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        InfoRow(
            Icons.Filled.Star,
            stringResource(R.string.info_competition),
            match.league?.displayName ?: stringResource(R.string.info_national),
            Modifier.appear(),
        )
        InfoRow(
            Icons.Filled.DateRange,
            stringResource(R.string.info_date),
            match.kickoff.format(dayFormat).replaceFirstChar { it.titlecase(locale) },
            Modifier.appear(1),
        )
        val days = ChronoUnit.DAYS.between(LocalDate.now(), match.kickoff.toLocalDate()).toInt()
        val countdown = when {
            match.status !is MatchStatus.Upcoming -> null
            days <= 0 -> stringResource(R.string.info_today)
            else -> pluralStringResource(R.plurals.info_days_left, days, days)
        }
        InfoRow(
            Icons.Filled.Info,
            stringResource(R.string.info_kickoff),
            listOfNotNull(match.kickoff.format(HourFormat), countdown).joinToString(" · "),
            Modifier.appear(2),
        )
        InfoRow(Icons.Filled.LocationOn, stringResource(R.string.info_stadium), pending, Modifier.appear(3))
        InfoRow(Icons.Filled.Person, stringResource(R.string.info_referee), pending, Modifier.appear(4))
        if (match.status == MatchStatus.Upcoming) CalendarButton(match)
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String, modifier: Modifier) {
    GlassCard(modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(14.dp).semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(Modifier.size(44.dp).background(GlassFill, CircleShape), Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Column {
                Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/** Uses the device calendar for the reminder, so no notification permission or server is needed. */
@Composable
private fun CalendarButton(match: Match) {
    val context = LocalContext.current
    var failed by remember { mutableStateOf(false) }
    val title = "${match.home.name} vs ${match.away.name}"
    SecondaryButton(stringResource(R.string.info_add_calendar), {
        val start = match.kickoff.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val intent = Intent(Intent.ACTION_INSERT)
            .setData(CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, start)
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, start + MatchMillis)
            .putExtra(CalendarContract.Events.TITLE, title)
        failed = try {
            context.startActivity(intent)
            false
        } catch (e: ActivityNotFoundException) {
            true
        }
    })
    if (failed) Text(stringResource(R.string.info_no_calendar), color = MaterialTheme.colorScheme.error)
}
