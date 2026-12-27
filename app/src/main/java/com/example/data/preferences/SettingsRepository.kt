package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppSettings
import com.example.data.model.SupportedLanguage
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.translatorDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tradutor_settings"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val OWNER_LANG = stringPreferencesKey("owner_lang")
        val PARTNER_LANG = stringPreferencesKey("partner_lang")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val VOICE_PITCH = floatPreferencesKey("voice_pitch")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak")
        val MIRROR_PARTNER = booleanPreferencesKey("mirror_partner")
        val FAVORITE_PHRASE_IDS = stringPreferencesKey("favorite_phrase_ids")
    }

    val settings: Flow<AppSettings> = context.translatorDataStore.data
        .catch { ex ->
            if (ex is IOException) emit(emptyPreferences()) else emit(emptyPreferences())
        }
        .map { prefs ->
            AppSettings(
                themeMode = ThemeMode.fromName(prefs[Keys.THEME_MODE]),
                ownerLangCode = prefs[Keys.OWNER_LANG] ?: SupportedLanguage.PORTUGUESE.code,
                partnerLangCode = prefs[Keys.PARTNER_LANG] ?: SupportedLanguage.ENGLISH.code,
                speechRate = (prefs[Keys.SPEECH_RATE] ?: 0.95f).coerceIn(0.6f, 1.4f),
                voicePitch = (prefs[Keys.VOICE_PITCH] ?: 0.84f).coerceIn(0.65f, 1.05f),
                autoSpeak = prefs[Keys.AUTO_SPEAK] ?: true,
                mirrorPartnerSide = prefs[Keys.MIRROR_PARTNER] ?: true
            )
        }

    val favoriteBuiltInPhraseIds: Flow<Set<String>> = context.translatorDataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            prefs[Keys.FAVORITE_PHRASE_IDS]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toSet()
                ?: emptySet()
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.translatorDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguagePair(ownerCode: String, partnerCode: String) {
        context.translatorDataStore.edit {
            it[Keys.OWNER_LANG] = ownerCode
            it[Keys.PARTNER_LANG] = partnerCode
        }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.translatorDataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.6f, 1.4f) }
    }

    suspend fun setVoicePitch(pitch: Float) {
        context.translatorDataStore.edit { it[Keys.VOICE_PITCH] = pitch.coerceIn(0.65f, 1.05f) }
    }

    suspend fun setAutoSpeak(enabled: Boolean) {
        context.translatorDataStore.edit { it[Keys.AUTO_SPEAK] = enabled }
    }

    suspend fun setMirrorPartnerSide(enabled: Boolean) {
        context.translatorDataStore.edit { it[Keys.MIRROR_PARTNER] = enabled }
    }

    suspend fun toggleBuiltInPhraseFavorite(phraseId: String) {
        context.translatorDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_PHRASE_IDS]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toMutableSet()
                ?: mutableSetOf()
            if (!current.add(phraseId)) {
                current.remove(phraseId)
            }
            prefs[Keys.FAVORITE_PHRASE_IDS] = current.joinToString(",")
        }
    }
}
