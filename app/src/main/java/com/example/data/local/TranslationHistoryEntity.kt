package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "translation_history")
data class TranslationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceLangCode: String,
    val targetLangCode: String,
    val originalText: String,
    val translatedText: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val isFromPartner: Boolean = false,
    val isOfflinePhrase: Boolean = false
)

@Entity(tableName = "custom_phrases")
data class CustomPhraseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryName: String,
    val portugueseText: String,
    val cachedTargetLangCode: String = "en",
    val cachedTranslatedText: String = "",
    val isFavorite: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
