package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WifiOff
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MaleVoiceStatus
import com.example.data.model.SupportedLanguage
import com.example.data.model.VoicePhase
import com.example.ui.theme.TranslatorGradients
import kotlin.math.sin

@Composable
fun AnimatedSoundWaves(
    isActive: Boolean,
    color: Color,
    rmsLevel: Float = 0.5f,
    modifier: Modifier = Modifier,
    barCount: Int = 9
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waves")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    val animatedEnergy by animateFloatAsState(
        targetValue = if (isActive) maxOf(0.45f, rmsLevel) else 0.14f,
        animationSpec = tween(durationMillis = 120),
        label = "energy"
    )

    Canvas(modifier = modifier.height(28.dp)) {
        val totalWidth = size.width
        val height = size.height
        val barWidth = (totalWidth / (barCount * 2f)).coerceAtLeast(3.dp.toPx())
        val gap = (totalWidth - barWidth * barCount) / (barCount - 1).coerceAtLeast(1)

        for (i in 0 until barCount) {
            val centerFactor = 1f - kotlin.math.abs((i - (barCount - 1) / 2f) / ((barCount - 1) / 2f))
            val wave = ((sin(phase + i * 0.85f) + 1f) / 2f)
            val fraction = if (isActive) {
                (0.22f + wave * 0.78f * (0.45f + 0.55f * centerFactor) * animatedEnergy).coerceIn(0.18f, 1f)
            } else {
                0.18f + centerFactor * 0.12f
            }
            val barHeight = height * fraction
            val x = i * (barWidth + gap)
            val y = (height - barHeight) / 2f
            drawRoundRect(
                color = color.copy(alpha = if (isActive) 0.92f else 0.4f),
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun PulsingMicButton(
    phase: VoicePhase,
    gradientColors: List<Color>,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = 74.dp,
    rmsLevel: Float = 0f
) {
    val isListening = phase == VoicePhase.LISTENING
    val isSpeaking = phase == VoicePhase.SPEAKING
    val isBusy = isListening || isSpeaking

    val infiniteTransition = rememberInfiniteTransition(label = "micPulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isListening) 1100 else 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseVal"
    )

    val buttonScale by animateFloatAsState(
        targetValue = if (isListening) 1.06f + rmsLevel * 0.08f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 400f),
        label = "micScale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(buttonSize + 36.dp)
    ) {
        if (isBusy) {
            Box(
                modifier = Modifier
                    .size(buttonSize + 32.dp * pulse)
                    .clip(CircleShape)
                    .background(gradientColors.first().copy(alpha = (1f - pulse) * 0.36f))
            )
            Box(
                modifier = Modifier
                    .size(buttonSize + 18.dp * ((pulse + 0.45f) % 1f))
                    .clip(CircleShape)
                    .background(gradientColors.last().copy(alpha = (1f - ((pulse + 0.45f) % 1f)) * 0.28f))
            )
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .scale(buttonScale)
                .size(buttonSize)
                .clip(CircleShape)
                .background(Brush.linearGradient(gradientColors))
                .border(
                    width = 2.dp,
                    color = Color.White.copy(alpha = if (isBusy) 0.85f else 0.35f),
                    shape = CircleShape
                )
                .clickable(onClick = onClick)
                .testTag(testTag)
        ) {
            Icon(
                imageVector = when {
                    isListening -> Icons.Rounded.Stop
                    isSpeaking -> Icons.Rounded.RecordVoiceOver
                    else -> Icons.Rounded.Mic
                },
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(buttonSize * 0.46f)
            )
        }
    }
}

@Composable
fun StatusBanner(
    message: String,
    isOffline: Boolean = false,
    onDismiss: () -> Unit,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isOffline) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val fgColor = if (isOffline) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    AnimatedVisibility(visible = message.isNotBlank()) {
        Surface(
            color = bgColor,
            contentColor = fgColor,
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 2.dp,
            modifier = modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp)
            ) {
                if (isOffline) {
                    Icon(
                        imageVector = Icons.Rounded.WifiOff,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (actionLabel != null && onAction != null) {
                        TextButton(
                            onClick = onAction,
                            modifier = Modifier.testTag("banner_action_button")
                        ) {
                            Text(text = actionLabel, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Fechar aviso",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun LanguageBadgeChip(
    language: SupportedLanguage,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = accentColor.copy(alpha = 0.14f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(text = language.flag, fontSize = 22.sp)
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = language.namePt,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = language.nativeName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePickerSheet(
    title: String,
    selectedCode: String,
    voiceStatuses: List<MaleVoiceStatus>,
    onSelect: (SupportedLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var search by remember { mutableStateOf("") }

    val filtered = remember(search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) SupportedLanguage.ALL
        else SupportedLanguage.ALL.filter {
            it.namePt.lowercase().contains(q) ||
                it.nativeName.lowercase().contains(q) ||
                it.code.lowercase().contains(q)
        }
    }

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
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Buscar idioma…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("language_search_input")
            )
            Spacer(Modifier.height(12.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.heightIn(max = 420.dp)
            ) {
                items(filtered, key = { it.code }) { lang ->
                    val isSelected = lang.code == selectedCode
                    val status = voiceStatuses.firstOrNull { it.languageCode == lang.code }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onSelect(lang)
                                onDismiss()
                            }
                            .testTag("language_option_${lang.code}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text(text = lang.flag, fontSize = 26.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lang.namePt,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = lang.nativeName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (status != null) {
                                Text(
                                    text = if (status.isConfirmedMale) "Voz masc." else "Tom grave",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (status.isConfirmedMale) TranslatorGradients.SuccessAccent
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selecionado",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
