package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.SupportedLanguage
import com.example.data.model.VoicePhase
import com.example.ui.components.AnimatedSoundWaves
import com.example.ui.components.LanguageBadgeChip
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.components.PulsingMicButton
import com.example.ui.components.StatusBanner
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.TranslatorGradients
import com.example.viewmodel.TranslatorUiState

@Composable
fun QuickTranslateScreen(
    state: TranslatorUiState,
    onInputChange: (String) -> Unit,
    onTranslateClick: () -> Unit,
    onMicClick: () -> Unit,
    onStopSpeaking: () -> Unit,
    onRepeatSpeak: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSwapLanguages: () -> Unit,
    onSelectOwnerLanguage: (SupportedLanguage) -> Unit,
    onSelectPartnerLanguage: (SupportedLanguage) -> Unit,
    onOpenFullscreen: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onDismissBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current
    var pickingOwner by remember { mutableStateOf<Boolean?>(null) }

    val quick = state.quickState
    val micPhase = when {
        state.isListeningQuick -> VoicePhase.LISTENING
        state.isSpeaking -> VoicePhase.SPEAKING
        else -> VoicePhase.IDLE
    }

    val resultGradient = if (isDark) {
        listOf(TranslatorGradients.OwnerDarkStart, TranslatorGradients.CenterBridgeStart)
    } else {
        listOf(TranslatorGradients.OwnerLightStart, TranslatorGradients.CenterBridgeStart)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Cabeçalho
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = "Modo Rápido",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Fale ou digite e mostre em tela cheia",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("quick_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Ajustes",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Seletor de par de idiomas
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            LanguageBadgeChip(
                language = state.ownerLanguage,
                accentColor = MaterialTheme.colorScheme.primary,
                onClick = { pickingOwner = true },
                testTag = "quick_source_lang",
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(
                    onClick = onSwapLanguages,
                    modifier = Modifier.testTag("quick_swap_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = "Inverter idiomas",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            LanguageBadgeChip(
                language = state.partnerLanguage,
                accentColor = MaterialTheme.colorScheme.secondary,
                onClick = { pickingOwner = false },
                testTag = "quick_target_lang",
                modifier = Modifier.weight(1f)
            )
        }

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

        // Campo de digitação + Botão Traduzir
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                OutlinedTextField(
                    value = if (state.isListeningQuick && state.partialTranscript.isNotBlank()) state.partialTranscript
                    else quick.inputText,
                    onValueChange = onInputChange,
                    placeholder = { Text("Digite ou toque no microfone para falar…") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(18.dp),
                    trailingIcon = {
                        if (quick.inputText.isNotEmpty()) {
                            IconButton(onClick = { onInputChange("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Limpar texto")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_text_input")
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.isListeningQuick) {
                        AnimatedSoundWaves(
                            isActive = true,
                            color = MaterialTheme.colorScheme.primary,
                            rmsLevel = state.micRmsLevel,
                            modifier = Modifier.width(100.dp)
                        )
                    } else {
                        Text(
                            text = "Digite em ${state.ownerLanguage.namePt}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = onTranslateClick,
                        enabled = quick.inputText.isNotBlank() && !quick.isTranslating,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("quick_translate_button")
                    ) {
                        if (quick.isTranslating) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Traduzir")
                        }
                    }
                }
            }
        }

        // Cartão de Resultado bem grande
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.Transparent,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 180.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(resultGradient))
                    .padding(18.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${state.partnerLanguage.flag} ${state.partnerLanguage.namePt}" +
                                if (quick.providerLabel.isNotBlank()) " · ${quick.providerLabel}" else "",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        if (quick.translatedText.isNotBlank()) {
                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier.testTag("quick_favorite_button")
                            ) {
                                Icon(
                                    imageVector = if (quick.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                    contentDescription = "Favoritar tradução",
                                    tint = if (quick.isFavorite) TranslatorGradients.GoldFavorite else Color.White
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    if (quick.translatedText.isBlank()) {
                        Text(
                            text = "Fale no microfone abaixo ou digite uma frase acima para ouvir a tradução em voz alta.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.82f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp)
                        )
                    } else {
                        Text(
                            text = quick.translatedText,
                            style = if (quick.translatedText.length > 70) MaterialTheme.typography.headlineMedium
                            else MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_translated_text")
                        )
                    }

                    if (state.isSpeaking) {
                        Spacer(Modifier.height(10.dp))
                        AnimatedSoundWaves(
                            isActive = true,
                            color = Color.White,
                            rmsLevel = 0.72f,
                            modifier = Modifier.width(120.dp)
                        )
                    }

                    if (quick.translatedText.isNotBlank()) {
                        Spacer(Modifier.height(14.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            QuickActionPill(
                                icon = if (state.isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                label = if (state.isSpeaking) "Parar" else "Ouvir",
                                testTag = "quick_speak_button",
                                onClick = { if (state.isSpeaking) onStopSpeaking() else onRepeatSpeak() },
                                modifier = Modifier.weight(1f)
                            )
                            QuickActionPill(
                                icon = Icons.Rounded.ContentCopy,
                                label = "Copiar",
                                testTag = "quick_copy_button",
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Tradução", quick.translatedText))
                                    Toast.makeText(context, "Tradução copiada!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f)
                            )
                            QuickActionPill(
                                icon = Icons.Rounded.Fullscreen,
                                label = "Tela cheia",
                                testTag = "quick_fullscreen_button",
                                onClick = onOpenFullscreen,
                                modifier = Modifier.weight(1.15f)
                            )
                        }
                    }
                }
            }
        }

        // Microfone central grande
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 12.dp)
        ) {
            PulsingMicButton(
                phase = micPhase,
                gradientColors = listOf(Color(0xFF0096C7), Color(0xFF00D4FF)),
                contentDescription = if (state.isListeningQuick) "Parar de escutar" else "Falar frase rápida",
                testTag = "quick_mic_button",
                onClick = { if (state.isSpeaking) onStopSpeaking() else onMicClick() },
                buttonSize = 76.dp,
                rmsLevel = state.micRmsLevel
            )
            Text(
                text = when {
                    state.isListeningQuick -> "Escutando… toque para parar"
                    state.isSpeaking -> "Falando tradução…"
                    else -> "Toque para falar em ${state.ownerLanguage.namePt}"
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    pickingOwner?.let { isOwner ->
        LanguagePickerSheet(
            title = if (isOwner) "Idioma de origem" else "Traduzir para",
            selectedCode = if (isOwner) state.ownerLanguage.code else state.partnerLanguage.code,
            voiceStatuses = state.allLanguageVoiceStatuses,
            onSelect = { lang ->
                if (isOwner) onSelectOwnerLanguage(lang) else onSelectPartnerLanguage(lang)
            },
            onDismiss = { pickingOwner = null }
        )
    }
}

@Composable
private fun QuickActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.22f),
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}
