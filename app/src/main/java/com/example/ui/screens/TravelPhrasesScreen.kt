package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SupportedLanguage
import com.example.data.model.TravelCategory
import com.example.data.model.TravelPhraseItem
import com.example.ui.components.LanguageBadgeChip
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.components.StatusBanner
import com.example.ui.theme.TranslatorGradients
import com.example.viewmodel.TranslatorUiState

@Composable
fun TravelPhrasesScreen(
    state: TranslatorUiState,
    phrases: List<TravelPhraseItem>,
    onSelectCategory: (TravelCategory) -> Unit,
    onPlayPhrase: (TravelPhraseItem) -> Unit,
    onToggleFavorite: (TravelPhraseItem) -> Unit,
    onAddCustomPhrase: (TravelCategory, String) -> Unit,
    onDeleteCustomPhrase: (TravelPhraseItem) -> Unit,
    onSelectTargetLanguage: (SupportedLanguage) -> Unit,
    onOpenFullscreen: (String, SupportedLanguage, String?) -> Unit,
    onOpenSettings: () -> Unit,
    onDismissBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showLangPicker by remember { mutableStateOf(false) }

    val filtered = remember(phrases, state.selectedCategory) {
        if (state.selectedCategory == TravelCategory.ALL) phrases
        else phrases.filter { it.category == state.selectedCategory }
    }

    val targetLang = state.partnerLanguage

    androidx.compose.foundation.layout.Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Cabeçalho
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Frases de Viagem",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.OfflinePin,
                            contentDescription = null,
                            tint = TranslatorGradients.SuccessAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Prontas mesmo sem internet · Toque para falar",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Ajustes")
                }
            }

            // Idioma de saída
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Falar em:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(10.dp))
                LanguageBadgeChip(
                    language = targetLang,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    onClick = { showLangPicker = true },
                    testTag = "phrases_target_lang_chip"
                )
            }

            Spacer(Modifier.height(10.dp))

            AnimatedVisibility(visible = state.bannerMessage != null) {
                state.bannerMessage?.let { msg ->
                    StatusBanner(
                        message = msg,
                        isOffline = !state.isOnline,
                        onDismiss = onDismissBanner,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }

            // Filtros por situação (10 categorias)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(TravelCategory.entries, key = { it.name }) { category ->
                    val selected = category == state.selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(category) },
                        label = { Text(category.labelPt) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("category_chip_${category.name.lowercase()}")
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Lista de frases
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { phrase ->
                    val translated = phrase.translations[targetLang.code]
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onPlayPhrase(phrase) }
                            .testTag("phrase_card_${phrase.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    color = if (phrase.isCustom) MaterialTheme.colorScheme.tertiaryContainer
                                    else MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = if (phrase.isCustom) "Minha frase · ${phrase.category.labelPt}"
                                        else phrase.category.labelPt,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (phrase.isCustom) MaterialTheme.colorScheme.onTertiaryContainer
                                        else MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onToggleFavorite(phrase) },
                                        modifier = Modifier.testTag("phrase_fav_${phrase.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (phrase.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                            contentDescription = "Favoritar frase",
                                            tint = if (phrase.isFavorite) TranslatorGradients.GoldFavorite
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (!translated.isNullOrBlank()) {
                                        IconButton(
                                            onClick = { onOpenFullscreen(translated, targetLang, phrase.portuguese) }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Fullscreen,
                                                contentDescription = "Mostrar em tela cheia",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (phrase.isCustom) {
                                        IconButton(onClick = { onDeleteCustomPhrase(phrase) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Apagar frase",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = phrase.portuguese,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = translated ?: "Toque para traduzir e falar em ${targetLang.namePt}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (translated != null) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Ouvir frase",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("add_custom_phrase_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Nova frase personalizada")
        }
    }

    if (showAddDialog) {
        AddCustomPhraseDialog(
            initialCategory = state.selectedCategory,
            onSave = { category, text ->
                showAddDialog = false
                onAddCustomPhrase(category, text)
            },
            onDismiss = { showAddDialog = false }
        )
    }

    if (showLangPicker) {
        LanguagePickerSheet(
            title = "Idioma das frases",
            selectedCode = targetLang.code,
            voiceStatuses = state.allLanguageVoiceStatuses,
            onSelect = onSelectTargetLanguage,
            onDismiss = { showLangPicker = false }
        )
    }
}

@Composable
private fun AddCustomPhraseDialog(
    initialCategory: TravelCategory,
    onSave: (TravelCategory, String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    var category by remember {
        mutableStateOf(if (initialCategory == TravelCategory.ALL) TravelCategory.GREETING else initialCategory)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Salvar nova frase", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Ex.: Tenho alergia a amendoim") },
                    minLines = 2,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_phrase_input")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TravelCategory.entries.filter { it != TravelCategory.ALL }) { cat ->
                        FilterChip(
                            selected = cat == category,
                            onClick = { category = cat },
                            label = { Text(cat.labelPt) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(category, text) },
                enabled = text.isNotBlank(),
                modifier = Modifier.testTag("save_custom_phrase_button")
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
