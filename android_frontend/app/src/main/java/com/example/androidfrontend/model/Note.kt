package com.example.androidfrontend.model

/**
 * PUBLIC_INTERFACE
 * Data class representing a Note. Used across ui and database layers.
 */
data class Note(
    val id: Long = 0L,
    val title: String = "",
    val content: String = "",
    val categoryId: Long = 1L, // Default to 'Uncategorized'
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
