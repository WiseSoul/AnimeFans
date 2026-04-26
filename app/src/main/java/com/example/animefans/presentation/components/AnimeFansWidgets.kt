package com.example.animefans.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.animefans.R
import com.example.animefans.domain.model.AnimeSummary
import com.example.animefans.domain.model.Character
import com.example.animefans.presentation.common.previewAnimeDetails
import com.example.animefans.presentation.common.previewAnimeSummary
import com.example.animefans.ui.theme.AnimeFansTheme
import com.example.animefans.ui.theme.CardShadowAmbient
import com.example.animefans.ui.theme.CardShadowSpot
import com.example.animefans.ui.theme.HeadlineBlue
import com.example.animefans.ui.theme.Ink
import com.example.animefans.ui.theme.MutedGray
import com.example.animefans.ui.theme.Paper
import com.example.animefans.ui.theme.RatingYellow
import com.example.animefans.ui.theme.SignalRed
import com.example.animefans.ui.theme.StrokeSoft
import com.example.animefans.ui.theme.TagBg
import com.example.animefans.ui.theme.TagText
import com.example.animefans.ui.theme.dimensionTextUnitResource
import com.example.animefans.ui.theme.fractionResourceValue

@Composable
fun AnimeFansNotificationIcon(
    hasNotification: Boolean,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Icon(
            imageVector = Icons.Outlined.Notifications,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface
        )
        if (hasNotification) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.notification_dot_size))
                    .background(SignalRed, CircleShape)
                    .align(Alignment.TopEnd)
                    .offset(
                        x = -dimensionResource(R.dimen.notification_dot_offset),
                        y = dimensionResource(R.dimen.notification_dot_offset)
                    )
            )
        }
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    onSeeMoreClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.section_header_height)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = HeadlineBlue
        )
        onSeeMoreClick?.let {
            OutlinedButton(
                onClick = it,
                shape = RoundedCornerShape(dimensionResource(R.dimen.genre_chip_corner_radius)),
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.see_more_button_horizontal_padding)),
                border = BorderStroke(dimensionResource(R.dimen.see_more_border_width), StrokeSoft),
                modifier = Modifier
                    .width(dimensionResource(R.dimen.see_more_button_width))
                    .height(dimensionResource(R.dimen.see_more_button_height))
            ) {
                Text(
                    text = stringResource(R.string.see_more),
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedGray,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun AnimePosterCard(
    anime: AnimeSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardCornerRadius = dimensionResource(R.dimen.card_corner_radius_small)
    val cardShadowElevation = dimensionResource(R.dimen.home_card_shadow_elevation)

    Column(
        modifier = modifier
            .width(dimensionResource(R.dimen.home_card_width))
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.home_card_height))
                .graphicsLayer {
                    shadowElevation = cardShadowElevation.toPx()
                    shape = RoundedCornerShape(cardCornerRadius)
                    clip = false
                    ambientShadowColor = CardShadowAmbient
                    spotShadowColor = CardShadowSpot
                }
                .background(
                    MaterialTheme.colorScheme.surfaceVariant,
                    RoundedCornerShape(cardCornerRadius)
                )
        ) {
            RemoteImage(
                imageUrl = anime.coverImageUrl,
                contentDescription = anime.title,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(cardCornerRadius))
            )
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

        Text(
            text = anime.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))

        ScoreRow(
            score = anime.averageScore ?: 0.0,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun AnimeListRow(
    anime: AnimeSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.home_list_item_height))
            .clickable { onClick() },
        verticalAlignment = Alignment.Top
    ) {
        RemoteImage(
            imageUrl = anime.coverImageUrl,
            contentDescription = anime.title,
            modifier = Modifier
                .width(dimensionResource(R.dimen.home_list_item_image_width))
                .height(dimensionResource(R.dimen.home_list_item_height))
                .clip(RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius_small)))
        )

        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_large)))

        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = anime.title,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))

            ScoreRow(
                score = anime.averageScore ?: 0.0,
                modifier = Modifier.height(dimensionResource(R.dimen.home_rating_height))
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))

            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                modifier = Modifier.height(dimensionResource(R.dimen.genre_chip_height))
            ) {
                anime.genres.take(3).forEach { genre ->
                    GenreChip(genre.name)
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xsmall)),
                modifier = Modifier.height(dimensionResource(R.dimen.home_rating_height))
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(dimensionResource(R.dimen.home_duration_icon_size))
                )
                Text(
                    text = anime.durationString,
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun GenreChip(name: String, modifier: Modifier = Modifier) {
    Surface(
        color = TagBg,
        shape = RoundedCornerShape(dimensionResource(R.dimen.genre_chip_corner_radius)),
        modifier = modifier.height(dimensionResource(R.dimen.genre_chip_height))
    ) {
        Box(
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.genre_chip_horizontal_padding)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.uppercase(),
                color = TagText,
                style = TextStyle(
                    fontSize = dimensionTextUnitResource(R.dimen.text_size_genre_chip),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = dimensionTextUnitResource(R.dimen.typography_genre_chip_letter_spacing)
                )
            )
        }
    }
}

