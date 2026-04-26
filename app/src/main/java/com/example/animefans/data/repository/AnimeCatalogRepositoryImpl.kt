package com.example.animefans.data.repository

import com.example.animefans.data.AnimeDataSource
import com.example.animefans.data.remote.BackendFailure
import com.example.animefans.domain.Resource
import com.example.animefans.domain.model.AnimeDetails
import com.example.animefans.domain.model.HomeSection
import com.example.animefans.domain.repository.AnimeCatalogRepository
import org.koin.core.annotation.Single

/**
 * Default repository implementation that wraps the data source and normalizes
 * backend failures into presentation-friendly [Resource.Error] messages.
 */
@Single(binds = [AnimeCatalogRepository::class])
class AnimeCatalogRepositoryImpl(
    private val remote: AnimeDataSource,
    private val texts: RepositoryTextCatalog
) : AnimeCatalogRepository {

    override suspend fun getHomeSections(): Resource<List<HomeSection>> {
        return executeCall { remote.getHomeSections() }
    }

    override suspend fun getAnimeDetails(id: Int): Resource<AnimeDetails> {
        return executeCall { remote.getAnimeDetails(id) }
    }

    /** Runs a data source call and applies one consistent error-mapping policy. */
    private inline fun <T> executeCall(block: () -> T): Resource<T> {
        return try {
            Resource.Success(block())
        } catch (exception: BackendFailure) {
            Resource.Error(
                message = exception.toUserMessage(),
                exception = exception
            )
        } catch (exception: Exception) {
            Resource.Error(
                message = texts.genericError,
                exception = exception
            )
        }
    }

    /** Converts source-specific failures into stable UI copy. */
    private fun BackendFailure.toUserMessage(): String {
        return when (this) {
            is BackendFailure.NetworkUnavailable ->
                texts.networkUnavailable

            is BackendFailure.RequestTimedOut ->
                texts.requestTimedOut

            is BackendFailure.ServerFailure ->
                texts.serverUnavailable

            is BackendFailure.GraphQlFailure ->
                message ?: texts.defaultGraphQlError

            is BackendFailure.InvalidPayload ->
                texts.invalidData

            is BackendFailure.MissingData ->
                texts.missingAnimeData
        }
    }
}
