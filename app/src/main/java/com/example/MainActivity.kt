package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppTab
import com.example.data.model.SpeakerSide
import com.example.data.model.SupportedLanguage
import com.example.data.model.VoicePhase
import com.example.ui.screens.ConversationScreen
import com.example.ui.screens.FullscreenTextOverlay
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.QuickTranslateScreen
import com.example.ui.screens.SettingsSheet
import com.example.ui.screens.TravelPhrasesScreen
import com.example.ui.theme.TradutorDeVozTheme
import com.example.viewmodel.TranslatorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: TranslatorViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()

            TradutorDeVozTheme(themeMode = state.settings.themeMode) {
                TranslatorAppRoot(vm = vm)
            }
        }
    }
}

@Composable
private fun TranslatorAppRoot(vm: TranslatorViewModel) {
    val context = LocalContext.current
    val state by vm.uiState.collectAsStateWithLifecycle()
    val historyItems by vm.historyItems.collectAsStateWithLifecycle()
    val favoriteItems by vm.favoriteHistoryItems.collectAsStateWithLifecycle()
    val travelPhrases by vm.travelPhrases.collectAsStateWithLifecycle()

    var pendingMicAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showMicPermissionRationale by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val action = pendingMicAction
        pendingMicAction = null
        if (granted) {
            action?.invoke()
        } else {
            vm.stopListening()
        }
    }

    fun requestMicAndRun(action: () -> Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            action()
        } else {
            pendingMicAction = action
            showMicPermissionRationale = true
        }
    }

    // Botão voltar nas abas secundárias volta para a Conversa
    BackHandler(enabled = state.activeTab != AppTab.CONVERSATION && state.fullscreenData == null) {
        vm.selectTab(AppTab.CONVERSATION)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (state.fullscreenData == null) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 6.dp
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = state.activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = when (tab) {
                                            AppTab.CONVERSATION -> if (selected) Icons.Rounded.Forum else Icons.Outlined.Forum
                                            AppTab.QUICK -> if (selected) Icons.Rounded.Bolt else Icons.Outlined.Bolt
                                            AppTab.PHRASES -> if (selected) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook
                                            AppTab.HISTORY -> if (selected) Icons.Rounded.History else Icons.Outlined.History
                                        },
                                        contentDescription = tab.labelPt
                                    )
                                },
                                label = { Text(tab.labelPt, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            AnimatedContent(
                targetState = state.activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "tabTransition",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) { tab ->
                when (tab) {
                    AppTab.CONVERSATION -> {
                        ConversationScreen(
                            state = state,
                            onMicClick = { side ->
                                val isSameListening = (side == SpeakerSide.OWNER && state.ownerPhase == VoicePhase.LISTENING) ||
                                    (side == SpeakerSide.PARTNER && state.partnerPhase == VoicePhase.LISTENING)
                                if (isSameListening) {
                                    vm.stopListening()
                                } else {
                                    requestMicAndRun { vm.startConversationListening(side) }
                                }
                            },
                            onStopSpeaking = vm::stopSpeaking,
                            onRepeatSpeak = { text, lang, side -> vm.speakText(text, lang, side) },
                            onTypeSubmit = vm::translateForConversation,
                            onSwapLanguages = vm::swapLanguages,
                            onSelectOwnerLanguage = vm::setOwnerLanguage,
                            onSelectPartnerLanguage = vm::setPartnerLanguage,
                            onToggleMirror = { vm.setMirrorPartnerSide(!state.settings.mirrorPartnerSide) },
                            onOpenSettings = { vm.setShowSettingsSheet(true) },
                            onOpenFullscreen = vm::openFullscreen,
                            onOpenTtsSettings = vm::openTtsSettings,
                            onDismissBanner = vm::dismissBanner,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    AppTab.QUICK -> {
                        QuickTranslateScreen(
                            state = state,
                            onInputChange = vm::updateQuickInput,
                            onTranslateClick = { vm.translateQuickText() },
                            onMicClick = {
                                if (state.isListeningQuick) vm.stopListening()
                                else requestMicAndRun { vm.startQuickListening() }
                            },
                            onStopSpeaking = vm::stopSpeaking,
                            onRepeatSpeak = {
                                vm.speakText(state.quickState.translatedText, state.partnerLanguage)
                            },
                            onToggleFavorite = vm::toggleQuickFavorite,
                            onSwapLanguages = vm::swapLanguages,
                            onSelectOwnerLanguage = vm::setOwnerLanguage,
                            onSelectPartnerLanguage = vm::setPartnerLanguage,
                            onOpenFullscreen = {
                                vm.openFullscreen(
                                    state.quickState.translatedText,
                                    state.partnerLanguage,
                                    state.quickState.inputText
                                )
                            },
                            onOpenSettings = { vm.setShowSettingsSheet(true) },
                            onOpenTtsSettings = vm::openTtsSettings,
                            onDismissBanner = vm::dismissBanner,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    AppTab.PHRASES -> {
                        TravelPhrasesScreen(
                            state = state,
                            phrases = travelPhrases,
                            onSelectCategory = vm::selectCategory,
                            onPlayPhrase = vm::playTravelPhrase,
                            onToggleFavorite = vm::togglePhraseFavorite,
                            onAddCustomPhrase = vm::addCustomPhrase,
                            onDeleteCustomPhrase = vm::deleteCustomPhrase,
                            onSelectTargetLanguage = vm::setPartnerLanguage,
                            onOpenFullscreen = vm::openFullscreen,
                            onOpenSettings = { vm.setShowSettingsSheet(true) },
                            onDismissBanner = vm::dismissBanner,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    AppTab.HISTORY -> {
                        HistoryScreen(
                            state = state,
                            allItems = historyItems,
                            favoriteItems = favoriteItems,
                            onFilterFavorites = vm::setHistoryFilterFavorites,
                            onSearchChange = vm::updateHistorySearch,
                            onPlayItem = { item ->
                                vm.speakText(item.translatedText, SupportedLanguage.byCode(item.targetLangCode))
                            },
                            onToggleFavorite = vm::toggleHistoryFavorite,
                            onDeleteItem = vm::deleteHistoryItem,
                            onClearHistory = vm::clearHistory,
                            onOpenFullscreen = vm::openFullscreen,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // Exibição em tela cheia para mostrar para a outra pessoa ler bem grande
        state.fullscreenData?.let { data ->
            FullscreenTextOverlay(
                data = data,
                isSpeaking = state.isSpeaking,
                onSpeak = { vm.speakText(data.text, data.language) },
                onStop = vm::stopSpeaking,
                onClose = vm::closeFullscreen
            )
        }
    }

    if (state.showSettingsSheet) {
        SettingsSheet(
            state = state,
            onSelectTheme = vm::setThemeMode,
            onSpeechRateChange = vm::setSpeechRate,
            onVoicePitchChange = vm::setVoicePitch,
            onAutoSpeakChange = vm::setAutoSpeak,
            onMirrorPartnerChange = vm::setMirrorPartnerSide,
            onTestVoice = vm::testMaleVoice,
            onOpenTtsSettings = vm::openTtsSettings,
            onDismiss = { vm.setShowSettingsSheet(false) }
        )
    }

    // Explicação simples antes de pedir permissão de microfone
    if (showMicPermissionRationale) {
        AlertDialog(
            onDismissRequest = {
                showMicPermissionRationale = false
                pendingMicAction = null
            },
            title = { Text("Usar o microfone?") },
            text = {
                Text(
                    "O Tradutor de Voz usa o microfone apenas quando você toca para falar, para ouvir sua frase e traduzir em voz alta. Você também pode digitar se preferir."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showMicPermissionRationale = false
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    modifier = Modifier.testTag("confirm_mic_permission_button")
                ) {
                    Text("Permitir")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showMicPermissionRationale = false
                        pendingMicAction = null
                    }
                ) {
                    Text("Agora não")
                }
            }
        )
    }
}
