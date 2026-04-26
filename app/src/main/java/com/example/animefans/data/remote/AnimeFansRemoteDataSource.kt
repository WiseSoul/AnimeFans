package com.example.animefans.data.remote

import androidx.core.text.HtmlCompat
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.api.Operation
import com.apollographql.apollo.exception.ApolloException
import com.example.animefans.data.AnimeDataSource
import com.example.animefans.domain.model.AnimeDetails
import com.example.animefans.domain.model.AnimeSummary
import com.example.animefans.domain.model.Character
import com.example.animefans.domain.model.Genre
import com.example.animefans.domain.model.HomeSection
import com.example.animefans.graphql.AnimeDetailsQuery
import com.example.animefans.graphql.HomeSectionsQuery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Single
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.Locale

/**
 * Remote implementation backed by AniList's public GraphQL endpoint.
 *
 * The GraphQL schema is downloaded into `app/src/main/graphql/schema.graphqls`
 * through Apollo introspection. The `.graphql` files in `app/src/main/graphql`
 * are app-owned operations that describe the exact fields the UI needs.
 *
 * During the build, Apollo turns that schema plus those operations into typed
 * Kotlin classes such as [HomeSectionsQuery] and [AnimeDetailsQuery]. This
 * class then executes those generated operations and maps the response into
 * the domain models used by the rest of the app.
 */
