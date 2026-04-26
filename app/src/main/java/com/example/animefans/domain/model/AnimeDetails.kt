package com.example.animefans.domain.model

/** Full anime payload rendered on the details screen. */
data class AnimeDetails(
    val id: Int,
    val title: String,
    val coverImageUrl: String?,
    val bannerImageUrl: String?,
    val description: String,
    val averageScore: Double?,
    val audienceLabel: String,
    val originLabel: String,
    val durationString: String,
    val genres: List<Genre>,
    val cast: List<Character>
)
