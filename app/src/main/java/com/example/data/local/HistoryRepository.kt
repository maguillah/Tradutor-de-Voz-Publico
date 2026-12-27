package com.example.data.local

import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val dao: TranslationDao) {
    val history: Flow<List<TranslationHistoryEntity>> = dao.observeHistory()
    val favorites: Flow<List<TranslationHistoryEntity>> = dao.observeFavorites()
    val customPhrases: Flow<List<CustomPhraseEntity>> = dao.observeCustomPhrases()

    suspend fun saveTranslation(
        sourceLangCode: String,
        targetLangCode: String,
        originalText: String,
        translatedText: String,
        isFromPartner: Boolean,
        isOfflinePhrase: Boolean = false
    ): Long = dao.insertHistory(
        TranslationHistoryEntity(
            sourceLangCode = sourceLangCode,
            targetLangCode = targetLangCode,
            originalText = originalText,
            translatedText = translatedText,
            isFromPartner = isFromPartner,
            isOfflinePhrase = isOfflinePhrase
        )
    )

    suspend fun setFavorite(id: Long, favorite: Boolean) = dao.setFavorite(id, favorite)

    suspend fun deleteById(id: Long) = dao.deleteHistoryById(id)

    suspend fun clearNonFavorites() = dao.clearNonFavorites()

    suspend fun clearAll() = dao.clearAllHistory()

    suspend fun addCustomPhrase(
        categoryName: String,
        portugueseText: String,
        targetLangCode: String = "en",
        translatedText: String = ""
    ): Long = dao.insertCustomPhrase(
        CustomPhraseEntity(
            categoryName = categoryName,
            portugueseText = portugueseText,
            cachedTargetLangCode = targetLangCode,
            cachedTranslatedText = translatedText
        )
    )

    suspend fun updateCustomPhraseTranslation(id: Long, langCode: String, translated: String) =
        dao.updateCustomPhraseTranslation(id, langCode, translated)

    suspend fun setCustomPhraseFavorite(id: Long, favorite: Boolean) =
        dao.setCustomPhraseFavorite(id, favorite)

    suspend fun deleteCustomPhrase(id: Long) = dao.deleteCustomPhrase(id)
}
