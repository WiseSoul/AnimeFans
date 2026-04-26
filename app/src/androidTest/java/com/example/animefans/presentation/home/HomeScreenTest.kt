package com.example.animefans.presentation.home

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.animefans.domain.model.AnimeSummary
import com.example.animefans.domain.model.Genre
import com.example.animefans.domain.model.HomeSection
import com.example.animefans.presentation.common.AnimeFansTestTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun whenHomeContentIsRenderedWithSuccessState_thenSectionTagsAreDisplayed() {
        // Arrange
        val sections = listOf(
            HomeSection(
                title = "Now Showing",
                type = HomeSection.SectionType.NOW_SHOWING,
                animes = listOf(
                    AnimeSummary(1, "Frieren", null, 9.4, "0h 24min", listOf(Genre("Fantasy")))
                )
            ),
            HomeSection(
                title = "Popular",
                type = HomeSection.SectionType.POPULAR,
                animes = listOf(
                    AnimeSummary(2, "FMA", null, 9.1, "0h 24min", listOf(Genre("Action")))
                )
            )
        )

        // Act
        composeRule.setContent {
            HomeContent(
                uiState = HomeUiState.Success(sections),
                snackbarHostState = SnackbarHostState(),
                onRetry = {},
                onAnimeClicked = {},
                onUnavailableFeatureClicked = {}
            )
        }

        // Assert
        composeRule.onNodeWithTag(AnimeFansTestTags.HOME_CONTENT).assertIsDisplayed()
        composeRule.onNodeWithTag(AnimeFansTestTags.HOME_NOW_SHOWING).assertIsDisplayed()
        composeRule.onNodeWithTag(AnimeFansTestTags.HOME_POPULAR).assertIsDisplayed()
    }
}
