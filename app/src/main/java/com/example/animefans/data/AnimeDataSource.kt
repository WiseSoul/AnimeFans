package com.example.animefans.data

import com.example.animefans.domain.model.AnimeDetails
import com.example.animefans.domain.model.HomeSection

/**
 * Low-level data contract used by the repository.
 *
 * Implementations are free to throw source-specific exceptions. The repository
 * is responsible for turning those failures into user-facing results.
 */
interface AnimeDataSource {
    /** Loads the sections shown on the home screen. */
    suspend fun getHomeSections(): List<HomeSection>
    /** Loads the full details needed by the details screen. */
    suspend fun getAnimeDetails(id: Int): AnimeDetails
}
