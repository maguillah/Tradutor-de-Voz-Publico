package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.CustomPhraseEntity
import com.example.data.local.HistoryRepository
import com.example.data.local.TranslationHistoryEntity
import com.example.data.model.AppSettings
import com.example.data.model.AppTab
import com.example.data.model.ConversationEntry
import com.example.data.model.FullscreenDisplayData
import com.example.data.model.MaleVoiceStatus
import com.example.data.model.SpeakerSide
import com.example.data.model.SupportedLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.TravelCategory
import com.example.data.model.TravelPhraseItem
import com.example.data.model.VoicePhase
import com.example.data.network.TranslationOutcome
import com.example.data.network.TranslationService
import com.example.data.phrases.TravelPhrasesCatalog
import com.example.data.preferences.SettingsRepository
import com.example.voice.TranslatorSpeechManager
import com.example.voice.TranslatorTtsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuickTranslateState(
    val inputText: String = "",
    val translatedText: String = "",
    val providerLabel: String = "",
    val isOfflineResult: Boolean = false,
    val lastHistoryId: Long? = null,
    val isFavorite: Boolean = false,
    val isTranslating: Boolean = false
)

data class TranslatorUiState(
    val activeTab: AppTab = AppTab.CONVERSATION,
    val settings: AppSettings = AppSettings(),
    val ownerPhase: VoicePhase = VoicePhase.IDLE,
    val partnerPhase: VoicePhase = VoicePhase.IDLE,
    val activeSpeakerSide: SpeakerSide? = null,
    val isListeningQuick: Boolean = false,
    val isSpeaking: Boolean = false,
    val partialTranscript: String = "",
    val micRmsLevel: Float = 0f,
    val isOnline: Boolean = true,
    val isSpeechAvailable: Boolean = true,
    val isTtsReady: Boolean = false,
    val conversationMessages: List<ConversationEntry> = emptyList(),
    val latestOwnerDisplayText: String = "",
    val latestPartnerDisplayText: String = "",
    val latestOwnerOriginal: String = "",
    val latestPartnerOriginal: String = "",
    val quickState: QuickTranslateState = QuickTranslateState(),
    val selectedCategory: TravelCategory = TravelCategory.ALL,
    val historyFilterFavoritesOnly: Boolean = false,
    val historySearchQuery: String = "",
    val bannerMessage: String? = null,
    val voiceWarningStatus: MaleVoiceStatus? = null,
    val showSettingsSheet: Boolean = false,
    val fullscreenData: FullscreenDisplayData? = null,
    val allLanguageVoiceStatuses: List<MaleVoiceStatus> = emptyList()
) {
    val ownerLanguage: SupportedLanguage get() = SupportedLanguage.byCode(settings.ownerLangCode)
    val partnerLanguage: SupportedLanguage get() = SupportedLanguage.byCode(settings.partnerLangCode)
}

class TranslatorViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepo = SettingsRepository(application)
    private val database = AppDatabase.getInstance(application)
    private val historyRepo = HistoryRepository(database.translationDao())
    private val translationService = TranslationService(application)
    private val ttsManager = TranslatorTtsManager(application)
    private val speechManager = TranslatorSpeechManager(application)

    private val _uiState = MutableStateFlow(
        TranslatorUiState(
            isOnline = translationService.isOnline(),
            isSpeechAvailable = speechManager.isAvailable()
        )
    )
    val uiState: StateFlow<TranslatorUiState> = _uiState.asStateFlow()

    val historyItems: StateFlow<List<TranslationHistoryEntity>> = historyRepo.history
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteHistoryItems: StateFlow<List<TranslationHistoryEntity>> = historyRepo.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val travelPhrases: StateFlow<List<TravelPhraseItem>> = combine(
        historyRepo.customPhrases,
        settingsRepo.favoriteBuiltInPhraseIds,
        settingsRepo.settings
    ) { customEntities: List<CustomPhraseEntity>, favIds: Set<String>, settings: AppSettings ->
        val customItems = customEntities.map { entity ->
            val category = TravelCategory.entries.firstOrNull { it.name == entity.categoryName }
                ?: TravelCategory.GREETING
            val map = if (entity.cachedTranslatedText.isNotBlank()) {
                mapOf(
                    "pt" to entity.portugueseText,
                    entity.cachedTargetLangCode to entity.cachedTranslatedText
                )
            } else {
                mapOf("pt" to entity.portugueseText)
            }
            TravelPhraseItem(
                id = "custom_${entity.id}",
                category = category,
                portuguese = entity.portugueseText,
                translations = map,
                isCustom = true,
                isFavorite = entity.isFavorite
            )
        }
        val builtInItems = TravelPhrasesCatalog.allBuiltIn.map { item ->
            item.copy(isFavorite = favIds.contains(item.id))
        }
        customItems + builtInItems
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TravelPhrasesCatalog.allBuiltIn)

    init {
        observeSettings()
        observeVoiceEngines()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            settingsRepo.settings.collect { settings ->
                _uiState.update { state ->
                    state.copy(settings = settings)
                }
                refreshMaleVoiceStatuses(settings.voicePitch)
            }
        }
    }

    private fun observeVoiceEngines() {
        viewModelScope.launch {
            ttsManager.isReady.collect { ready ->
                _uiState.update { it.copy(isTtsReady = ready) }
                if (ready) {
                    refreshMaleVoiceStatuses(_uiState.value.settings.voicePitch)
                }
            }
        }
        viewModelScope.launch {
            ttsManager.isSpeaking.collect { speaking ->
                _uiState.update { state ->
                    val ownerP = if (!speaking && state.ownerPhase == VoicePhase.SPEAKING) VoicePhase.IDLE else state.ownerPhase
                    val partnerP = if (!speaking && state.partnerPhase == VoicePhase.SPEAKING) VoicePhase.IDLE else state.partnerPhase
                    state.copy(
                        isSpeaking = speaking,
                        ownerPhase = ownerP,
                        partnerPhase = partnerP
                    )
                }
            }
        }
        viewModelScope.launch {
            ttsManager.initError.collect { err ->
                if (!err.isNullOrBlank()) {
                    _uiState.update { it.copy(bannerMessage = err) }
                }
            }
        }
        viewModelScope.launch {
            speechManager.partialText.collect { partial ->
                _uiState.update { it.copy(partialTranscript = partial) }
            }
        }
        viewModelScope.launch {
            speechManager.rmsLevel.collect { rms ->
                _uiState.update { it.copy(micRmsLevel = rms) }
            }
        }
    }

    fun refreshConnectivity() {
        _uiState.update {
            it.copy(
                isOnline = translationService.isOnline(),
                isSpeechAvailable = speechManager.isAvailable()
            )
        }
    }

    fun refreshMaleVoiceStatuses(pitch: Float = _uiState.value.settings.voicePitch) {
        if (!_uiState.value.isTtsReady) return
        val statuses = SupportedLanguage.ALL.map { lang ->
            ttsManager.inspectMaleVoice(lang, pitch)
        }
        _uiState.update { state ->
            val currentTargetStatus = statuses.firstOrNull { it.languageCode == state.partnerLanguage.code }
            val warning = if (currentTargetStatus != null && !currentTargetStatus.isConfirmedMale) {
                currentTargetStatus
            } else {
                null
            }
            state.copy(
                allLanguageVoiceStatuses = statuses,
                voiceWarningStatus = warning
            )
        }
    }

    fun selectTab(tab: AppTab) {
        refreshConnectivity()
        _uiState.update { it.copy(activeTab = tab, bannerMessage = null) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepo.setThemeMode(mode) }
    }

    fun setOwnerLanguage(lang: SupportedLanguage) {
        val currentPartner = _uiState.value.partnerLanguage
        val newPartner = if (lang.code == currentPartner.code) _uiState.value.ownerLanguage.code else currentPartner.code
        viewModelScope.launch { settingsRepo.setLanguagePair(lang.code, newPartner) }
    }

    fun setPartnerLanguage(lang: SupportedLanguage) {
        val currentOwner = _uiState.value.ownerLanguage
        val newOwner = if (lang.code == currentOwner.code) _uiState.value.partnerLanguage.code else currentOwner.code
        viewModelScope.launch { settingsRepo.setLanguagePair(newOwner, lang.code) }
    }

    fun swapLanguages() {
        val owner = _uiState.value.settings.ownerLangCode
        val partner = _uiState.value.settings.partnerLangCode
        viewModelScope.launch {
            settingsRepo.setLanguagePair(partner, owner)
            _uiState.update {
                it.copy(
                    latestOwnerDisplayText = "",
                    latestPartnerDisplayText = "",
                    latestOwnerOriginal = "",
                    latestPartnerOriginal = ""
                )
            }
        }
    }

    fun setSpeechRate(rate: Float) {
        viewModelScope.launch { settingsRepo.setSpeechRate(rate) }
    }

    fun setVoicePitch(pitch: Float) {
        viewModelScope.launch { settingsRepo.setVoicePitch(pitch) }
    }

    fun setAutoSpeak(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setAutoSpeak(enabled) }
    }

    fun setMirrorPartnerSide(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setMirrorPartnerSide(enabled) }
    }

    fun setShowSettingsSheet(show: Boolean) {
        if (show) refreshMaleVoiceStatuses()
        _uiState.update { it.copy(showSettingsSheet = show) }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(bannerMessage = null) }
    }

    fun openTtsSettings() {
        val opened = ttsManager.openTtsSettings()
        if (!opened) {
            _uiState.update {
                it.copy(bannerMessage = "Abra Ajustes → Sistema → Idiomas → Saída de texto para fala para baixar vozes masculinas.")
            }
        }
    }

    fun testMaleVoice(language: SupportedLanguage) {
        val status = ttsManager.speak(
            text = language.testSample,
            language = language,
            speechRate = _uiState.value.settings.speechRate,
            preferredPitch = _uiState.value.settings.voicePitch
        )
        if (status != null && !status.isConfirmedMale) {
            _uiState.update { it.copy(voiceWarningStatus = status, bannerMessage = status.messagePt) }
        }
    }

    fun stopSpeaking() {
        ttsManager.stop()
        _uiState.update {
            it.copy(
                isSpeaking = false,
                ownerPhase = if (it.ownerPhase == VoicePhase.SPEAKING) VoicePhase.IDLE else it.ownerPhase,
                partnerPhase = if (it.partnerPhase == VoicePhase.SPEAKING) VoicePhase.IDLE else it.partnerPhase
            )
        }
    }

    fun speakText(text: String, language: SupportedLanguage, onSide: SpeakerSide? = null) {
        if (text.isBlank()) return
        stopListening()
        _uiState.update {
            it.copy(
                ownerPhase = if (onSide == SpeakerSide.OWNER) VoicePhase.SPEAKING else it.ownerPhase,
                partnerPhase = if (onSide == SpeakerSide.PARTNER) VoicePhase.SPEAKING else it.partnerPhase
            )
        }
        val status = ttsManager.speak(
            text = text,
            language = language,
            speechRate = _uiState.value.settings.speechRate,
            preferredPitch = _uiState.value.settings.voicePitch
        )
        if (status != null && !status.isConfirmedMale) {
            _uiState.update { it.copy(voiceWarningStatus = status) }
        }
    }

    fun startConversationListening(side: SpeakerSide) {
        stopSpeaking()
        refreshConnectivity()
        val sourceLang = if (side == SpeakerSide.OWNER) _uiState.value.ownerLanguage else _uiState.value.partnerLanguage

        _uiState.update {
            it.copy(
                activeSpeakerSide = side,
                isListeningQuick = false,
                ownerPhase = if (side == SpeakerSide.OWNER) VoicePhase.LISTENING else VoicePhase.IDLE,
                partnerPhase = if (side == SpeakerSide.PARTNER) VoicePhase.LISTENING else VoicePhase.IDLE,
                partialTranscript = "",
                bannerMessage = null
            )
        }

        speechManager.startListening(
            language = sourceLang,
            onResult = { spokenText ->
                translateForConversation(side, spokenText)
            },
            onError = { err ->
                _uiState.update {
                    it.copy(
                        activeSpeakerSide = null,
                        ownerPhase = VoicePhase.IDLE,
                        partnerPhase = VoicePhase.IDLE,
                        bannerMessage = err
                    )
                }
            }
        )
    }

    fun stopListening() {
        speechManager.cancel()
        _uiState.update {
            it.copy(
                activeSpeakerSide = null,
                isListeningQuick = false,
                ownerPhase = if (it.ownerPhase == VoicePhase.LISTENING) VoicePhase.IDLE else it.ownerPhase,
                partnerPhase = if (it.partnerPhase == VoicePhase.LISTENING) VoicePhase.IDLE else it.partnerPhase
            )
        }
    }

    fun translateForConversation(side: SpeakerSide, rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        val sourceLang = if (side == SpeakerSide.OWNER) _uiState.value.ownerLanguage else _uiState.value.partnerLanguage
        val targetLang = if (side == SpeakerSide.OWNER) _uiState.value.partnerLanguage else _uiState.value.ownerLanguage

        _uiState.update {
            it.copy(
                activeSpeakerSide = side,
                ownerPhase = if (side == SpeakerSide.OWNER) VoicePhase.TRANSLATING else VoicePhase.IDLE,
                partnerPhase = if (side == SpeakerSide.PARTNER) VoicePhase.TRANSLATING else VoicePhase.IDLE,
                partialTranscript = "",
                bannerMessage = null
            )
        }

        viewModelScope.launch {
            // Se estiver offline e for uma frase pronta conhecida, usa tradução offline real
            val offlineMatch = if (!translationService.isOnline() && sourceLang.code == "pt") {
                TravelPhrasesCatalog.findOfflineTranslation(text, targetLang.code)
            } else null

            val outcome = if (offlineMatch != null) {
                TranslationOutcome.Success(offlineMatch, "Frase salva offline")
            } else {
                translationService.translate(text, sourceLang.code, targetLang.code)
            }

            when (outcome) {
                is TranslationOutcome.Success -> {
                    val savedId = historyRepo.saveTranslation(
                        sourceLangCode = sourceLang.code,
                        targetLangCode = targetLang.code,
                        originalText = text,
                        translatedText = outcome.translatedText,
                        isFromPartner = side == SpeakerSide.PARTNER,
                        isOfflinePhrase = offlineMatch != null
                    )
                    val entry = ConversationEntry(
                        id = savedId,
                        side = side,
                        sourceLangCode = sourceLang.code,
                        targetLangCode = targetLang.code,
                        originalText = text,
                        translatedText = outcome.translatedText,
                        isOfflinePhrase = offlineMatch != null
                    )
                    val targetSide = if (side == SpeakerSide.OWNER) SpeakerSide.PARTNER else SpeakerSide.OWNER
                    _uiState.update { state ->
                        state.copy(
                            isOnline = translationService.isOnline(),
                            conversationMessages = (state.conversationMessages + entry).takeLast(40),
                            latestOwnerDisplayText = if (side == SpeakerSide.PARTNER) outcome.translatedText else state.latestOwnerDisplayText,
                            latestOwnerOriginal = if (side == SpeakerSide.OWNER) text else outcome.translatedText,
                            latestPartnerDisplayText = if (side == SpeakerSide.OWNER) outcome.translatedText else state.latestPartnerDisplayText,
                            latestPartnerOriginal = if (side == SpeakerSide.PARTNER) text else outcome.translatedText,
                            ownerPhase = if (targetSide == SpeakerSide.OWNER && state.settings.autoSpeak) VoicePhase.SPEAKING else VoicePhase.IDLE,
                            partnerPhase = if (targetSide == SpeakerSide.PARTNER && state.settings.autoSpeak) VoicePhase.SPEAKING else VoicePhase.IDLE
                        )
                    }
                    if (_uiState.value.settings.autoSpeak) {
                        val voiceStatus = ttsManager.speak(
                            text = outcome.translatedText,
                            language = targetLang,
                            speechRate = _uiState.value.settings.speechRate,
                            preferredPitch = _uiState.value.settings.voicePitch
                        )
                        if (voiceStatus != null && !voiceStatus.isConfirmedMale) {
                            _uiState.update { it.copy(voiceWarningStatus = voiceStatus) }
                        }
                    }
                }
                is TranslationOutcome.Error -> {
                    _uiState.update {
                        it.copy(
                            isOnline = !outcome.isOffline,
                            ownerPhase = VoicePhase.IDLE,
                            partnerPhase = VoicePhase.IDLE,
                            bannerMessage = outcome.messagePt
                        )
                    }
                }
            }
        }
    }

    // ---- MODO RÁPIDO ----

    fun updateQuickInput(text: String) {
        _uiState.update { it.copy(quickState = it.quickState.copy(inputText = text)) }
    }

    fun startQuickListening() {
        stopSpeaking()
        refreshConnectivity()
        val sourceLang = _uiState.value.ownerLanguage
        _uiState.update {
            it.copy(
                isListeningQuick = true,
                activeSpeakerSide = null,
                partialTranscript = "",
                bannerMessage = null
            )
        }
        speechManager.startListening(
            language = sourceLang,
            onResult = { spokenText ->
                _uiState.update {
                    it.copy(
                        isListeningQuick = false,
                        quickState = it.quickState.copy(inputText = spokenText)
                    )
                }
                translateQuickText(spokenText)
            },
            onError = { err ->
                _uiState.update {
                    it.copy(isListeningQuick = false, bannerMessage = err)
                }
            }
        )
    }

    fun translateQuickText(overrideText: String? = null) {
        val text = (overrideText ?: _uiState.value.quickState.inputText).trim()
        if (text.isEmpty()) return
        val sourceLang = _uiState.value.ownerLanguage
        val targetLang = _uiState.value.partnerLanguage

        _uiState.update {
            it.copy(
                bannerMessage = null,
                quickState = it.quickState.copy(
                    inputText = text,
                    isTranslating = true
                )
            )
        }

        viewModelScope.launch {
            val offlineMatch = if (!translationService.isOnline() && sourceLang.code == "pt") {
                TravelPhrasesCatalog.findOfflineTranslation(text, targetLang.code)
            } else null

            val outcome = if (offlineMatch != null) {
                TranslationOutcome.Success(offlineMatch, "Frase salva offline")
            } else {
                translationService.translate(text, sourceLang.code, targetLang.code)
            }

            when (outcome) {
                is TranslationOutcome.Success -> {
                    val id = historyRepo.saveTranslation(
                        sourceLangCode = sourceLang.code,
                        targetLangCode = targetLang.code,
                        originalText = text,
                        translatedText = outcome.translatedText,
                        isFromPartner = false,
                        isOfflinePhrase = offlineMatch != null
                    )
                    _uiState.update { state ->
                        state.copy(
                            isOnline = translationService.isOnline(),
                            quickState = state.quickState.copy(
                                translatedText = outcome.translatedText,
                                providerLabel = outcome.provider,
                                isOfflineResult = offlineMatch != null,
                                lastHistoryId = id,
                                isFavorite = false,
                                isTranslating = false
                            )
                        )
                    }
                    if (_uiState.value.settings.autoSpeak) {
                        speakText(outcome.translatedText, targetLang)
                    }
                }
                is TranslationOutcome.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            isOnline = !outcome.isOffline,
                            bannerMessage = outcome.messagePt,
                            quickState = state.quickState.copy(isTranslating = false)
                        )
                    }
                }
            }
        }
    }

    fun toggleQuickFavorite() {
        val id = _uiState.value.quickState.lastHistoryId ?: return
        val next = !_uiState.value.quickState.isFavorite
        viewModelScope.launch {
            historyRepo.setFavorite(id, next)
            _uiState.update { it.copy(quickState = it.quickState.copy(isFavorite = next)) }
        }
    }

    fun openFullscreen(text: String, language: SupportedLanguage, originalText: String? = null) {
        if (text.isBlank()) return
        _uiState.update {
            it.copy(
                fullscreenData = FullscreenDisplayData(
                    text = text,
                    language = language,
                    originalText = originalText
                )
            )
        }
    }

    fun closeFullscreen() {
        _uiState.update { it.copy(fullscreenData = null) }
    }

    // ---- FRASES DE VIAGEM ----

    fun selectCategory(category: TravelCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun playTravelPhrase(phrase: TravelPhraseItem) {
        val targetLang = _uiState.value.partnerLanguage
        val cached = phrase.translations[targetLang.code]
        if (!cached.isNullOrBlank()) {
            viewModelScope.launch {
                historyRepo.saveTranslation(
                    sourceLangCode = "pt",
                    targetLangCode = targetLang.code,
                    originalText = phrase.portuguese,
                    translatedText = cached,
                    isFromPartner = false,
                    isOfflinePhrase = true
                )
            }
            speakText(cached, targetLang)
            _uiState.update {
                it.copy(
                    latestPartnerDisplayText = cached,
                    latestOwnerOriginal = phrase.portuguese,
                    bannerMessage = null
                )
            }
        } else {
            // Frase personalizada ainda não traduzida para este idioma
            viewModelScope.launch {
                when (val outcome = translationService.translate(phrase.portuguese, "pt", targetLang.code)) {
                    is TranslationOutcome.Success -> {
                        if (phrase.isCustom) {
                            phrase.id.removePrefix("custom_").toLongOrNull()?.let { cid ->
                                historyRepo.updateCustomPhraseTranslation(cid, targetLang.code, outcome.translatedText)
                            }
                        }
                        historyRepo.saveTranslation(
                            sourceLangCode = "pt",
                            targetLangCode = targetLang.code,
                            originalText = phrase.portuguese,
                            translatedText = outcome.translatedText,
                            isFromPartner = false
                        )
                        speakText(outcome.translatedText, targetLang)
                        _uiState.update {
                            it.copy(
                                latestPartnerDisplayText = outcome.translatedText,
                                latestOwnerOriginal = phrase.portuguese
                            )
                        }
                    }
                    is TranslationOutcome.Error -> {
                        _uiState.update {
                            it.copy(isOnline = !outcome.isOffline, bannerMessage = outcome.messagePt)
                        }
                    }
                }
            }
        }
    }

    fun togglePhraseFavorite(phrase: TravelPhraseItem) {
        viewModelScope.launch {
            if (phrase.isCustom) {
                phrase.id.removePrefix("custom_").toLongOrNull()?.let { cid ->
                    historyRepo.setCustomPhraseFavorite(cid, !phrase.isFavorite)
                }
            } else {
                settingsRepo.toggleBuiltInPhraseFavorite(phrase.id)
            }
        }
    }

    fun addCustomPhrase(category: TravelCategory, portugueseText: String) {
        val clean = portugueseText.trim()
        if (clean.isEmpty()) return
        val targetLang = _uiState.value.partnerLanguage
        viewModelScope.launch {
            var translated = ""
            if (translationService.isOnline() && targetLang.code != "pt") {
                val res = translationService.translate(clean, "pt", targetLang.code)
                if (res is TranslationOutcome.Success) {
                    translated = res.translatedText
                }
            }
            historyRepo.addCustomPhrase(
                categoryName = if (category == TravelCategory.ALL) TravelCategory.GREETING.name else category.name,
                portugueseText = clean,
                targetLangCode = targetLang.code,
                translatedText = translated
            )
            _uiState.update {
                it.copy(
                    bannerMessage = if (translated.isNotBlank()) "Frase salva e traduzida para ${targetLang.namePt}!"
                    else "Frase salva! Conecte à internet para traduzir para ${targetLang.namePt}."
                )
            }
        }
    }

    fun deleteCustomPhrase(phrase: TravelPhraseItem) {
        if (!phrase.isCustom) return
        val cid = phrase.id.removePrefix("custom_").toLongOrNull() ?: return
        viewModelScope.launch {
            historyRepo.deleteCustomPhrase(cid)
        }
    }

    // ---- HISTÓRICO ----

    fun setHistoryFilterFavorites(favoritesOnly: Boolean) {
        _uiState.update { it.copy(historyFilterFavoritesOnly = favoritesOnly) }
    }

    fun updateHistorySearch(query: String) {
        _uiState.update { it.copy(historySearchQuery = query) }
    }

    fun toggleHistoryFavorite(item: TranslationHistoryEntity) {
        viewModelScope.launch {
            historyRepo.setFavorite(item.id, !item.isFavorite)
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            historyRepo.deleteById(id)
        }
    }

    fun clearHistory(includeFavorites: Boolean) {
        viewModelScope.launch {
            if (includeFavorites) {
                historyRepo.clearAll()
            } else {
                historyRepo.clearNonFavorites()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
        speechManager.release()
    }
}
