package com.example.data.model

import java.util.Locale

data class SupportedLanguage(
    val code: String,
    val speechTag: String,
    val namePt: String,
    val nativeName: String,
    val flag: String,
    val testSample: String
) {
    val locale: Locale
        get() = Locale.forLanguageTag(speechTag)

    companion object {
        val PORTUGUESE = SupportedLanguage(
            code = "pt",
            speechTag = "pt-BR",
            namePt = "Português",
            nativeName = "Português (Brasil)",
            flag = "🇧🇷",
            testSample = "Olá! Bom dia. Tudo bem com você? Estou usando o Tradutor de Voz."
        )
        val ENGLISH = SupportedLanguage(
            code = "en",
            speechTag = "en-US",
            namePt = "Inglês",
            nativeName = "English",
            flag = "🇺🇸",
            testSample = "Hello! Good morning. Where is the nearest hotel?"
        )
        val SPANISH = SupportedLanguage(
            code = "es",
            speechTag = "es-ES",
            namePt = "Espanhol",
            nativeName = "Español",
            flag = "🇪🇸",
            testSample = "¡Hola! Buenos días. ¿Dónde está el hotel más cercano?"
        )
        val FRENCH = SupportedLanguage(
            code = "fr",
            speechTag = "fr-FR",
            namePt = "Francês",
            nativeName = "Français",
            flag = "🇫🇷",
            testSample = "Bonjour ! Où se trouve l'hôtel le plus proche ?"
        )
        val ITALIAN = SupportedLanguage(
            code = "it",
            speechTag = "it-IT",
            namePt = "Italiano",
            nativeName = "Italiano",
            flag = "🇮🇹",
            testSample = "Ciao! Buongiorno. Dov'è l'hotel più vicino?"
        )
        val GERMAN = SupportedLanguage(
            code = "de",
            speechTag = "de-DE",
            namePt = "Alemão",
            nativeName = "Deutsch",
            flag = "🇩🇪",
            testSample = "Hallo! Guten Morgen. Wo ist das nächste Hotel?"
        )
        val JAPANESE = SupportedLanguage(
            code = "ja",
            speechTag = "ja-JP",
            namePt = "Japonês",
            nativeName = "日本語",
            flag = "🇯🇵",
            testSample = "こんにちは。一番近いホテルはどこですか？"
        )
        val KOREAN = SupportedLanguage(
            code = "ko",
            speechTag = "ko-KR",
            namePt = "Coreano",
            nativeName = "한국어",
            flag = "🇰🇷",
            testSample = "안녕하세요. 가장 가까운 호텔이 어디에 있나요?"
        )
        val CHINESE = SupportedLanguage(
            code = "zh",
            speechTag = "zh-CN",
            namePt = "Chinês",
            nativeName = "中文",
            flag = "🇨🇳",
            testSample = "你好！请问最近的酒店在哪里？"
        )
        val ARABIC = SupportedLanguage(
            code = "ar",
            speechTag = "ar-SA",
            namePt = "Árabe",
            nativeName = "العربية",
            flag = "🇸🇦",
            testSample = "مرحباً! أين يقع أقرب فندق؟"
        )
        val RUSSIAN = SupportedLanguage(
            code = "ru",
            speechTag = "ru-RU",
            namePt = "Russo",
            nativeName = "Русский",
            flag = "🇷🇺",
            testSample = "Здравствуйте! Где находится ближайший отель?"
        )
        val DUTCH = SupportedLanguage(
            code = "nl",
            speechTag = "nl-NL",
            namePt = "Holandês",
            nativeName = "Nederlands",
            flag = "🇳🇱",
            testSample = "Hallo! Goedemorgen. Waar is het dichtstbijzijnde hotel?"
        )
        val TURKISH = SupportedLanguage(
            code = "tr",
            speechTag = "tr-TR",
            namePt = "Turco",
            nativeName = "Türkçe",
            flag = "🇹🇷",
            testSample = "Merhaba! En yakın otel nerede?"
        )
        val HINDI = SupportedLanguage(
            code = "hi",
            speechTag = "hi-IN",
            namePt = "Hindi",
            nativeName = "हिन्दी",
            flag = "🇮🇳",
            testSample = "नमस्ते! सबसे नज़दीकी होटल कहाँ है?"
        )
        val POLISH = SupportedLanguage(
            code = "pl",
            speechTag = "pl-PL",
            namePt = "Polonês",
            nativeName = "Polski",
            flag = "🇵🇱",
            testSample = "Dzień dobry! Gdzie jest najbliższy hotel?"
        )
        val SWEDISH = SupportedLanguage(
            code = "sv",
            speechTag = "sv-SE",
            namePt = "Sueco",
            nativeName = "Svenska",
            flag = "🇸🇪",
            testSample = "Hej! God morgon. Var ligger närmaste hotell?"
        )

        val ALL: List<SupportedLanguage> = listOf(
            PORTUGUESE,
            ENGLISH,
            SPANISH,
            FRENCH,
            ITALIAN,
            GERMAN,
            JAPANESE,
            KOREAN,
            CHINESE,
            ARABIC,
            RUSSIAN,
            DUTCH,
            TURKISH,
            HINDI,
            POLISH,
            SWEDISH
        )

        fun byCode(code: String): SupportedLanguage =
            ALL.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}