@Composable
fun ScoreRow(
    score: Double,
    modifier: Modifier = Modifier,
    starSize: Dp? = null,
    textStyle: TextStyle = MaterialTheme.typography.bodySmall
) {
    val resolvedStarSize = starSize ?: dimensionResource(R.dimen.home_duration_icon_size)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = RatingYellow,
            modifier = Modifier.size(resolvedStarSize)
        )
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xsmall)))
        Text(
            text = stringResource(R.string.score_format, score),
            style = textStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun MetadataItem(label: String, value: String) {
    Column {
        Text(
            text = label,
            fontSize = dimensionTextUnitResource(R.dimen.text_size_body_small),
            color = MutedGray
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xsmall)))
        Text(
            text = value,
            fontSize = dimensionTextUnitResource(R.dimen.metadata_value_text_size),
            fontWeight = FontWeight.Bold,
            color = Ink
        )
    }
}

@Composable
fun CastItem(character: Character) {
    Column(
        modifier = Modifier.width(dimensionResource(R.dimen.cast_item_width)),
        horizontalAlignment = Alignment.Start
    ) {
        RemoteImage(
            imageUrl = character.imageUrl,
            contentDescription = character.name,
            modifier = Modifier
                .size(dimensionResource(R.dimen.cast_item_image_size))
                .clip(RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius_small)))
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
        Text(
            text = character.name,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = HeadlineBlue
        )
    }
}

@Composable
fun TrailerAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = Paper,
            modifier = Modifier.size(dimensionResource(R.dimen.play_trailer_button_size)),
            tonalElevation = dimensionResource(R.dimen.elevation_none)
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier
                    .padding(dimensionResource(R.dimen.play_trailer_icon_padding))
                    .fillMaxSize(),
                tint = Ink
            )
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))

        Text(
            text = stringResource(R.string.play_trailer),
            color = Paper,
            textAlign = TextAlign.Center,
            style = TextStyle(
                fontSize = dimensionTextUnitResource(R.dimen.text_size_play_trailer),
                fontWeight = FontWeight.Bold,
                lineHeight = dimensionTextUnitResource(R.dimen.typography_play_trailer_line_height),
                letterSpacing = dimensionTextUnitResource(R.dimen.typography_play_trailer_letter_spacing)
            ),
            modifier = Modifier
                .width(dimensionResource(R.dimen.play_trailer_text_width))
                .height(dimensionResource(R.dimen.play_trailer_text_height))
        )
    }
}

@Composable
private fun RemoteImage(
    imageUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hasImage = !imageUrl.isNullOrBlank()
    var isLoading by remember(imageUrl) { mutableStateOf(hasImage) }
    var isError by remember(imageUrl) { mutableStateOf(!hasImage) }

    Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        if (hasImage) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                onLoading = {
                    isLoading = true
                    isError = false
                },
                onSuccess = {
                    isLoading = false
                    isError = false
                },
                onError = {
                    isLoading = false
                    isError = true
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.progress_indicator_size))
                    .align(Alignment.Center),
                strokeWidth = dimensionResource(R.dimen.progress_indicator_stroke_width)
            )
        }

        if (isError || !hasImage) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                    alpha = fractionResourceValue(R.fraction.alpha_placeholder_icon, fallback = 0.40f)
                ),
                modifier = Modifier
                    .size(dimensionResource(R.dimen.image_loading_indicator_size))
                    .align(Alignment.Center)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AnimePosterCardPreview() {
    AnimeFansTheme {
        AnimePosterCard(
            anime = previewAnimeSummary(),
            onClick = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun AnimeListRowPreview() {
    AnimeFansTheme {
        AnimeListRow(
            anime = previewAnimeSummary(),
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SectionHeaderRowPreview() {
    AnimeFansTheme {
        SectionHeaderRow(
            title = "Now Showing",
            onSeeMoreClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun GenreChipPreview() {
    AnimeFansTheme {
        GenreChip(name = "Fantasy")
    }
}

@Preview(showBackground = true)
@Composable
private fun MetadataItemPreview() {
    AnimeFansTheme {
        MetadataItem(
            label = "Origin",
            value = "Japan"
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CastItemPreview() {
    AnimeFansTheme {
        CastItem(character = previewAnimeDetails().cast.first())
    }
}

@Preview(showBackground = true)
@Composable
private fun TrailerActionPreview() {
    AnimeFansTheme {
        Box(modifier = Modifier.background(HeadlineBlue).padding(dimensionResource(R.dimen.spacing_large))) {
            TrailerAction(onClick = {})
        }
    }
}
