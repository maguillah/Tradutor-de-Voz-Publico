package com.example.data.model

enum class ThemeMode(val labelPt: String) {
    SYSTEM("Celular"),
    LIGHT("Claro"),
    DARK("Escuro");

    companion object {
        fun fromName(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

enum class AppTab(val labelPt: String) {
    CONVERSATION("Conversa"),
    QUICK("Rápido"),
    PHRASES("Frases"),
    HISTORY("Histórico")
}

enum class SpeakerSide {
    OWNER,
    PARTNER
}

enum class VoicePhase {
    IDLE,
    LISTENING,
    TRANSLATING,
    SPEAKING
}

data class ConversationEntry(
    val id: Long,
    val side: SpeakerSide,
    val sourceLangCode: String,
    val targetLangCode: String,
    val originalText: String,
    val translatedText: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val isOfflinePhrase: Boolean = false
)

data class MaleVoiceStatus(
    val languageCode: String,
    val languageName: String,
    val selectedVoiceName: String?,
    val isConfirmedMale: Boolean,
    val isAvailable: Boolean,
    val appliedPitch: Float,
    val messagePt: String
)

enum class TravelCategory(val labelPt: String) {
    ALL("Todas"),
    GREETING("Cumprimento"),
    HOTEL("Hotel"),
    FOOD("Comida"),
    TRANSPORT("Transporte"),
    SHOPPING("Compras"),
    HELP("Pedir ajuda"),
    EMERGENCY("Emergência"),
    BATHROOM("Banheiro"),
    PRICE("Quanto custa"),
    DIRECTIONS("Direções")
}

data class TravelPhraseItem(
    val id: String,
    val category: TravelCategory,
    val portuguese: String,
    val translations: Map<String, String>,
    val isCustom: Boolean = false,
    val isFavorite: Boolean = false
) {
    fun textFor(langCode: String): String =
        translations[langCode] ?: portuguese
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val ownerLangCode: String = SupportedLanguage.PORTUGUESE.code,
    val partnerLangCode: String = SupportedLanguage.ENGLISH.code,
    val speechRate: Float = 0.95f,
    val voicePitch: Float = 0.84f,
    val autoSpeak: Boolean = true,
    val mirrorPartnerSide: Boolean = true
)

data class FullscreenDisplayData(
    val text: String,
    val language: SupportedLanguage,
    val originalText: String? = null
)
