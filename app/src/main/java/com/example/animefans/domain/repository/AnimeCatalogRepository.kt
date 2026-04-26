package com.example.animefans.domain.repository

import com.example.animefans.domain.Resource
import com.example.animefans.domain.model.AnimeDetails
import com.example.animefans.domain.model.HomeSection

/**
 * Business-facing contract consumed by viewmodels.
 *
 * The repository hides transport and parsing failures behind [Resource].
 */
interface AnimeCatalogRepository {
    /** Returns the home feed grouped into the sections expected by the UI. */
    suspend fun getHomeSections(): Resource<List<HomeSection>>
    /** Returns the details payload for a single anime entry. */
    suspend fun getAnimeDetails(id: Int): Resource<AnimeDetails>
}
