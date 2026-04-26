package com.example.animefans.data.remote

/**
 * Localized text used while turning raw GraphQL responses into app models.
 */
data class AnimeFansRemoteTextCatalog(
    val sectionNowShowing: String,
    val sectionPopular: String,
    val animeUnavailable: String,
    val emptyResponse: String,
    val malformedData: String,
    val noData: String,
    val defaultGraphQlError: String,
    val fallbackTitle: String,
    val fallbackDescription: String,
    val fallbackUnknown: String,
    val audienceGeneral: String,
    val audienceAdultOnly: String,
    val durationFormat: (Int, Int) -> String
)
