package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ConversationEntry
import com.example.data.model.SpeakerSide
import com.example.data.model.SupportedLanguage
import com.example.data.model.VoicePhase
import com.example.ui.components.AnimatedSoundWaves
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.components.PulsingMicButton
import com.example.ui.components.StatusBanner
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.TranslatorGradients
import com.example.viewmodel.TranslatorUiState

@Composable
fun ConversationScreen(
    state: TranslatorUiState,
    onMicClick: (SpeakerSide) -> Unit,
    onStopSpeaking: () -> Unit,
    onRepeatSpeak: (String, SupportedLanguage, SpeakerSide) -> Unit,
    onTypeSubmit: (SpeakerSide, String) -> Unit,
    onSwapLanguages: () -> Unit,
    onSelectOwnerLanguage: (SupportedLanguage) -> Unit,
    onSelectPartnerLanguage: (SupportedLanguage) -> Unit,
    onToggleMirror: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFullscreen: (String, SupportedLanguage, String?) -> Unit,
    onOpenTtsSettings: () -> Unit,
    onDismissBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    var pickingForSide by remember { mutableStateOf<SpeakerSide?>(null) }
    var typingForSide by remember { mutableStateOf<SpeakerSide?>(null) }
    var showThreadSheet by remember { mutableStateOf(false) }
    var swapAngle by remember { mutableFloatStateOf(0f) }
    val animatedSwapAngle by animateFloatAsState(
        targetValue = swapAngle,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 360f),
        label = "swapRot"
    )

    val ownerGradient = if (isDark) {
        listOf(TranslatorGradients.OwnerDarkStart, TranslatorGradients.OwnerDarkEnd)
    } else {
        listOf(TranslatorGradients.OwnerLightStart, TranslatorGradients.OwnerLightEnd)
    }

    val partnerGradient = if (isDark) {
        listOf(TranslatorGradients.PartnerDarkStart, TranslatorGradients.PartnerDarkEnd)
    } else {
        listOf(TranslatorGradients.PartnerLightStart, TranslatorGradients.PartnerLightEnd)
    }

    val ownerMicGradient = listOf(Color(0xFF0096C7), Color(0xFF00D4FF))
    val partnerMicGradient = listOf(Color(0xFFE84838), Color(0xFFFF8856))

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // METADE DA OUTRA PESSOA (de cabeça para baixo quando espelhado)
        SpeakerHalfCard(
            side = SpeakerSide.PARTNER,
            language = state.partnerLanguage,
            otherLanguage = state.ownerLanguage,
            phase = state.partnerPhase,
            isOtherSideListening = state.ownerPhase == VoicePhase.LISTENING,
            displayedTranslation = state.latestPartnerDisplayText,
            secondaryOriginal = state.latestPartnerOriginal,
            partialTranscript = if (state.activeSpeakerSide == SpeakerSide.PARTNER) state.partialTranscript else "",
            rmsLevel = if (state.activeSpeakerSide == SpeakerSide.PARTNER) state.micRmsLevel else 0f,
            panelGradient = partnerGradient,
            micGradient = partnerMicGradient,
            isRotated = state.settings.mirrorPartnerSide,
            onMicClick = { onMicClick(SpeakerSide.PARTNER) },
            onStopSpeaking = onStopSpeaking,
            onRepeat = {
                if (state.latestPartnerDisplayText.isNotBlank()) {
                    onRepeatSpeak(state.latestPartnerDisplayText, state.partnerLanguage, SpeakerSide.PARTNER)
                }
            },
            onLanguageClick = { pickingForSide = SpeakerSide.PARTNER },
            onTypeClick = { typingForSide = SpeakerSide.PARTNER },
            onFullscreen = {
                if (state.latestPartnerDisplayText.isNotBlank()) {
                    onOpenFullscreen(state.latestPartnerDisplayText, state.partnerLanguage, state.latestOwnerOriginal)
                }
            },
            modifier = Modifier.weight(1f)
        )

        // BARRA CENTRAL — trocar idiomas, girar lado de cima, histórico da conversa e ajustes
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(28.dp)
                )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                // Status offline / botão de girar lado de cima
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleMirror,
                        modifier = Modifier.testTag("toggle_mirror_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ScreenRotation,
                            contentDescription = "Girar metade de cima",
                            tint = if (state.settings.mirrorPartnerSide) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!state.isOnline) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WifiOff,
                                    contentDescription = "Offline",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Offline",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    } else if (state.voiceWarningStatus != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenTtsSettings() }
                        ) {
                            Text(
                                text = "Tom grave",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Botão central vibrante de inverter idiomas
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(TranslatorGradients.CenterBridgeStart, TranslatorGradients.CenterBridgeEnd)
                            )
                        )
                        .clickable {
                            swapAngle += 180f
                            onSwapLanguages()
                        }
                        .testTag("swap_languages_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = "Inverter idiomas",
                        tint = Color.White,
                        modifier = Modifier
                            .size(24.dp)
                            .rotate(animatedSwapAngle)
                    )
                }

                // Thread da conversa e Ajustes
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showThreadSheet = true },
                        modifier = Modifier.testTag("open_thread_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Forum,
                            contentDescription = "Ver conversa completa",
                            tint = if (state.conversationMessages.isNotEmpty()) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("open_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Ajustes e aparência",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // AVISO HONESTO (offline, erro de voz, ou ausência de voz masculina)
        AnimatedVisibility(visible = state.bannerMessage != null) {
            state.bannerMessage?.let { msg ->
                StatusBanner(
                    message = msg,
                    isOffline = !state.isOnline,
                    onDismiss = onDismissBanner,
                    actionLabel = if (msg.contains("voz masculina", ignoreCase = true) ||
                        msg.contains("Texto para fala", ignoreCase = true)
                    ) "Abrir ajustes de voz" else null,
                    onAction = onOpenTtsSettings
                )
            }
        }

        // METADE DO DONO DO CELULAR (Português por padrão)
        SpeakerHalfCard(
            side = SpeakerSide.OWNER,
            language = state.ownerLanguage,
            otherLanguage = state.partnerLanguage,
            phase = state.ownerPhase,
            isOtherSideListening = state.partnerPhase == VoicePhase.LISTENING,
            displayedTranslation = state.latestOwnerDisplayText,
            secondaryOriginal = state.latestOwnerOriginal,
            partialTranscript = if (state.activeSpeakerSide == SpeakerSide.OWNER) state.partialTranscript else "",
            rmsLevel = if (state.activeSpeakerSide == SpeakerSide.OWNER) state.micRmsLevel else 0f,
            panelGradient = ownerGradient,
            micGradient = ownerMicGradient,
            isRotated = false,
            onMicClick = { onMicClick(SpeakerSide.OWNER) },
            onStopSpeaking = onStopSpeaking,
            onRepeat = {
                if (state.latestOwnerDisplayText.isNotBlank()) {
                    onRepeatSpeak(state.latestOwnerDisplayText, state.ownerLanguage, SpeakerSide.OWNER)
                }
            },
            onLanguageClick = { pickingForSide = SpeakerSide.OWNER },
            onTypeClick = { typingForSide = SpeakerSide.OWNER },
            onFullscreen = {
                if (state.latestOwnerDisplayText.isNotBlank()) {
                    onOpenFullscreen(state.latestOwnerDisplayText, state.ownerLanguage, state.latestPartnerOriginal)
                }
            },
            modifier = Modifier.weight(1f)
        )
    }

    // Seletor de idioma (16 idiomas)
    pickingForSide?.let { side ->
        LanguagePickerSheet(
            title = if (side == SpeakerSide.OWNER) "Seu idioma" else "Idioma da outra pessoa",
            selectedCode = if (side == SpeakerSide.OWNER) state.ownerLanguage.code else state.partnerLanguage.code,
            voiceStatuses = state.allLanguageVoiceStatuses,
            onSelect = { lang ->
                if (side == SpeakerSide.OWNER) onSelectOwnerLanguage(lang)
                else onSelectPartnerLanguage(lang)
            },
            onDismiss = { pickingForSide = null }
        )
    }

    // Diálogo de digitação rápida (sempre disponível como alternativa ao microfone)
    typingForSide?.let { side ->
        val lang = if (side == SpeakerSide.OWNER) state.ownerLanguage else state.partnerLanguage
        TypeMessageDialog(
            language = lang,
            onSubmit = { text ->
                typingForSide = null
                onTypeSubmit(side, text)
            },
            onDismiss = { typingForSide = null }
        )
    }

    // Histórico completo da conversa frente a frente
    if (showThreadSheet) {
        ConversationThreadSheet(
            messages = state.conversationMessages,
            onReplay = { entry ->
                val lang = SupportedLanguage.byCode(entry.targetLangCode)
                val side = if (entry.side == SpeakerSide.OWNER) SpeakerSide.PARTNER else SpeakerSide.OWNER
                onRepeatSpeak(entry.translatedText, lang, side)
            },
            onDismiss = { showThreadSheet = false }
        )
    }
}

