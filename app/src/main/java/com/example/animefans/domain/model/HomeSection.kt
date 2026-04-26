package com.example.animefans.domain.model

/** Group of anime items displayed together on the home screen. */
data class HomeSection(
    val title: String,
    val type: SectionType,
    val animes: List<AnimeSummary>
) {
    /** Stable section identifiers used by the UI and mapping layer. */
    enum class SectionType {
        NOW_SHOWING,
        POPULAR
    }
}
