package com.example.animefans.testutil

import com.example.animefans.domain.model.AnimeDetails
import com.example.animefans.domain.model.AnimeSummary
import com.example.animefans.domain.model.Character
import com.example.animefans.domain.model.Genre
import com.example.animefans.domain.model.HomeSection

fun sampleAnimeSummary(
    id: Int = 1,
    title: String = "Frieren: Beyond Journey's End"
) = AnimeSummary(
    id = id,
    title = title,
    coverImageUrl = "https://example.com/$id.jpg",
    averageScore = 9.4,
    durationString = "0h 24min",
    genres = listOf(Genre("Fantasy"))
)

fun sampleHomeSections() = listOf(
    HomeSection(
        title = "Now Showing",
        type = HomeSection.SectionType.NOW_SHOWING,
        animes = listOf(sampleAnimeSummary())
    ),
    HomeSection(
        title = "Popular",
        type = HomeSection.SectionType.POPULAR,
        animes = listOf(sampleAnimeSummary(id = 2, title = "Fullmetal Alchemist: Brotherhood"))
    )
)

fun sampleAnimeDetails(
    id: Int = 1,
    title: String = "Frieren: Beyond Journey's End"
) = AnimeDetails(
    id = id,
    title = title,
    coverImageUrl = "https://example.com/$id-cover.jpg",
    bannerImageUrl = "https://example.com/$id-banner.jpg",
    description = "A journey that keeps moving forward.",
    averageScore = 9.4,
    audienceLabel = "General",
    originLabel = "Japan",
    durationString = "0h 24min",
    genres = listOf(Genre("Fantasy"), Genre("Adventure")),
    cast = listOf(Character(10, "Frieren", "https://example.com/cast.jpg", "MAIN"))
)
