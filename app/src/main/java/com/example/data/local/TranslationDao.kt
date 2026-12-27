package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TranslationDao {
    @Query("SELECT * FROM translation_history ORDER BY timestamp DESC")
    fun observeHistory(): Flow<List<TranslationHistoryEntity>>

    @Query("SELECT * FROM translation_history WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun observeFavorites(): Flow<List<TranslationHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entity: TranslationHistoryEntity): Long

    @Query("UPDATE translation_history SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("DELETE FROM translation_history WHERE id = :id")
    suspend fun deleteHistoryById(id: Long)

    @Query("DELETE FROM translation_history WHERE isFavorite = 0")
    suspend fun clearNonFavorites()

    @Query("DELETE FROM translation_history")
    suspend fun clearAllHistory()

    @Query("SELECT * FROM custom_phrases ORDER BY createdAt DESC")
    fun observeCustomPhrases(): Flow<List<CustomPhraseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomPhrase(entity: CustomPhraseEntity): Long

    @Query("UPDATE custom_phrases SET cachedTargetLangCode = :langCode, cachedTranslatedText = :translated WHERE id = :id")
    suspend fun updateCustomPhraseTranslation(id: Long, langCode: String, translated: String)

    @Query("UPDATE custom_phrases SET isFavorite = :favorite WHERE id = :id")
    suspend fun setCustomPhraseFavorite(id: Long, favorite: Boolean)

    @Query("DELETE FROM custom_phrases WHERE id = :id")
    suspend fun deleteCustomPhrase(id: Long)
}
