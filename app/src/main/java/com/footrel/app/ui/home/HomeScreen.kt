package com.footrel.app.ui.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.R
import com.footrel.app.data.League
import com.footrel.app.ui.components.GlassIconButton
import com.footrel.app.ui.components.ScreenBackground
import com.footrel.app.ui.components.SecondaryButton
import com.footrel.app.ui.theme.BrandEnd
import com.footrel.app.ui.theme.BrandStart
import com.footrel.app.ui.theme.GlassBorder
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(viewModel: HomeViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val soon = stringResource(R.string.home_soon)

    // Sections that do not exist yet answer with a message instead of doing nothing.
    fun onSoon() {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(soon)
        }
    }

    ScreenBackground {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            HomeFeed(
                state = state,
                onLeagueSelected = viewModel::onLeagueSelected,
                onRetry = viewModel::retry,
                onSoon = ::onSoon,
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
            )
        }
        HomeNavBar(
            selected = HomeTab.Home,
            onSelect = { if (it != HomeTab.Home) onSoon() },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 12.dp),
        )
        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 88.dp),
        )
    }
}

@Composable
private fun HomeFeed(
    state: HomeState,
    onLeagueSelected: (League) -> Unit,
    onRetry: () -> Unit,
    onSoon: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sidePadding = Modifier.padding(horizontal = 20.dp)
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 12.dp,
            bottom = 128.dp, // Leaves room for the floating navigation bar.
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item { HomeHeader(onSearch = onSoon, modifier = sidePadding) }
        item { LeagueChips(selected = state.league, onSelect = onLeagueSelected) }

        when (val content = state.content) {
            HomeContent.Loading -> item {
                CenteredBox { CircularProgressIndicator(color = MaterialTheme.colorScheme.primary) }
            }
            HomeContent.Empty -> item {
                CenteredBox {
                    Text(
                        text = stringResource(R.string.home_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            HomeContent.Error -> item {
                CenteredBox {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.home_error),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                        )
                        SecondaryButton(
                            text = stringResource(R.string.action_retry),
                            onClick = onRetry,
                            modifier = Modifier.widthIn(max = 220.dp),
                        )
                    }
                }
            }
            is HomeContent.Success -> {
                item {
                    SectionHeader(
                        title = stringResource(R.string.home_featured),
                        actionLabel = stringResource(R.string.action_view_all),
                        onAction = onSoon,
                        modifier = sidePadding,
                    )
                }
                item {
                    // Keyed by league so a new league starts on its first featured match.
                    key(state.league) {
                        FeaturedPager(content, modifier = sidePadding)
                    }
                }
                item { SectionHeader(title = state.league.displayName, modifier = sidePadding) }
                items(content.matches, key = { it.id }) { match ->
                    MatchCard(match, modifier = sidePadding)
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(onSearch: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(BrandStart, BrandEnd))),
            contentAlignment = Alignment.Center,
        ) {
            // Decorative placeholder until accounts have profile pictures.
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(28.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.home_greeting),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.home_guest),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        }
        GlassIconButton(
            icon = Icons.Filled.Search,
            contentDescription = stringResource(R.string.action_search),
            onClick = onSearch,
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (actionLabel != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun FeaturedPager(content: HomeContent.Success, modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = { content.featured.size })
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            FeaturedMatchCard(content.featured[page])
        }
        if (content.featured.size > 1) {
            Spacer(Modifier.height(12.dp))
            PagerDots(pagerState)
        }
    }
}

@Composable
private fun PagerDots(state: PagerState) {
    // Purely visual: the cards themselves are readable and swipeable by accessibility services.
    Row(
        modifier = Modifier.clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(state.pageCount) { index ->
            val selected = state.currentPage == index
            val width by animateDpAsState(if (selected) 28.dp else 8.dp, label = "dotWidth")
            Box(
                modifier = Modifier
                    .size(width = width, height = 8.dp)
                    .clip(CircleShape)
                    .background(if (selected) MaterialTheme.colorScheme.primary else GlassBorder),
            )
        }
    }
}

@Composable
private fun CenteredBox(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().height(220.dp).padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) { content() }
}
