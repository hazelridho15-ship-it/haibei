package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FlashcardEntity
import com.example.ui.components.StudyControlsPillRow
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.CardSurface
import com.example.ui.theme.MutedText
import com.example.ui.theme.PastelAmber
import com.example.ui.theme.PastelAmberInk
import com.example.ui.theme.PastelIndigo
import com.example.ui.theme.PastelMint
import com.example.ui.theme.PastelMintInk
import com.example.ui.theme.PastelSky
import com.example.ui.theme.PastelSkyInk
import com.example.ui.theme.PastelViolet
import com.example.ui.theme.PastelVioletInk
import com.example.ui.theme.PinyinFontFamily
import com.example.ui.theme.PrimaryAccent
import com.example.ui.theme.PrimaryDark
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SubtleBorder

private enum class FlashcardFilter(val label: String) {
    ALL("Semua"),
    LEARNING("Belum Hafal"),
    MASTERED("Sudah Hafal"),
    FROM_AI("Dari AI & Roleplay")
}

@Composable
fun FlashcardsScreen(
    flashcards: List<FlashcardEntity>,
    showPinyin: Boolean,
    speechRate: Float,
    speakingText: String?,
    onTogglePinyin: () -> Unit,
    onSelectSpeechRate: (Float) -> Unit,
    onSpeakMandarin: (hanzi: String, rateOverride: Float?) -> Unit,
    onToggleMastered: (FlashcardEntity) -> Unit,
    onDeleteCard: (Long) -> Unit
) {
    var filter by remember { mutableStateOf(FlashcardFilter.ALL) }
    val filteredCards = remember(flashcards, filter) {
        when (filter) {
            FlashcardFilter.ALL -> flashcards
            FlashcardFilter.LEARNING -> flashcards.filter { !it.isMastered }
            FlashcardFilter.MASTERED -> flashcards.filter { it.isMastered }
            FlashcardFilter.FROM_AI -> flashcards.filter { it.source != "Modul" }
        }
    }

    var currentIndex by remember(filteredCards.size, filter) { mutableIntStateOf(0) }
    var isFlipped by remember(currentIndex, filter) { mutableStateOf(false) }

    val safeIndex = if (filteredCards.isNotEmpty()) currentIndex.coerceIn(0, filteredCards.lastIndex) else 0
    val activeCard = filteredCards.getOrNull(safeIndex)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Smart Flashcard",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PrimaryDark
                    )
                    Text(
                        text = "${flashcards.count { it.isMastered }} dikuasai dari ${flashcards.size} kartu tersimpan",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            StudyControlsPillRow(
                showPinyin = showPinyin,
                speechRate = speechRate,
                onTogglePinyin = onTogglePinyin,
                onSelectSpeechRate = onSelectSpeechRate
            )
        }

        // Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FlashcardFilter.entries) { f ->
                    val selected = filter == f
                    Surface(
                        onClick = { filter = f },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) PrimaryAccent else CardSurface,
                        border = BorderStroke(1.dp, if (selected) PrimaryAccent else SubtleBorder),
                        modifier = Modifier.heightIn(min = 42.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = f.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else SecondaryText
                            )
                        }
                    }
                }
            }
        }

        // Interactive Flip Deck
        if (activeCard == null) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Style,
                            contentDescription = null,
                            tint = PrimaryAccent,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Belum ada kartu di kategori ini",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Simpan frasa favorit dari Modul AI, Roleplay, atau Asisten Chat Kerja menggunakan tombol bookmark.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            item {
                Surface(
                    onClick = { isFlipped = !isFlipped },
                    shape = RoundedCornerShape(24.dp),
                    color = if (isFlipped) Color(0xFFF3F4FF) else CardSurface,
                    border = BorderStroke(
                        width = 1.5.dp,
                        color = if (activeCard.isMastered) PastelMintInk.copy(alpha = 0.5f) else PrimaryAccent.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_flip_deck")
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (activeCard.source == "Modul") PastelSky else PastelViolet
                            ) {
                                Text(
                                    text = activeCard.category.ifBlank { activeCard.source },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (activeCard.source == "Modul") PastelSkyInk else PastelVioletInk,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "Kartu ${safeIndex + 1} / ${filteredCards.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SecondaryText
                            )
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        Text(
                            text = activeCard.hanzi,
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 30.sp),
                            color = PrimaryDark,
                            textAlign = TextAlign.Center
                        )

                        AnimatedVisibility(visible = showPinyin || isFlipped) {
                            Text(
                                text = activeCard.pinyin,
                                fontFamily = PinyinFontFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryAccent,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (!isFlipped) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Flip,
                                    contentDescription = null,
                                    tint = MutedText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Ketuk kartu untuk melihat arti & tips",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedText
                                )
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = CardSurface,
                                border = BorderStroke(1.dp, SubtleBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = activeCard.meaningId,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = PrimaryDark,
                                        textAlign = TextAlign.Center
                                    )
                                    if (activeCard.usageTip.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = activeCard.usageTip,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SecondaryText,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Dual Speed Audio Controls (Normal 1.0x & Lambat 0.75x)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val speakingThis = speakingText == activeCard.hanzi
                            Surface(
                                onClick = { onSpeakMandarin(activeCard.hanzi, 1.0f) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (speakingThis) PrimaryAccent else PastelIndigo,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("flashcard_audio_normal")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (speakingThis) Icons.Default.GraphicEq else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = stringResource(R.string.cd_play_audio),
                                        tint = if (speakingThis) Color.White else PrimaryAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Normal 1.0x",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (speakingThis) Color.White else PrimaryAccent
                                    )
                                }
                            }

                            Surface(
                                onClick = { onSpeakMandarin(activeCard.hanzi, 0.75f) },
                                shape = RoundedCornerShape(14.dp),
                                color = PastelViolet,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("flashcard_audio_slow")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = stringResource(R.string.cd_play_audio),
                                        tint = PastelVioletInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Lambat 0.75x",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PastelVioletInk
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Mastery & Navigation Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = {
                                    currentIndex = if (safeIndex == 0) filteredCards.lastIndex else safeIndex - 1
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, SubtleBorder),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Kartu sebelumnya",
                                        tint = PrimaryDark
                                    )
                                }
                            }

                            Surface(
                                onClick = { onToggleMastered(activeCard) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (activeCard.isMastered) PastelMint else PastelAmber,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("flashcard_toggle_mastered")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (activeCard.isMastered) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (activeCard.isMastered) PastelMintInk else PastelAmberInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (activeCard.isMastered) "Sudah Hafal ✓" else "Tandai Hafal",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (activeCard.isMastered) PastelMintInk else PastelAmberInk
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    currentIndex = (safeIndex + 1) % filteredCards.size
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, SubtleBorder),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Kartu berikutnya",
                                        tint = PrimaryDark
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Full Saved List Below
            item {
                Text(
                    text = "Daftar Kosakata (${filteredCards.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryDark
                )
            }

            items(filteredCards, key = { it.id }) { card ->
                Surface(
                    onClick = {
                        val idx = filteredCards.indexOfFirst { it.id == card.id }
                        if (idx >= 0) {
                            currentIndex = idx
                            isFlipped = true
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (card.id == activeCard.id) PrimaryAccent else SubtleBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onSpeakMandarin(card.hanzi, null) }) {
                            Icon(
                                imageVector = if (speakingText == card.hanzi) Icons.Default.GraphicEq else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = stringResource(R.string.cd_play_audio),
                                tint = PrimaryAccent
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = card.hanzi,
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryDark
                            )
                            if (showPinyin) {
                                Text(
                                    text = card.pinyin,
                                    fontFamily = PinyinFontFamily,
                                    fontSize = 13.sp,
                                    color = PrimaryAccent
                                )
                            }
                            Text(
                                text = card.meaningId,
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        }
                        IconButton(onClick = { onToggleMastered(card) }) {
                            Icon(
                                imageVector = if (card.isMastered) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = "Status hafal",
                                tint = if (card.isMastered) PastelMintInk else MutedText
                            )
                        }
                        IconButton(onClick = { onDeleteCard(card.id) }) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Hapus flashcard",
                                tint = MutedText
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}
