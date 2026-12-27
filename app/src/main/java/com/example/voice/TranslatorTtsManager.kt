package com.example.voice

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.model.MaleVoiceStatus
import com.example.data.model.SupportedLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class TranslatorTtsManager(private val context: Context) {

    private var tts: TextToSpeech? = null

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _activeUtteranceId = MutableStateFlow<String?>(null)
    val activeUtteranceId: StateFlow<String?> = _activeUtteranceId.asStateFlow()

    private val _initError = MutableStateFlow<String?>(null)
    val initError: StateFlow<String?> = _initError.asStateFlow()

    private val _lastVoiceStatus = MutableStateFlow<MaleVoiceStatus?>(null)
    val lastVoiceStatus: StateFlow<MaleVoiceStatus?> = _lastVoiceStatus.asStateFlow()

    init {
        initEngine()
    }

    private fun initEngine() {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    _isReady.value = true
                    _initError.value = null
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _isSpeaking.value = true
                            _activeUtteranceId.value = utteranceId
                        }

                        override fun onDone(utteranceId: String?) {
                            _isSpeaking.value = false
                            _activeUtteranceId.value = null
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _isSpeaking.value = false
                            _activeUtteranceId.value = null
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            _isSpeaking.value = false
                            _activeUtteranceId.value = null
                        }
                    })
                } else {
                    _isReady.value = false
                    _initError.value = "A voz em áudio não pôde ser iniciada neste aparelho. As traduções escritas continuam funcionando."
                }
            }
        } catch (_: Exception) {
            _isReady.value = false
            _initError.value = "Leitor de voz indisponível neste aparelho."
        }
    }

    fun inspectMaleVoice(language: SupportedLanguage, preferredPitch: Float): MaleVoiceStatus {
        val engine = tts
        if (engine == null || !_isReady.value) {
            return MaleVoiceStatus(
                languageCode = language.code,
                languageName = language.namePt,
                selectedVoiceName = null,
                isConfirmedMale = false,
                isAvailable = false,
                appliedPitch = preferredPitch,
                messagePt = "Aguardando inicialização da voz do aparelho."
            )
        }
        val voices = try {
            engine.voices
        } catch (_: Exception) {
            null
        }
        return MaleVoiceSelector.selectBestMaleVoice(voices, language, preferredPitch).status
    }

    fun speak(
        text: String,
        language: SupportedLanguage,
        speechRate: Float,
        preferredPitch: Float,
        utteranceTag: String = UUID.randomUUID().toString()
    ): MaleVoiceStatus? {
        val clean = text.trim()
        if (clean.isEmpty()) return null
        val engine = tts
        if (engine == null || !_isReady.value) {
            _initError.value = "A voz em áudio ainda não está pronta neste aparelho."
            return null
        }

        return try {
            val voices = try {
                engine.voices
            } catch (_: Exception) {
                null
            }
            val selection = MaleVoiceSelector.selectBestMaleVoice(voices, language, preferredPitch)
            _lastVoiceStatus.value = selection.status

            engine.stop()
            val localeResult = engine.setLanguage(language.locale)
            if (localeResult == TextToSpeech.LANG_MISSING_DATA || localeResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                val missing = selection.status.copy(
                    isAvailable = false,
                    messagePt = "Pacote de voz para ${language.namePt} não instalado. Baixe em Ajustes → Texto para fala."
                )
                _lastVoiceStatus.value = missing
                return missing
            }

            if (selection.voice != null) {
                try {
                    engine.voice = selection.voice
                } catch (_: Exception) {
                    // Mantém idioma já configurado
                }
            }

            engine.setSpeechRate(speechRate.coerceIn(0.6f, 1.4f))
            engine.setPitch(selection.status.appliedPitch.coerceIn(0.65f, 1.0f))

            val params = Bundle().apply {
                putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceTag)
            }
            _isSpeaking.value = true
            _activeUtteranceId.value = utteranceTag
            engine.speak(clean, TextToSpeech.QUEUE_FLUSH, params, utteranceTag)
            selection.status
        } catch (_: Exception) {
            _isSpeaking.value = false
            _activeUtteranceId.value = null
            _initError.value = "Falha ao reproduzir áudio neste idioma."
            null
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _isSpeaking.value = false
        _activeUtteranceId.value = null
    }

    fun openTtsSettings(): Boolean {
        return try {
            val intent = Intent("com.android.settings.TTS_SETTINGS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            try {
                val fallback = Intent(android.provider.Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        _isReady.value = false
        _isSpeaking.value = false
        _activeUtteranceId.value = null
    }
}
