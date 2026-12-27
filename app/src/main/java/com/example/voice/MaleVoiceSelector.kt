package com.example.voice

import android.speech.tts.Voice
import com.example.data.model.MaleVoiceStatus
import com.example.data.model.SupportedLanguage
import java.util.Locale

data class MaleVoiceSelection(
    val voice: Voice?,
    val status: MaleVoiceStatus
)

/**
 * Seleciona automaticamente a voz MASCULINA do aparelho para cada idioma.
 * Caso o idioma não possua voz masculina instalada, escolhe a voz disponível mais grave,
 * ajusta o tom para mais grave (sem distorcer) e informa claramente ao usuário onde baixar
 * a voz masculina nas configurações do Android.
 */
object MaleVoiceSelector {

    private val strongMaleTokens = listOf(
        "male", "-man", "_man", "homem", "masculin", "homme", "hombre", "uomo", "mann",
        // Códigos comuns de vozes masculinas do Google TTS (Android Speech Services)
        "-iom-", "-iol-", "-iog-", "-rjd-", "-tpd-", "-tpc-", "-rjs-", "-gba-",
        "-ptd-", "-pte-", "-esd-", "-esf-", "-frd-", "-frb-", "-itd-", "-ded-",
        "-deb-", "-jad-", "-kod-", "-zhd-", "-ard-", "-rud-", "-nld-", "-trd-",
        "-hid-", "-pld-", "-svd-",
        "pt-br-x-pte", "pt-br-x-ptd", "pt-pt-x-jmn",
        "en-us-x-iol", "en-us-x-iom", "en-us-x-tpd", "en-us-x-tpc",
        "en-gb-x-rjs", "en-gb-x-gbd",
        "es-es-x-eed", "es-us-x-esd", "es-us-x-esf",
        "fr-fr-x-frb", "fr-fr-x-frd",
        "it-it-x-itd", "it-it-x-kda",
        "de-de-x-deb", "de-de-x-nfh",
        "ja-jp-x-jac", "ja-jp-x-jad",
        "ko-kr-x-kod", "ko-kr-x-koc",
        "cmn-cn-x-ccc", "cmn-cn-x-ccd",
        "ar-xa-x-arc", "ar-xa-x-ard",
        "ru-ru-x-rud", "ru-ru-x-ruf",
        "nl-nl-x-nld", "tr-tr-x-trd",
        "hi-in-x-hid", "hi-in-x-hie",
        "pl-pl-x-pld", "sv-se-x-svd",
        // Nomes clássicos de vozes masculinas (Samsung / RHVoice / eSpeak / Nuance)
        "daniel", "jorge", "diego", "carlos", "felipe", "ricardo", "lucas",
        "matthew", "joey", "brian", "russell", "arthur", "thomas", "nicolas",
        "giorgio", "luca", "hans", "marcus", "stefan", "kenji", "takumi",
        "minho", "yuri", "pavel", "ahmet", "piotr", "oskar", "willem",
        "tariq", "majed", "rishi", "prabhat", "fred", "alex", "tom", "david", "mark", "guy"
    )

    private val strongFemaleTokens = listOf(
        "female", "woman", "girl", "mulher", "feminin", "femme", "mujer", "donna", "frau",
        "en-us-x-sfg", "en-us-x-iob", "en-us-x-tpf", "en-us-x-tpe", "en-us-x-sfu",
        "pt-br-x-afs", "pt-br-x-ptf",
        "es-es-x-eea", "es-es-x-eec", "es-us-x-sfb",
        "fr-fr-x-vlf", "fr-fr-x-fra",
        "it-it-x-itb", "it-it-x-itc",
        "de-de-x-dea", "de-de-x-deg",
        "ja-jp-x-jab", "ko-kr-x-kob", "cmn-cn-x-cca",
        "maria", "luciana", "fernanda", "camila", "sofia", "carmen", "helena",
        "samantha", "karen", "victoria", "amelie", "alice", "anna", "kyoko",
        "yuna", "ting", "mei", "linda", "zoe", "sarah", "laura", "katja", "eva"
    )

