package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.example.data.model.SupportedLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TranslatorSpeechManager(private val context: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _partialText = MutableStateFlow("")
    val partialText: StateFlow<String> = _partialText.asStateFlow()

    private val _rmsLevel = MutableStateFlow(0f)
    val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var onFinalResultCallback: ((String) -> Unit)? = null

    fun isAvailable(): Boolean {
        return try {
            SpeechRecognizer.isRecognitionAvailable(context)
        } catch (_: Exception) {
            false
        }
    }

    fun startListening(
        language: SupportedLanguage,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        mainHandler.post {
            if (!isAvailable()) {
                val msg = "Reconhecimento de voz indisponível neste aparelho. Use a digitação como alternativa."
                _errorMessage.value = msg
                _isListening.value = false
                onError(msg)
                return@post
            }

            destroyRecognizerInternal()
            _partialText.value = ""
            _errorMessage.value = null
            _rmsLevel.value = 0f
            onFinalResultCallback = onResult

            try {
                val sr = SpeechRecognizer.createSpeechRecognizer(context.applicationContext)
                recognizer = sr
                sr.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _isListening.value = true
                    }

                    override fun onBeginningOfSpeech() {
                        _isListening.value = true
                    }

                    override fun onRmsChanged(rmsdB: Float) {
                        val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                        _rmsLevel.value = normalized
                    }

                    override fun onBufferReceived(buffer: ByteArray?) = Unit

                    override fun onEndOfSpeech() {
                        _rmsLevel.value = 0f
                    }

                    override fun onError(error: Int) {
                        _isListening.value = false
                        _rmsLevel.value = 0f
                        val message = mapErrorToPortuguese(error, language.namePt)
                        _errorMessage.value = message
                        if (error != SpeechRecognizer.ERROR_CLIENT) {
                            onError(message)
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        _isListening.value = false
                        _rmsLevel.value = 0f
                        val list = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = list?.firstOrNull()?.trim().orEmpty()
                        if (text.isNotEmpty()) {
                            _partialText.value = text
                            onFinalResultCallback?.invoke(text)
                        } else {
                            val msg = "Não consegui entender sua fala. Tente falar mais perto do microfone ou digite."
                            _errorMessage.value = msg
                            onError(msg)
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val list = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = list?.firstOrNull()?.trim().orEmpty()
                        if (text.isNotEmpty()) {
                            _partialText.value = text
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) = Unit
                })

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.speechTag)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language.speechTag)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                    putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
                }
                _isListening.value = true
                sr.startListening(intent)
            } catch (_: Exception) {
                _isListening.value = false
                val msg = "Não foi possível abrir o microfone agora. Use a digitação abaixo."
                _errorMessage.value = msg
                onError(msg)
            }
        }
    }

    fun stopListening() {
        mainHandler.post {
            try {
                recognizer?.stopListening()
            } catch (_: Exception) {
            }
            _isListening.value = false
            _rmsLevel.value = 0f
        }
    }

    fun cancel() {
        mainHandler.post {
            destroyRecognizerInternal()
            _isListening.value = false
            _partialText.value = ""
            _rmsLevel.value = 0f
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    private fun destroyRecognizerInternal() {
        try {
            recognizer?.cancel()
            recognizer?.destroy()
        } catch (_: Exception) {
        }
        recognizer = null
    }

    fun release() {
        mainHandler.post {
            destroyRecognizerInternal()
            _isListening.value = false
            _rmsLevel.value = 0f
        }
    }

    private fun mapErrorToPortuguese(error: Int, languageName: String): String = when (error) {
        SpeechRecognizer.ERROR_NO_MATCH -> "Não ouvi nenhuma frase. Toque novamente ou digite."
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Tempo esgotado sem fala. Toque no microfone para tentar de novo."
        SpeechRecognizer.ERROR_AUDIO -> "Erro ao capturar áudio do microfone. Tente novamente ou digite."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permissão de microfone necessária para ouvir sua fala."
        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
            "O reconhecimento de voz precisa de internet neste aparelho. Use a digitação ou frases salvas."
        SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED, SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
            "O reconhecimento de voz para $languageName não está disponível no aparelho. Use a digitação."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "O microfone está ocupado. Aguarde um segundo e tente novamente."
        SpeechRecognizer.ERROR_SERVER -> "Serviço de voz indisponível agora. Use a digitação abaixo."
        else -> "Não foi possível usar a voz agora. Use a digitação como alternativa."
    }
}
