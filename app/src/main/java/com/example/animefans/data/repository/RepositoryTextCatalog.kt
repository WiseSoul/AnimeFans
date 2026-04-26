package com.example.animefans.data.repository

/**
 * Localized messages used when repository failures are mapped for the UI.
 */
data class RepositoryTextCatalog(
    val networkUnavailable: String,
    val requestTimedOut: String,
    val serverUnavailable: String,
    val defaultGraphQlError: String,
    val invalidData: String,
    val missingAnimeData: String,
    val genericError: String
)