    fun selectBestMaleVoice(
        voices: Set<Voice>?,
        language: SupportedLanguage,
        requestedPitch: Float
    ): MaleVoiceSelection {
        val safePitch = requestedPitch.coerceIn(0.65f, 1.0f)
        if (voices.isNullOrEmpty()) {
            return MaleVoiceSelection(
                voice = null,
                status = MaleVoiceStatus(
                    languageCode = language.code,
                    languageName = language.namePt,
                    selectedVoiceName = null,
                    isConfirmedMale = false,
                    isAvailable = false,
                    appliedPitch = minOf(safePitch, 0.80f),
                    messagePt = "Nenhuma voz instalada foi detectada para ${language.namePt}. Baixe o pacote de voz nas configurações do Android."
                )
            )
        }

        val matching = voices.filter { voice ->
            val vl = voice.locale ?: return@filter false
            vl.language.equals(language.code, ignoreCase = true) ||
                (language.code == "zh" && vl.language.equals("cmn", ignoreCase = true))
        }

        if (matching.isEmpty()) {
            return MaleVoiceSelection(
                voice = null,
                status = MaleVoiceStatus(
                    languageCode = language.code,
                    languageName = language.namePt,
                    selectedVoiceName = null,
                    isConfirmedMale = false,
                    isAvailable = false,
                    appliedPitch = minOf(safePitch, 0.80f),
                    messagePt = "O idioma ${language.namePt} não está instalado no leitor de voz do celular. Abra Ajustes de Voz para baixar uma voz masculina."
                )
            )
        }

        val scored = matching.map { voice ->
            val key = buildVoiceSignature(voice)
            val isExplicitMale = strongMaleTokens.any { key.contains(it) } &&
                strongFemaleTokens.none { key.contains(it) }
            val isExplicitFemale = strongFemaleTokens.any { key.contains(it) } && !isExplicitMale
            val prefersLocal = if (!voice.isNetworkConnectionRequired) 40 else 0
            val exactCountry = if (voice.locale.country.equals(language.locale.country, ignoreCase = true)) 25 else 0
            val qualityBoost = voice.quality / 10
            val genderScore = when {
                isExplicitMale -> 1000
                !isExplicitFemale -> 200
                else -> 0
            }
            Triple(voice, isExplicitMale, genderScore + prefersLocal + exactCountry + qualityBoost)
        }.sortedByDescending { it.third }

        val best = scored.first()
        val chosenVoice = best.first
        val confirmedMale = best.second

        return if (confirmedMale) {
            MaleVoiceSelection(
                voice = chosenVoice,
                status = MaleVoiceStatus(
                    languageCode = language.code,
                    languageName = language.namePt,
                    selectedVoiceName = formatReadableVoiceName(chosenVoice),
                    isConfirmedMale = true,
                    isAvailable = true,
                    appliedPitch = safePitch,
                    messagePt = "Voz masculina ativa para ${language.namePt}."
                )
            )
        } else {
            val deeperPitch = minOf(safePitch, 0.78f)
            MaleVoiceSelection(
                voice = chosenVoice,
                status = MaleVoiceStatus(
                    languageCode = language.code,
                    languageName = language.namePt,
                    selectedVoiceName = formatReadableVoiceName(chosenVoice),
                    isConfirmedMale = false,
                    isAvailable = true,
                    appliedPitch = deeperPitch,
                    messagePt = "Não encontramos uma voz masculina instalada para ${language.namePt}. Ajustamos o tom mais grave possível. Para voz masculina real, baixe em Ajustes → Texto para fala → ${language.namePt}."
                )
            )
        }
    }

    private fun buildVoiceSignature(voice: Voice): String {
        val features = voice.features?.joinToString(" ") ?: ""
        return "${voice.name} $features".lowercase(Locale.ROOT)
    }

    private fun formatReadableVoiceName(voice: Voice): String {
        val clean = voice.name
            .replace("-network", " (online)")
            .replace("-local", "")
        return clean.take(36)
    }
}
