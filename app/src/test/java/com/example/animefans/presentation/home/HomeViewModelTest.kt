package com.example.animefans.presentation.home

import app.cash.turbine.test
import com.example.animefans.domain.repository.AnimeCatalogRepository
import com.example.animefans.domain.Resource
import com.example.animefans.presentation.common.AppStringResolver
import com.example.animefans.testutil.MainDispatcherRule
import com.example.animefans.testutil.sampleHomeSections
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.every
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `when initial load succeeds then ui state becomes success`() = runTest {
        // arrange
        val sections = sampleHomeSections()
        val repository = mockk<AnimeCatalogRepository>()
        val stringResolver = mockk<AppStringResolver>()
        every { stringResolver.featureNotImplemented() } returns "Feature not implemented yet"
        coEvery { repository.getHomeSections() } returns Resource.Success(sections)

        // act
        val viewModel = HomeViewModel(
            repository = repository,
            stringResolver = stringResolver
        )
        advanceUntilIdle()

        // assert
        assertEquals(HomeUiState.Success(sections), viewModel.uiState.value)
    }

    @Test
    fun `when refresh succeeds after initial failure then ui state updates from error to success`() = runTest {
        // arrange
        val sections = sampleHomeSections()
        val repository = mockk<AnimeCatalogRepository>()
        val stringResolver = mockk<AppStringResolver>()
        every { stringResolver.featureNotImplemented() } returns "Feature not implemented yet"
        coEvery { repository.getHomeSections() } returnsMany listOf(
            Resource.Error("Read error"),
            Resource.Success(sections)
        )

        val viewModel = HomeViewModel(
            repository = repository,
            stringResolver = stringResolver
        )
        advanceUntilIdle()

        // act
        assertEquals(HomeUiState.Error("Read error"), viewModel.uiState.value)
        viewModel.refresh()
        advanceUntilIdle()

        // assert
        assertEquals(HomeUiState.Success(sections), viewModel.uiState.value)
    }

    @Test
    fun `when anime is clicked then navigation event is emitted with anime id`() = runTest {
        // arrange
        val repository = mockk<AnimeCatalogRepository>()
        val stringResolver = mockk<AppStringResolver>()
        every { stringResolver.featureNotImplemented() } returns "Feature not implemented yet"
        coEvery { repository.getHomeSections() } returns Resource.Success(sampleHomeSections())
        val viewModel = HomeViewModel(
            repository = repository,
            stringResolver = stringResolver
        )
        advanceUntilIdle()

        // act + assert
        viewModel.events.test {
            viewModel.onAnimeClicked(42)
            assertEquals(HomeEvent.NavigateToDetails(42), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
