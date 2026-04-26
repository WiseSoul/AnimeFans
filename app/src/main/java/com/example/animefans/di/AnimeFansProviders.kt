package com.example.animefans.di

import android.content.Context
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.network.okHttpClient
import com.example.animefans.R
import com.example.animefans.data.remote.AnimeFansRemoteTextCatalog
import com.example.animefans.data.remote.AnimeFansServiceConfig
import com.example.animefans.data.repository.RepositoryTextCatalog
import com.example.animefans.presentation.common.AppStringResolver
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.core.annotation.Single
import java.util.concurrent.TimeUnit

/**
 * Holds the base GraphQL endpoint and request headers used by Apollo.
 *
 * The endpoint points to AniList's public GraphQL API, which does not require
 * an API key for the public queries used by this app.
 */
@Single
fun provideServiceConfig(context: Context): AnimeFansServiceConfig {
    return AnimeFansServiceConfig(
        endpoint = buildRemoteEndpoint(),
        userAgent = context.getString(R.string.remote_user_agent)
    )
}

/** Shared HTTP client used under Apollo for timeouts, logging and common headers. */
@Single
fun provideOkHttpClient(config: AnimeFansServiceConfig): OkHttpClient {
    return OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request()
                .newBuilder()
                .header("User-Agent", config.userAgent)
                .header("Accept", "application/json")
                .build()
            chain.proceed(request)
        }
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
        )
        .build()
}

/**
 * Creates the Apollo client used by the remote data source.
 *
 * Apollo reads our local `.graphql` operation files and the downloaded
 * `schema.graphqls` file to generate typed Kotlin models at build time.
 */
@Single
fun provideApolloClient(
    client: OkHttpClient,
    config: AnimeFansServiceConfig
): ApolloClient {
    return ApolloClient.Builder()
        .serverUrl(config.endpoint)
        .okHttpClient(client)
        .build()
}

@Single
fun provideRemoteTexts(context: Context): AnimeFansRemoteTextCatalog {
    return AnimeFansRemoteTextCatalog(
        sectionNowShowing = context.getString(R.string.section_now_showing),
        sectionPopular = context.getString(R.string.section_popular),
        animeUnavailable = context.getString(R.string.backend_anime_unavailable),
        emptyResponse = context.getString(R.string.backend_empty_response),
        malformedData = context.getString(R.string.backend_malformed_data),
        noData = context.getString(R.string.backend_no_data),
        defaultGraphQlError = context.getString(R.string.backend_unexpected_error),
        fallbackTitle = context.getString(R.string.fallback_unknown_title),
        fallbackDescription = context.getString(R.string.fallback_no_description),
        fallbackUnknown = context.getString(R.string.unknown_value),
        audienceGeneral = context.getString(R.string.audience_general),
        audienceAdultOnly = context.getString(R.string.audience_adult_only),
        durationFormat = { hours, minutes ->
            context.getString(R.string.duration_hours_minutes, hours, minutes)
        }
    )
}

@Single
fun provideRepositoryTexts(context: Context): RepositoryTextCatalog {
    return RepositoryTextCatalog(
        networkUnavailable = context.getString(R.string.backend_network_unavailable),
        requestTimedOut = context.getString(R.string.backend_timeout),
        serverUnavailable = context.getString(R.string.backend_server_unavailable),
        defaultGraphQlError = context.getString(R.string.backend_unexpected_error),
        invalidData = context.getString(R.string.backend_invalid_data),
        missingAnimeData = context.getString(R.string.backend_missing_anime_data),
        genericError = context.getString(R.string.backend_generic_error)
    )
}

@Single
fun provideAppStringResolver(context: Context): AppStringResolver {
    return AppStringResolver(context)
}

private fun buildRemoteEndpoint(): String {
    return "https://graphql.anilist.co"
}
