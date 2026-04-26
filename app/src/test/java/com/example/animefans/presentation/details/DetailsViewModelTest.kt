package com.example.animefans.presentation.details

import app.cash.turbine.test
import com.example.animefans.domain.repository.AnimeCatalogRepository
import com.example.animefans.domain.Resource
import com.example.animefans.presentation.common.AppStringResolver
import com.example.animefans.testutil.MainDispatcherRule
import com.example.animefans.testutil.sampleAnimeDetails
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.every
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `when initial load succeeds then details ui state becomes success`() = runTest {
        // arrange
        val details = sampleAnimeDetails()
        val repository = mockk<AnimeCatalogRepository>()
        val stringResolver = mockk<AppStringResolver>()
        every { stringResolver.actionNotImplemented(any()) } returns "Favorite not implemented yet"
        coEvery { repository.getAnimeDetails(7) } returns Resource.Success(details)

        // act
        val viewModel = DetailsViewModel(
            animeId = 7,
            repository = repository,
            stringResolver = stringResolver
        )
        advanceUntilIdle()

        // assert
        assertEquals(DetailsUiState.Success(details), viewModel.uiState.value)
        coVerify(exactly = 1) { repository.getAnimeDetails(7) }
    }

    @Test
    fun `when back is clicked then navigate back event is emitted`() = runTest {
        // arrange
        val repository = mockk<AnimeCatalogRepository>()
        val stringResolver = mockk<AppStringResolver>()
        every { stringResolver.actionNotImplemented(any()) } returns "Favorite not implemented yet"
        coEvery { repository.getAnimeDetails(1) } returns Resource.Success(sampleAnimeDetails())
        val viewModel = DetailsViewModel(
            animeId = 1,
            repository = repository,
            stringResolver = stringResolver
        )
        advanceUntilIdle()

        // act + assert
        viewModel.events.test {
            viewModel.onBackClicked()
            assertEquals(DetailsEvent.NavigateBack, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when action is clicked then snackbar event is emitted with unavailable message`() = runTest {
        // arrange
        val repository = mockk<AnimeCatalogRepository>()
        val stringResolver = mockk<AppStringResolver>()
        every { stringResolver.actionNotImplemented(123) } returns "Favorite not implemented yet"
        coEvery { repository.getAnimeDetails(1) } returns Resource.Success(sampleAnimeDetails())
        val viewModel = DetailsViewModel(
            animeId = 1,
            repository = repository,
            stringResolver = stringResolver
        )
        advanceUntilIdle()

        // act + assert
        viewModel.events.test {
            viewModel.onActionClicked(123)
            assertEquals(DetailsEvent.ShowSnackbar("Favorite not implemented yet"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