@Single(binds = [AnimeDataSource::class])
class AnimeFansRemoteDataSource(
    private val apolloClient: ApolloClient,
    private val texts: AnimeFansRemoteTextCatalog
) : AnimeDataSource {

    override suspend fun getHomeSections(): List<HomeSection> = withContext(Dispatchers.IO) {
        val response = executeOrThrow { apolloClient.query(HomeSectionsQuery()).execute() }
        val data = response.data ?: throw BackendFailure.MissingData(texts.noData)

        listOf(
            HomeSection(
                title = texts.sectionNowShowing,
                type = HomeSection.SectionType.NOW_SHOWING,
                animes = data.trending.toAnimeSummaries()
            ),
            HomeSection(
                title = texts.sectionPopular,
                type = HomeSection.SectionType.POPULAR,
                animes = data.popular.toAnimeSummaries()
            )
        )
    }

    override suspend fun getAnimeDetails(id: Int): AnimeDetails = withContext(Dispatchers.IO) {
        val response = executeOrThrow {
            apolloClient.query(
                AnimeDetailsQuery(id = Optional.Present(id))
            ).execute()
        }
        val media = response.data?.Media ?: throw BackendFailure.MissingData(texts.animeUnavailable)

        media.toAnimeDetails()
    }

    /**
     * Runs an Apollo request and normalizes transport and GraphQL failures into
     * one backend-specific failure model.
     */
    private suspend fun <T> executeOrThrow(
        block: suspend () -> ApolloResponse<T>
    ): ApolloResponse<T> where T : Operation.Data {
        try {
            val response = block()
            response.exception?.let { throw it.toBackendFailure() }

            val graphQlMessage = response.errors
                ?.firstOrNull()
                ?.message
                ?.takeIf { it.isNotBlank() }

            if (graphQlMessage != null) {
                throw BackendFailure.GraphQlFailure(graphQlMessage)
            }

            return response
        } catch (failure: BackendFailure) {
            throw failure
        } catch (exception: ApolloException) {
            throw exception.toBackendFailure()
        }
    }

    private fun ApolloException.toBackendFailure(): BackendFailure {
        return when (val rootCause = cause ?: this) {
            is SocketTimeoutException -> BackendFailure.RequestTimedOut(origin = rootCause)
            is UnknownHostException -> BackendFailure.NetworkUnavailable(origin = rootCause)
            is IOException -> BackendFailure.NetworkUnavailable(origin = rootCause)
            else -> BackendFailure.InvalidPayload(
                detail = message?.takeIf { it.isNotBlank() } ?: texts.malformedData,
                origin = this
            )
        }
    }

    /** Maps the trending section query result into the lightweight cards used on home. */
    private fun HomeSectionsQuery.Trending?.toAnimeSummaries(): List<AnimeSummary> {
        val entries = this?.media.orEmpty()
        return entries.mapNotNull { anime ->
            anime?.toAnimeSummary()
        }
    }

    /** Maps the popular section query result into the lightweight cards used on home. */
    private fun HomeSectionsQuery.Popular?.toAnimeSummaries(): List<AnimeSummary> {
        val entries = this?.media.orEmpty()
        return entries.mapNotNull { anime ->
            anime?.toAnimeSummary()
        }
    }

    private fun HomeSectionsQuery.Medium.toAnimeSummary(): AnimeSummary {
        return AnimeSummary(
            id = id,
            title = title.resolveTitle(),
            coverImageUrl = coverImage?.large.nullIfBlank(),
            averageScore = averageScore?.let(::scoreToDouble),
            durationString = duration.toDurationLabel(),
            genres = genres.toGenres()
        )
    }

    private fun HomeSectionsQuery.Medium1.toAnimeSummary(): AnimeSummary {
        return AnimeSummary(
            id = id,
            title = title.resolveTitle(),
            coverImageUrl = coverImage?.large.nullIfBlank(),
            averageScore = averageScore?.let(::scoreToDouble),
            durationString = duration.toDurationLabel(),
            genres = genres.toGenres()
        )
    }

    /** Maps the details query response into the full model shown on the details screen. */
    private fun AnimeDetailsQuery.Media.toAnimeDetails(): AnimeDetails {
        return AnimeDetails(
            id = id,
            title = title.resolveTitle(),
            coverImageUrl = coverImage?.large.nullIfBlank(),
            bannerImageUrl = bannerImage.nullIfBlank(),
            description = description.toPlainDescription(),
            averageScore = averageScore?.let(::scoreToDouble),
            audienceLabel = if (isAdult == true) texts.audienceAdultOnly else texts.audienceGeneral,
            originLabel = countryOfOrigin?.toString().toCountryLabel(),
            durationString = duration.toDurationLabel(),
            genres = genres.toGenres(),
            cast = characters?.edges.toCharacters()
        )
    }

    /** AniList returns genres as plain strings, so we wrap them in our domain type here. */
    private fun List<String?>?.toGenres(): List<Genre> {
        return this.orEmpty().mapNotNull { genre ->
            genre.nullIfBlank()?.let(::Genre)
        }
    }

    /** Extracts cast data from the `CharacterConnection.edges` returned by AniList. */
    private fun List<AnimeDetailsQuery.Edge?>?.toCharacters(): List<Character> {
        return this.orEmpty().mapNotNull { edge ->
            val node = edge?.node ?: return@mapNotNull null
            Character(
                id = node.id,
                name = node.name?.full.orEmpty().ifBlank { texts.fallbackUnknown },
                imageUrl = node.image?.large.nullIfBlank(),
                role = edge.role?.rawValue.orEmpty().ifBlank { texts.fallbackUnknown }
            )
        }
    }

    /** Uses AniList's preferred title first, then falls back to other known title variants. */
    private fun HomeSectionsQuery.Title?.resolveTitle(): String {
        if (this == null) return texts.fallbackTitle
        return userPreferred.nullIfBlank()
            ?: english.nullIfBlank()
            ?: romaji.nullIfBlank()
            ?: texts.fallbackTitle
    }

    /** Uses AniList's preferred title first, then falls back to other known title variants. */
    private fun AnimeDetailsQuery.Title?.resolveTitle(): String {
        if (this == null) return texts.fallbackTitle
        return userPreferred.nullIfBlank()
            ?: english.nullIfBlank()
            ?: romaji.nullIfBlank()
            ?: texts.fallbackTitle
    }

    /** Uses AniList's preferred title first, then falls back to other known title variants. */
    private fun HomeSectionsQuery.Title1?.resolveTitle(): String {
        if (this == null) return texts.fallbackTitle
        return userPreferred.nullIfBlank()
            ?: english.nullIfBlank()
            ?: romaji.nullIfBlank()
            ?: texts.fallbackTitle
    }

    private fun String?.nullIfBlank(): String? = if (this.isNullOrBlank()) null else this

    /** Converts the ISO country code from AniList into a display label for the UI. */
    private fun String?.toCountryLabel(): String {
        val code = this.nullIfBlank()?.uppercase(Locale.ROOT) ?: return texts.fallbackUnknown
        val displayCountry = Locale.Builder()
            .setRegion(code)
            .build()
            .displayCountry
        return displayCountry.ifBlank { code }
    }

    /** Formats the per-episode runtime stored by AniList in minutes. */
    private fun Int?.toDurationLabel(): String {
        if (this == null) return texts.fallbackUnknown
        val hours = this / MINUTES_PER_HOUR
        val minutes = this % MINUTES_PER_HOUR
        return texts.durationFormat(hours, minutes)
    }

    private fun scoreToDouble(rawScore: Int): Double = rawScore.toDouble() / 10.0

    /** Normalizes AniList descriptions before they are rendered in Compose text. */
    private fun String?.toPlainDescription(): String {
        if (this.isNullOrBlank()) return texts.fallbackDescription
        return HtmlCompat.fromHtml(this, HtmlCompat.FROM_HTML_MODE_LEGACY)
            .toString()
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private companion object {
        const val MINUTES_PER_HOUR = 60
    }
}
