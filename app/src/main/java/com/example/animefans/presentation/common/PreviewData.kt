package com.example.animefans.presentation.common

import com.example.animefans.domain.model.AnimeDetails
import com.example.animefans.domain.model.AnimeSummary
import com.example.animefans.domain.model.Character
import com.example.animefans.domain.model.Genre
import com.example.animefans.domain.model.HomeSection

internal fun previewAnimeSummary(
    id: Int = 1,
    title: String = "Frieren: Beyond Journey's End"
): AnimeSummary {
    return AnimeSummary(
        id = id,
        title = title,
        coverImageUrl = "https://example.com/$id.jpg",
        averageScore = 9.4,
        durationString = "0h 24min",
        genres = listOf(
            Genre("Fantasy"),
            Genre("Adventure"),
            Genre("Drama")
        )
    )
}

internal fun previewHomeSections(): List<HomeSection> {
    return listOf(
        HomeSection(
            title = "Now Showing",
            type = HomeSection.SectionType.NOW_SHOWING,
            animes = listOf(
                previewAnimeSummary(),
                previewAnimeSummary(id = 2, title = "Solo Leveling"),
                previewAnimeSummary(id = 3, title = "Kaiju No. 8")
            )
        ),
        HomeSection(
            title = "Popular",
            type = HomeSection.SectionType.POPULAR,
            animes = listOf(
                previewAnimeSummary(id = 4, title = "Fullmetal Alchemist: Brotherhood"),
                previewAnimeSummary(id = 5, title = "Attack on Titan"),
                previewAnimeSummary(id = 6, title = "Demon Slayer")
            )
        )
    )
}

internal fun previewAnimeDetails(
    id: Int = 1,
    title: String = "Frieren: Beyond Journey's End"
): AnimeDetails {
    return AnimeDetails(
        id = id,
        title = title,
        coverImageUrl = "https://example.com/$id-cover.jpg",
        bannerImageUrl = "https://example.com/$id-banner.jpg",
        description = "A journey that keeps moving forward, even after the destination changes.",
        averageScore = 9.4,
        audienceLabel = "General",
        originLabel = "Japan",
        durationString = "0h 24min",
        genres = listOf(
            Genre("Fantasy"),
            Genre("Adventure"),
            Genre("Drama")
        ),
        cast = listOf(
            Character(10, "Frieren", "https://example.com/cast-1.jpg", "MAIN"),
            Character(11, "Fern", "https://example.com/cast-2.jpg", "SUPPORTING"),
            Character(12, "Stark", "https://example.com/cast-3.jpg", "SUPPORTING")
        )
    )
}
