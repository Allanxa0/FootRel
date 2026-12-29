package com.footrel.app.ui.home

import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.foundation.clickable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import com.footrel.app.ui.components.GlassCardShape
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.footrel.app.R
import com.footrel.app.data.League
import com.footrel.app.ui.components.GlassIconButton
import com.footrel.app.ui.components.AutoRefresh
import com.footrel.app.ui.components.UserAvatar
import java.time.LocalTime
import com.footrel.app.ui.components.ScreenBackground
import com.footrel.app.ui.components.SecondaryButton
import com.footrel.app.ui.components.appear
import com.footrel.app.ui.theme.GlassBorder

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    user: String?,
    displayName: String,
    avatarColor: Int,
    onTable: (League) -> Unit,
    onFavorites: () -> Unit,
    onExit: () -> Unit,
    onStar: (String) -> Unit,
    onGames: () -> Unit,
    onFriends: () -> Unit,
    onMatch: (String) -> Unit,
    onNews: () -> Unit,
    onProfile: () -> Unit,
    onSearch: () -> Unit,
    onViewAll: () -> Unit,
    onSettings: () -> Unit,
    onNotifications: () -> Unit,
    onHelp: () -> Unit,
) {
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    AutoRefresh(viewModel::refresh)

    if (menuOpen) {
        UserMenu(
            user, { menuOpen = false }, onProfile, onFavorites,
            onNotifications, onSettings, onHelp, onExit, onFriends,
        )
    }

    ScreenBackground {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            HomeFeed(
                state = state,
                onLeagueSelected = viewModel::onLeagueSelected,
                onRetry = viewModel::retry,
                onSearch = onSearch,
                onViewAll = onViewAll,
                onStar = onStar,
                onFriends = onFriends,
                onMatch = onMatch,
                user = user,
                displayName = displayName,
                avatarColor = avatarColor,
                onTable = onTable,
                onUserClick = { menuOpen = true },
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize().statusBarsPadding(),
            )
        }
        HomeNavBar(
            selected = HomeTab.Home,
            onSelect = {
                when (it) {
                    HomeTab.Home -> Unit
                    HomeTab.Favorites -> onFavorites()
                    HomeTab.Games -> onGames()
                    HomeTab.News -> onNews()
                    HomeTab.Settings -> onSettings()
                }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 12.dp),
        )
    }
}

@Composable
private fun HomeFeed(
    state: HomeState,
    onLeagueSelected: (League?) -> Unit,
    onRetry: () -> Unit,
    onSearch: () -> Unit,
    onViewAll: () -> Unit,
    onStar: (String) -> Unit,
    onFriends: () -> Unit,
    onMatch: (String) -> Unit,
    user: String?,
    displayName: String,
    avatarColor: Int,
    onTable: (League) -> Unit,
    onUserClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sidePadding = Modifier.padding(horizontal = 20.dp)
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            top = 12.dp,
            bottom = 128.dp, // Leaves room for the floating navigation bar.
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item { HomeHeader(user, displayName, avatarColor, onUserClick, onFriends, onSearch, modifier = sidePadding) }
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
                        onAction = onViewAll,
                        modifier = sidePadding,
                    )
                }
                item {
                    // Keyed by league so a new league starts on its first featured match.
                    key(state.league) {
                        FeaturedPager(content, state.starred, onStar, onMatch, modifier = sidePadding.appear())
                    }
                }
                listOf(
                    R.string.section_mine to content.mine,
                    R.string.section_more to content.others,
                ).forEach { (title, matches) ->
                    if (matches.isNotEmpty()) {
                        item(key = title) {
                            val league = state.league?.takeIf { title != R.string.section_mine }
                            SectionHeader(
                                title = league?.displayName ?: stringResource(title),
                                modifier = sidePadding,
                                actionLabel = league?.let { stringResource(R.string.home_table) },
                                onAction = { league?.let(onTable) },
                            )
                        }
                        items(matches, key = { it.id }) { match ->
                            MatchCard(
                                match,
                                starred = match.id in state.starred,
                                onStar = { onStar(match.id) },
                                onClick = { onMatch(match.id) },
                                modifier = Modifier.animateItem().then(sidePadding).appear(1),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(
    user: String?,
    displayName: String,
    avatarColor: Int,
    onUserClick: () -> Unit,
    onFriends: () -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = displayName.ifBlank { user } ?: stringResource(R.string.home_guest)
    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> R.string.greeting_morning
        in 12..18 -> R.string.greeting_afternoon
        else -> R.string.greeting_evening
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.weight(1f).clip(GlassCardShape)
                .clickable(onClickLabel = stringResource(R.string.menu_open), role = Role.Button, onClick = onUserClick),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Guests get the same disc with a neutral initial.
            UserAvatar(name, size = 52.dp, color = avatarColor)
            Column {
                Text(
                    text = stringResource(greeting),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
        }
        GlassIconButton(
            icon = ImageVector.vectorResource(R.drawable.ic_friends),
            contentDescription = stringResource(R.string.friends_title),
            onClick = onFriends,
        )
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
private fun FeaturedPager(
    content: HomeContent.Success,
    starred: Set<String>,
    onStar: (String) -> Unit,
    onMatch: (String) -> Unit,
    modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = { content.featured.size })
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            val match = content.featured[page]
            FeaturedMatchCard(match, match.id in starred, { onStar(match.id) }, { onMatch(match.id) })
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
