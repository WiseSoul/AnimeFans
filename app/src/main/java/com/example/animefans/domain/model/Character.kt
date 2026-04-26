package com.example.animefans.domain.model

/** Cast item shown in the details screen carousel. */
data class Character(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val role: String
)
