package com.sahyadrisiri.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Offline educational article about water quality, Western Ghats ecology,
 * or citizen science best practices. Pre-seeded into Room on first launch.
 */
@Entity(tableName = "wiki_articles")
data class WikiArticleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val titleKannada: String,
    val body: String,
    val bodyKannada: String,
    val category: String,       // "water_quality", "ecology", "how_to", "safety"
    val iconName: String = "info" // Material icon name for the card
)
