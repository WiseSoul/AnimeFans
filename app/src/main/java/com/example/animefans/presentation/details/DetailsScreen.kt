package com.example.animefans.presentation.details

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.animefans.R
import com.example.animefans.domain.model.AnimeDetails
import com.example.animefans.navigation.actions.NavigateBackNavigationAction
import com.example.animefans.navigation.actions.NavigationAction
import com.example.animefans.presentation.common.AnimeFansTestTags
import com.example.animefans.presentation.common.previewAnimeDetails
import com.example.animefans.presentation.components.CastItem
import com.example.animefans.presentation.components.GenreChip
import com.example.animefans.presentation.components.MetadataItem
import com.example.animefans.presentation.components.ScoreRow
import com.example.animefans.presentation.components.SectionHeaderRow
import com.example.animefans.presentation.components.TrailerAction
import com.example.animefans.ui.theme.AnimeFansTheme
import com.example.animefans.ui.theme.HeadlineBlue
import com.example.animefans.ui.theme.Ink
import com.example.animefans.ui.theme.Paper
import com.example.animefans.ui.theme.dimensionTextUnitResource
import com.example.animefans.ui.theme.fractionResourceValue
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun DetailsScreen(
    animeId: Int,
    onNavigationEvent: (NavigationAction) -> Unit,
    viewModel: DetailsViewModel = koinViewModel(
        parameters = { parametersOf(animeId) }
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                DetailsEvent.NavigateBack -> onNavigationEvent(NavigateBackNavigationAction)
                is DetailsEvent.ShowSnackbar -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    DetailsContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onRetry = viewModel::reload,
        onBackClicked = viewModel::onBackClicked,
        onActionClicked = viewModel::onActionClicked
    )
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun DetailsContent(
    uiState: DetailsUiState,
    snackbarHostState: SnackbarHostState,
    onRetry: () -> Unit,
    onBackClicked: () -> Unit,
    onActionClicked: (Int) -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Paper
    ) {
        when (uiState) {
            DetailsUiState.Loading -> LoadingContent()
            is DetailsUiState.Error -> ErrorContent(uiState.message, onRetry)
            is DetailsUiState.Success -> DetailsBodyContent(
                anime = uiState.anime,
                onBackClicked = onBackClicked,
                onActionClicked = onActionClicked
            )
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
            .testTag(AnimeFansTestTags.DETAILS_LOADING)
    ) {
        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
            .testTag(AnimeFansTestTags.DETAILS_ERROR)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailsBodyContent(
    anime: AnimeDetails,
    onBackClicked: () -> Unit,
    onActionClicked: (Int) -> Unit
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
            .verticalScroll(scrollState)
            .testTag(AnimeFansTestTags.DETAILS_CONTENT)
    ) {
        BannerSection(
            bannerUrl = anime.bannerImageUrl,
            context = context,
            onBackClicked = onBackClicked,
            onActionClicked = onActionClicked
        )
        DetailsSheet(
            anime = anime,
            onActionClicked = onActionClicked
        )
    }
}

@Composable
private fun BannerSection(
    bannerUrl: String?,
    context: android.content.Context,
    onBackClicked: () -> Unit,
    onActionClicked: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.details_banner_height))
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(bannerUrl)
                .crossfade(true)
                .build(),
            contentDescription = stringResource(R.string.play_trailer_description),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = fractionResourceValue(R.fraction.alpha_banner_overlay_strong, fallback = 0.30f)),
                            Color.Transparent,
                            Color.Black.copy(alpha = fractionResourceValue(R.fraction.alpha_banner_overlay_soft, fallback = 0.10f))
                        )
                    )
                )
        )
        TrailerAction(
            onClick = { onActionClicked(R.string.play_trailer) },
            modifier = Modifier.align(Alignment.Center)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(
                    horizontal = dimensionResource(R.dimen.details_top_bar_horizontal_padding),
                    vertical = dimensionResource(R.dimen.details_top_bar_vertical_padding)
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClicked) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back_description),
                    tint = Paper
                )
            }
            IconButton(onClick = { onActionClicked(R.string.more_description) }) {
                Icon(
                    imageVector = Icons.Default.MoreHoriz,
                    contentDescription = stringResource(R.string.more_description),
                    tint = Paper
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailsSheet(
    anime: AnimeDetails,
    onActionClicked: (Int) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = -dimensionResource(R.dimen.details_info_card_offset)),
        shape = RoundedCornerShape(
            topStart = dimensionResource(R.dimen.details_info_card_corner_radius),
            topEnd = dimensionResource(R.dimen.details_info_card_corner_radius)
        ),
        color = Paper
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.details_content_padding))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = anime.title,
                        color = HeadlineBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = dimensionTextUnitResource(R.dimen.text_size_details_title),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = dimensionTextUnitResource(R.dimen.text_size_details_title),
                        letterSpacing = dimensionTextUnitResource(R.dimen.typography_body_large_letter_spacing)
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                    ScoreRow(
                        score = anime.averageScore ?: 0.0,
                        starSize = dimensionResource(R.dimen.home_duration_icon_size),
                        textStyle = MaterialTheme.typography.bodySmall
                    )
                }
                IconButton(
                    onClick = { onActionClicked(R.string.favorite_description) },
                    modifier = Modifier.offset(y = -dimensionResource(R.dimen.details_title_favorite_offset))
                ) {
                    Icon(
                        painter = painterResource(R.drawable.figma_bookmark_icon),
                        contentDescription = stringResource(R.string.favorite_description),
                        tint = Ink
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_large)))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
            ) {
                anime.genres.forEach { GenreChip(it.name) }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.details_content_padding)))
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.details_metadata_spacing))) {
                MetadataItem(stringResource(R.string.label_length), anime.durationString)
                MetadataItem(stringResource(R.string.label_origin), anime.originLabel)
                MetadataItem(stringResource(R.string.label_audience), anime.audienceLabel)
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.details_content_padding)))
            SectionHeaderRow(
                title = stringResource(R.string.label_description),
                onSeeMoreClick = null,
                modifier = Modifier.testTag(AnimeFansTestTags.DETAILS_DESCRIPTION)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
            Text(
                text = anime.description,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = dimensionTextUnitResource(R.dimen.text_size_body_small),
                fontWeight = FontWeight.Normal,
                lineHeight = dimensionTextUnitResource(R.dimen.details_description_line_height),
                letterSpacing = dimensionTextUnitResource(R.dimen.typography_body_small_letter_spacing)
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.details_content_padding)))
            SectionHeaderRow(
                title = stringResource(R.string.label_cast),
                onSeeMoreClick = { onActionClicked(R.string.see_more_cast) },
                modifier = Modifier.testTag(AnimeFansTestTags.DETAILS_CAST)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_large)))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_large))) {
                items(anime.cast) { character ->
                    CastItem(character)
                }
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.details_content_bottom_spacing)))
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun DetailsScreenLoadingPreview() {
    AnimeFansTheme {
        DetailsContent(
            uiState = DetailsUiState.Loading,
            snackbarHostState = remember { SnackbarHostState() },
            onRetry = {},
            onBackClicked = {},
            onActionClicked = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun DetailsScreenErrorPreview() {
    AnimeFansTheme {
        DetailsContent(
            uiState = DetailsUiState.Error("Unable to load anime details"),
            snackbarHostState = remember { SnackbarHostState() },
            onRetry = {},
            onBackClicked = {},
            onActionClicked = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun DetailsScreenSuccessPreview() {
    AnimeFansTheme {
        DetailsContent(
            uiState = DetailsUiState.Success(previewAnimeDetails()),
            snackbarHostState = remember { SnackbarHostState() },
            onRetry = {},
            onBackClicked = {},
            onActionClicked = {}
        )
    }
}
