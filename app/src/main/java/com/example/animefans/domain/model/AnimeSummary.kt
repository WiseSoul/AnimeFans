package com.example.animefans.domain.model

/** Lightweight anime model used in home lists and cards. */
data class AnimeSummary(
    val id: Int,
    val title: String,
    val coverImageUrl: String?,
    val averageScore: Double?,
    val durationString: String,
    val genres: List<Genre>
)
