package com.example.animefans.presentation.details

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.animefans.domain.model.AnimeDetails
import com.example.animefans.domain.model.Character
import com.example.animefans.domain.model.Genre
import com.example.animefans.presentation.common.AnimeFansTestTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DetailsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun whenDetailsContentIsRenderedWithSuccessState_thenDescriptionAndCastTagsAreDisplayed() {
        // Arrange
        val anime = AnimeDetails(
            id = 1,
            title = "Frieren",
            coverImageUrl = null,
            bannerImageUrl = null,
            description = "A journey that keeps moving forward.",
            averageScore = 9.4,
            audienceLabel = "General",
            originLabel = "Japan",
            durationString = "0h 24min",
            genres = listOf(Genre("Fantasy")),
            cast = listOf(Character(1, "Frieren", null, "MAIN"))
        )

        // Act
        composeRule.setContent {
            DetailsContent(
                uiState = DetailsUiState.Success(anime),
                snackbarHostState = SnackbarHostState(),
                onRetry = {},
                onBackClicked = {},
                onActionClicked = {}
            )
        }

        // Assert
        composeRule.onNodeWithTag(AnimeFansTestTags.DETAILS_CONTENT).assertIsDisplayed()
        composeRule.onNodeWithTag(AnimeFansTestTags.DETAILS_DESCRIPTION).assertIsDisplayed()
        composeRule.onNodeWithTag(AnimeFansTestTags.DETAILS_CAST).assertIsDisplayed()
    }
}