@Composable
private fun SpeakerHalfCard(
    side: SpeakerSide,
    language: SupportedLanguage,
    otherLanguage: SupportedLanguage,
    phase: VoicePhase,
    isOtherSideListening: Boolean,
    displayedTranslation: String,
    secondaryOriginal: String,
    partialTranscript: String,
    rmsLevel: Float,
    panelGradient: List<Color>,
    micGradient: List<Color>,
    isRotated: Boolean,
    onMicClick: () -> Unit,
    onStopSpeaking: () -> Unit,
    onRepeat: () -> Unit,
    onLanguageClick: () -> Unit,
    onTypeClick: () -> Unit,
    onFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isListening = phase == VoicePhase.LISTENING
    val isTranslating = phase == VoicePhase.TRANSLATING
    val isSpeaking = phase == VoicePhase.SPEAKING

    val statusText = when {
        isListening -> "Escutando em ${language.namePt}…"
        isTranslating -> "Traduzindo para ${otherLanguage.namePt}…"
        isSpeaking -> "Falando em voz alta…"
        isOtherSideListening -> "A outra pessoa está falando…"
        else -> if (side == SpeakerSide.OWNER) "Toque para falar em ${language.namePt}"
        else "Toque para responder em ${language.namePt}"
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .rotate(if (isRotated) 180f else 0f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(panelGradient))
                .border(
                    width = 1.5.dp,
                    color = Color.White.copy(alpha = if (isListening || isSpeaking) 0.55f else 0.18f),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Topo: Bandeira/Idioma + ações rápidas (digitar / tela cheia)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(onClick = onLanguageClick)
                            .testTag(if (side == SpeakerSide.OWNER) "owner_lang_chip" else "partner_lang_chip")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = language.flag, fontSize = 22.sp)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = language.namePt,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (side == SpeakerSide.OWNER) "Você" else "Outra pessoa",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onTypeClick,
                            modifier = Modifier.testTag(if (side == SpeakerSide.OWNER) "owner_type_button" else "partner_type_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Keyboard,
                                contentDescription = "Digitar em ${language.namePt}",
                                tint = Color.White
                            )
                        }
                        if (displayedTranslation.isNotBlank()) {
                            IconButton(
                                onClick = onFullscreen,
                                modifier = Modifier.testTag(if (side == SpeakerSide.OWNER) "owner_fullscreen_button" else "partner_fullscreen_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Fullscreen,
                                    contentDescription = "Mostrar tradução em tela cheia",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                // Centro: Texto grande da tradução / transcrição ao vivo / ondas sonoras
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 4.dp)
                ) {
                    if (isTranslating) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                    }

                    val mainText = when {
                        partialTranscript.isNotBlank() -> partialTranscript
                        displayedTranslation.isNotBlank() -> displayedTranslation
                        else -> ""
                    }

                    if (mainText.isNotBlank()) {
                        Text(
                            text = mainText,
                            style = if (mainText.length > 75) MaterialTheme.typography.headlineMedium
                            else MaterialTheme.typography.displayMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                        if (secondaryOriginal.isNotBlank() && partialTranscript.isBlank() && secondaryOriginal != mainText) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = secondaryOriginal,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center
                        )
                    }

                    if (isListening || isSpeaking) {
                        Spacer(Modifier.height(8.dp))
                        AnimatedSoundWaves(
                            isActive = true,
                            color = Color.White,
                            rmsLevel = if (isListening) rmsLevel else 0.72f,
                            modifier = Modifier.width(120.dp)
                        )
                    }
                }

                // Base: Microfone grande pulsante + botões de repetir e parar fala
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Repetir fala
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = if (displayedTranslation.isNotBlank()) 0.22f else 0.08f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = onRepeat,
                            enabled = displayedTranslation.isNotBlank(),
                            modifier = Modifier.testTag(if (side == SpeakerSide.OWNER) "owner_repeat_button" else "partner_repeat_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Repetir fala",
                                tint = Color.White.copy(alpha = if (displayedTranslation.isNotBlank()) 1f else 0.4f)
                            )
                        }
                    }

                    // Microfone grande pulsante
                    PulsingMicButton(
                        phase = phase,
                        gradientColors = micGradient,
                        contentDescription = if (isListening) "Parar de escutar" else "Falar em ${language.namePt}",
                        testTag = if (side == SpeakerSide.OWNER) "owner_mic_button" else "partner_mic_button",
                        onClick = {
                            if (isSpeaking) onStopSpeaking() else onMicClick()
                        },
                        buttonSize = 68.dp,
                        rmsLevel = rmsLevel
                    )

                    // Parar fala
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = if (isSpeaking) 0.3f else 0.08f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = onStopSpeaking,
                            enabled = isSpeaking,
                            modifier = Modifier.testTag(if (side == SpeakerSide.OWNER) "owner_stop_button" else "partner_stop_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = "Parar de falar",
                                tint = Color.White.copy(alpha = if (isSpeaking) 1f else 0.4f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TypeMessageDialog(
    language: SupportedLanguage,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "${language.flag} Digitar em ${language.namePt}",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Escreva a frase para traduzir e falar…") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dialog_type_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(text) },
                enabled = text.isNotBlank(),
                modifier = Modifier.testTag("dialog_translate_button")
            ) {
                Text("Traduzir e falar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConversationThreadSheet(
    messages: List<ConversationEntry>,
    onReplay: (ConversationEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Fio da Conversa",
                    style = MaterialTheme.typography.headlineMedium
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Fechar")
                }
            }
            Spacer(Modifier.height(8.dp))
            if (messages.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    Text(
                        text = "As falas dos dois lados aparecerão aqui durante a conversa.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.heightIn(max = 420.dp)
                ) {
                    items(messages.reversed(), key = { it.id }) { entry ->
                        val isOwner = entry.side == SpeakerSide.OWNER
                        val srcLang = SupportedLanguage.byCode(entry.sourceLangCode)
                        val dstLang = SupportedLanguage.byCode(entry.targetLangCode)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isOwner) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${srcLang.flag} ${srcLang.namePt} → ${dstLang.flag} ${dstLang.namePt}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isOwner) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = entry.originalText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = entry.translatedText,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(onClick = { onReplay(entry) }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "Repetir tradução"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
