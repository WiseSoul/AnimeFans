package com.example.animefans.presentation.home

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.animefans.R
import com.example.animefans.domain.model.HomeSection
import com.example.animefans.navigation.actions.NavigateToAnimeDetailsNavigationAction
import com.example.animefans.navigation.actions.NavigationAction
import com.example.animefans.presentation.common.AnimeFansTestTags
import com.example.animefans.presentation.common.previewHomeSections
import com.example.animefans.presentation.components.AnimeFansNotificationIcon
import com.example.animefans.presentation.components.AnimeListRow
import com.example.animefans.presentation.components.AnimePosterCard
import com.example.animefans.presentation.components.SectionHeaderRow
import com.example.animefans.ui.theme.AnimeFansTheme
import com.example.animefans.ui.theme.BottomShadow
import com.example.animefans.ui.theme.Ink
import com.example.animefans.ui.theme.PanelBg
import com.example.animefans.ui.theme.Paper
import com.example.animefans.ui.theme.dimensionTextUnitResource
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun HomeScreen(
    onNavigationEvent: (NavigationAction) -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is HomeEvent.NavigateToDetails -> {
                    onNavigationEvent(NavigateToAnimeDetailsNavigationAction(event.animeId))
                }
                is HomeEvent.ShowSnackbar -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    HomeContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onRetry = viewModel::refresh,
        onAnimeClicked = viewModel::onAnimeClicked,
        onUnavailableFeatureClicked = viewModel::onUnavailableFeatureClicked
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    uiState: HomeUiState,
    snackbarHostState: SnackbarHostState,
    onRetry: () -> Unit,
    onAnimeClicked: (Int) -> Unit,
    onUnavailableFeatureClicked: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(dimensionResource(R.dimen.home_side_panel_width))
                .background(PanelBg)
        )

        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.home_title),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Black,
                            letterSpacing = dimensionTextUnitResource(R.dimen.home_title_letter_spacing)
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onUnavailableFeatureClicked,
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.home_top_bar_icon_padding))
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.figma_menu_icon),
                                contentDescription = stringResource(R.string.menu_description),
                                tint = Ink
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onUnavailableFeatureClicked,
                            modifier = Modifier.padding(end = dimensionResource(R.dimen.home_top_bar_icon_padding))
                        ) {
                            AnimeFansNotificationIcon(
                                hasNotification = true,
                                contentDescription = stringResource(R.string.notifications_description)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            },
            bottomBar = {
                val clearInteraction = remember { MutableInteractionSource() }
                val itemColors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)

                NavigationBar(
                    containerColor = Paper,
                    tonalElevation = dimensionResource(R.dimen.elevation_none),
                    modifier = Modifier.shadow(
                        elevation = dimensionResource(R.dimen.home_nav_shadow_elevation),
                        ambientColor = BottomShadow,
                        spotColor = BottomShadow
                    )
                ) {
                    NavigationBarItem(
                        selected = true,
                        onClick = {},
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.figma_home_icon),
                                contentDescription = stringResource(R.string.nav_home),
                                tint = Color.Unspecified
                            )
                        },
                        interactionSource = clearInteraction,
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = false,
                        enabled = false,
                        onClick = onUnavailableFeatureClicked,
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.figma_ticket_icon),
                                contentDescription = stringResource(R.string.nav_saved)
                            )
                        },
                        interactionSource = clearInteraction,
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = false,
                        enabled = false,
                        onClick = onUnavailableFeatureClicked,
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.figma_bookmark_icon),
                                contentDescription = stringResource(R.string.nav_profile)
                            )
                        },
                        interactionSource = clearInteraction,
                        colors = itemColors
                    )
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = Color.Transparent
        ) { innerPadding ->
            Crossfade(
                targetState = uiState,
                label = "home-screen-state",
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
            ) { state ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(Color.Transparent)
                ) {
                    when (state) {
                        HomeUiState.Loading -> LoadingContent()
                        HomeUiState.Empty -> EmptyContent()
                        is HomeUiState.Error -> ErrorContent(state.message, onRetry)
                        is HomeUiState.Success -> HomeSectionsContent(
                            sections = state.sections,
                            onAnimeClicked = onAnimeClicked,
                            onSeeMoreClicked = onUnavailableFeatureClicked
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(modifier = Modifier.fillMaxSize().testTag(AnimeFansTestTags.HOME_LOADING)) {
        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
    }
}

@Composable
private fun EmptyContent() {
    Box(modifier = Modifier.fillMaxSize().testTag(AnimeFansTestTags.HOME_EMPTY)) {
        Text(
            text = stringResource(R.string.no_anime_found),
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag(AnimeFansTestTags.HOME_ERROR),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.error_message, message),
            color = MaterialTheme.colorScheme.error
        )
        Button(onClick = onRetry) {
            Text(text = stringResource(R.string.retry))
        }
    }
}

@Composable
private fun HomeSectionsContent(
    sections: List<HomeSection>,
    onAnimeClicked: (Int) -> Unit,
    onSeeMoreClicked: () -> Unit
) {
    val nowShowing = sections.find { it.type == HomeSection.SectionType.NOW_SHOWING }
    val popular = sections.find { it.type == HomeSection.SectionType.POPULAR }
    val horizontalPadding = dimensionResource(R.dimen.home_section_horizontal_padding)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag(AnimeFansTestTags.HOME_CONTENT)
    ) {
        nowShowing?.let { section ->
            item {
                SectionHeaderRow(
                    title = stringResource(R.string.section_now_showing),
                    onSeeMoreClick = onSeeMoreClicked,
                    modifier = Modifier
                        .padding(
                            top = dimensionResource(R.dimen.home_section_top_padding),
                            start = horizontalPadding,
                            end = horizontalPadding
                        )
                        .testTag(AnimeFansTestTags.HOME_NOW_SHOWING)
                )

                LazyRow(
                    contentPadding = PaddingValues(
                        horizontal = horizontalPadding,
                        vertical = dimensionResource(R.dimen.spacing_xlarge)
                    ),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_large)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Transparent)
                ) {
                    items(section.animes, key = { it.id }) { anime ->
                        AnimePosterCard(
                            anime = anime,
                            onClick = { onAnimeClicked(anime.id) }
                        )
                    }
                }

                Spacer(
                    modifier = Modifier
                        .height(dimensionResource(R.dimen.spacing_medium))
                        .background(Color.Transparent)
                )
            }
        }

        popular?.let { section ->
            item {
                SectionHeaderRow(
                    title = stringResource(R.string.section_popular),
                    onSeeMoreClick = onSeeMoreClicked,
                    modifier = Modifier
                        .padding(
                            bottom = dimensionResource(R.dimen.home_section_top_padding),
                            start = horizontalPadding,
                            end = horizontalPadding
                        )
                        .testTag(AnimeFansTestTags.HOME_POPULAR)
                )
            }

            itemsIndexed(section.animes, key = { _, anime -> anime.id }) { _, anime ->
                AnimeListRow(
                    anime = anime,
                    onClick = { onAnimeClicked(anime.id) },
                    modifier = Modifier
                        .padding(horizontal = horizontalPadding)
                        .background(Color.Transparent)
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_large)))
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun HomeScreenLoadingPreview() {
    AnimeFansTheme {
        HomeContent(
            uiState = HomeUiState.Loading,
            snackbarHostState = remember { SnackbarHostState() },
            onRetry = {},
            onAnimeClicked = {},
            onUnavailableFeatureClicked = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun HomeScreenErrorPreview() {
    AnimeFansTheme {
        HomeContent(
            uiState = HomeUiState.Error("Please try again later"),
            snackbarHostState = remember { SnackbarHostState() },
            onRetry = {},
            onAnimeClicked = {},
            onUnavailableFeatureClicked = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun HomeScreenSuccessPreview() {
    AnimeFansTheme {
        HomeContent(
            uiState = HomeUiState.Success(previewHomeSections()),
            snackbarHostState = remember { SnackbarHostState() },
            onRetry = {},
            onAnimeClicked = {},
            onUnavailableFeatureClicked = {}
        )
    }
}
