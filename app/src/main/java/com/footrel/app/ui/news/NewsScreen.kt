package com.footrel.app.ui.news

import androidx.annotation.StringRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.R
import com.footrel.app.data.NewsCategory
import com.footrel.app.data.NewsItem
import com.footrel.app.ui.components.*
import com.footrel.app.ui.theme.BrandEnd
import com.footrel.app.ui.theme.BrandStart
import com.footrel.app.ui.theme.GreenDeep
import com.footrel.app.ui.theme.Ink
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DateFormat = DateTimeFormatter.ofPattern("d MMM · HH:mm", Locale.forLanguageTag("es"))

@get:StringRes
private val NewsCategory.label: Int
    get() = when (this) {
        NewsCategory.Leagues -> R.string.news_leagues
        NewsCategory.Transfers -> R.string.news_transfers
        NewsCategory.NationalTeams -> R.string.follow_nations
    }

/** Visual only for now: the stories are placeholders. */
@Composable
fun NewsScreen(viewModel: NewsViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SectionScreen(stringResource(R.string.news_title), onBack) {
        Text(stringResource(R.string.news_sample), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
            (listOf<NewsCategory?>(null) + NewsCategory.entries).forEach { category ->
                FilterChip(
                    selected = state.category == category,
                    onClick = { viewModel.onCategory(category) },
                    label = {
                        Text(stringResource(category?.label ?: R.string.news_all), Modifier.padding(vertical = 12.dp))
                    },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
        }
        when (val content = state.content) {
            NewsContent.Loading -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            NewsContent.Empty -> Text(stringResource(R.string.news_empty))
            NewsContent.Error -> {
                Text(stringResource(R.string.news_error), color = MaterialTheme.colorScheme.error)
                SecondaryButton(stringResource(R.string.action_retry), viewModel::load)
            }
            // The first story gets the large art; key() restarts the entrance when the filter changes.
            is NewsContent.Success -> content.items.forEachIndexed { i, item ->
                key(item.id) { NewsCard(item, featured = i == 0, modifier = Modifier.appear(i)) }
            }
        }
    }
}

/** Tapping expands the summary. Backend: open the full article instead. */
@Composable
private fun NewsCard(item: NewsItem, featured: Boolean, modifier: Modifier) {
    var open by rememberSaveable(item.id) { mutableStateOf(false) }
    GlassCard(modifier.fillMaxWidth()) {
        Column(
            Modifier.clickable(
                onClickLabel = stringResource(if (open) R.string.news_collapse else R.string.news_expand),
                role = Role.Button,
            ) { open = !open }.animateContentSize(),
        ) {
            if (featured) NewsArt(Modifier.fillMaxWidth().height(150.dp))
            Row(Modifier.padding(16.dp), Arrangement.spacedBy(14.dp)) {
                if (!featured) NewsArt(Modifier.size(72.dp).clip(GlassCardShape))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "${stringResource(item.category.label)} · ${item.publishedAt.format(DateFormat)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (featured || open) {
                        Text(item.summary, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

/** Stand-in for the story's photo. */
@Composable
private fun NewsArt(modifier: Modifier) {
    Box(modifier.background(Brush.linearGradient(listOf(GreenDeep, BrandEnd, BrandStart))), Alignment.Center) {
        Icon(painterResource(R.drawable.ic_ball), contentDescription = null, tint = Ink, modifier = Modifier.size(40.dp))
    }
}
