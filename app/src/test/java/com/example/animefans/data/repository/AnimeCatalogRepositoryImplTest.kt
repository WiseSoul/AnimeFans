package com.example.animefans.data.repository

import com.example.animefans.data.AnimeDataSource
import com.example.animefans.data.remote.BackendFailure
import com.example.animefans.data.repository.RepositoryTextCatalog
import com.example.animefans.domain.Resource
import com.example.animefans.testutil.sampleAnimeDetails
import com.example.animefans.testutil.sampleHomeSections
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AnimeCatalogRepositoryImplTest {

    private val texts = RepositoryTextCatalog(
        networkUnavailable = "Please check your internet connection and try again.",
        requestTimedOut = "The server is taking too long to respond. Please try again.",
        serverUnavailable = "The server is unavailable right now. Please try again later.",
        defaultGraphQlError = "The server returned an unexpected error.",
        invalidData = "The server returned invalid data. Please try again later.",
        missingAnimeData = "The requested anime data is not available right now.",
        genericError = "Something went wrong. Please try again."
    )

    @Test
    fun `when home request times out then repository returns retryable timeout error message`() = runTest {
        val remote = mockk<AnimeDataSource>()
        coEvery { remote.getHomeSections() } throws BackendFailure.RequestTimedOut()

        val repository = AnimeCatalogRepositoryImpl(remote, texts)

        val result = repository.getHomeSections()

        assertTrue(result is Resource.Error)
        assertEquals(
            "The server is taking too long to respond. Please try again.",
            (result as Resource.Error).message
        )
    }

    @Test
    fun `when home request has no network then repository returns connection error message`() = runTest {
        val remote = mockk<AnimeDataSource>()
        coEvery { remote.getHomeSections() } throws BackendFailure.NetworkUnavailable()

        val repository = AnimeCatalogRepositoryImpl(remote, texts)

        val result = repository.getHomeSections()

        assertTrue(result is Resource.Error)
        assertEquals(
            "Please check your internet connection and try again.",
            (result as Resource.Error).message
        )
    }

    @Test
    fun `when details request returns graphql error then repository preserves backend message`() = runTest {
        val remote = mockk<AnimeDataSource>()
        coEvery { remote.getAnimeDetails(1) } throws BackendFailure.GraphQlFailure("Anime not found")

        val repository = AnimeCatalogRepositoryImpl(remote, texts)

        val result = repository.getAnimeDetails(1)

        assertTrue(result is Resource.Error)
        assertEquals("Anime not found", (result as Resource.Error).message)
    }

    @Test
    fun `when remote data source succeeds then repository returns success results`() = runTest {
        val remote = mockk<AnimeDataSource>()
        val sections = sampleHomeSections()
        val details = sampleAnimeDetails()
        coEvery { remote.getHomeSections() } returns sections
        coEvery { remote.getAnimeDetails(1) } returns details

        val repository = AnimeCatalogRepositoryImpl(remote, texts)

        assertEquals(Resource.Success(sections), repository.getHomeSections())
        assertEquals(Resource.Success(details), repository.getAnimeDetails(1))
    }
}
