package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AsyncState
import com.example.data.BusinessTranslationResult
import com.example.data.FlashcardEntity
import com.example.data.Profession
import com.example.data.TranslatedVersion
import com.example.ui.components.AiErrorCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.StudyControlsPillRow
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.CardSurface
import com.example.ui.theme.PastelAmber
import com.example.ui.theme.PastelAmberInk
import com.example.ui.theme.PastelIndigo
import com.example.ui.theme.PastelMint
import com.example.ui.theme.PastelMintInk
import com.example.ui.theme.PastelSky
import com.example.ui.theme.PastelSkyInk
import com.example.ui.theme.PastelViolet
import com.example.ui.theme.PinyinFontFamily
import com.example.ui.theme.PrimaryAccent
import com.example.ui.theme.PrimaryDark
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SubtleBorder

@Composable
fun WorkChatScreen(
    profession: Profession,
    translationState: AsyncState<BusinessTranslationResult>,
    flashcards: List<FlashcardEntity>,
    showPinyin: Boolean,
    speechRate: Float,
    speakingText: String?,
    onTranslate: (String) -> Unit,
    onSpeakMandarin: (String) -> Unit,
    onTogglePinyin: () -> Unit,
    onSelectSpeechRate: (Float) -> Unit,
    onSaveToFlashcard: (hanzi: String, pinyin: String, meaningId: String, tip: String) -> Unit,
    onCopiedNotice: (String) -> Unit
) {
    var messageInput by rememberSaveable { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current
    val savedHanziSet = flashcards.map { it.hanzi }.toSet()

    val quickTemplates = listOf(
        "Maaf Pak, saya telat 10 menit karena macet.",
        "Apakah dokumennya sudah diterima dengan baik?",
        "Bisa kita reschedule meeting ke besok jam 10 pagi?",
        "Terima kasih atas bantuannya hari ini, saya izin pulang duluan."
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Asisten Chat & Email Kerja",
                style = MaterialTheme.typography.headlineMedium,
                color = PrimaryDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Ketik pesan kerja dalam Bahasa Indonesia. AI langsung ubah ke versi Formal (Atasan/Klien) & Semi-Formal (Rekan Kerja) sesuai bidang ${profession.label}.",
                style = MaterialTheme.typography.bodyMedium,
                color = SecondaryText
            )
            Spacer(modifier = Modifier.height(12.dp))
            StudyControlsPillRow(
                showPinyin = showPinyin,
                speechRate = speechRate,
                onTogglePinyin = onTogglePinyin,
                onSelectSpeechRate = onSelectSpeechRate
            )
        }

        // Input Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Pesan Anda (Bahasa Indonesia)",
                        style = MaterialTheme.typography.titleSmall,
                        color = PrimaryDark
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = { messageInput = it },
                        placeholder = { Text("Misal: Maaf Pak, saya telat 10 menit karena macet") },
                        shape = RoundedCornerShape(16.dp),
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("work_chat_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryAccent,
                            unfocusedBorderColor = SubtleBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Contoh cepat sekali ketuk:",
                        style = MaterialTheme.typography.labelSmall,
                        color = SecondaryText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    quickTemplates.forEach { sample ->
                        Surface(
                            onClick = { messageInput = sample },
                            shape = RoundedCornerShape(10.dp),
                            color = PastelIndigo.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text(
                                text = "“$sample”",
                                style = MaterialTheme.typography.bodySmall,
                                color = PrimaryDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    val isLoading = translationState is AsyncState.Loading
                    GradientActionButton(
                        text = if (isLoading) "AI Sedang Merangkai Mandarin..." else "Ubah ke Mandarin Bisnis (AI)",
                        onClick = { onTranslate(messageInput) },
                        enabled = messageInput.isNotBlank() && !isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "translate_work_chat_button",
                        leadingIcon = {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    )
                }
            }
        }

        when (translationState) {
            is AsyncState.Idle -> Unit
            is AsyncState.Loading -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = PastelIndigo.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp,
                                color = PrimaryAccent
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Menyiapkan versi Formal, Semi-Formal, dan catatan budaya kerja Tiongkok...",
                                style = MaterialTheme.typography.bodySmall,
                                color = PrimaryDark
                            )
                        }
                    }
                }
            }
            is AsyncState.Error -> {
                item {
                    AiErrorCard(
                        message = translationState.message,
                        onRetry = if (messageInput.isNotBlank()) ({ onTranslate(messageInput) }) else null
                    )
                }
            }
            is AsyncState.Success -> {
                val res = translationState.data
                item {
                    TranslatedVersionCard(
                        version = res.formal,
                        badgeBg = PastelIndigo,
                        badgeInk = PrimaryAccent,
                        showPinyin = showPinyin,
                        isSpeaking = speakingText == res.formal.hanzi,
                        isSaved = savedHanziSet.contains(res.formal.hanzi),
                        onSpeak = { onSpeakMandarin(res.formal.hanzi) },
                        onCopy = {
                            clipboard.setText(AnnotatedString("${res.formal.hanzi}\n(${res.formal.pinyin})"))
                            onCopiedNotice("Versi Formal berhasil disalin!")
                        },
                        onSave = {
                            onSaveToFlashcard(
                                res.formal.hanzi,
                                res.formal.pinyin,
                                res.originalIndonesia,
                                res.formal.breakdownId
                            )
                        }
                    )
                }
                item {
                    TranslatedVersionCard(
                        version = res.semiFormal,
                        badgeBg = PastelMint,
                        badgeInk = PastelMintInk,
                        showPinyin = showPinyin,
                        isSpeaking = speakingText == res.semiFormal.hanzi,
                        isSaved = savedHanziSet.contains(res.semiFormal.hanzi),
                        onSpeak = { onSpeakMandarin(res.semiFormal.hanzi) },
                        onCopy = {
                            clipboard.setText(AnnotatedString("${res.semiFormal.hanzi}\n(${res.semiFormal.pinyin})"))
                            onCopiedNotice("Versi Semi-Formal berhasil disalin!")
                        },
                        onSave = {
                            onSaveToFlashcard(
                                res.semiFormal.hanzi,
                                res.semiFormal.pinyin,
                                res.originalIndonesia,
                                res.semiFormal.breakdownId
                            )
                        }
                    )
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PastelAmber,
                        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.7f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Public,
                                        contentDescription = null,
                                        tint = PastelAmberInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Catatan Budaya Kerja Tiongkok",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PastelAmberInk
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = res.cultureTipId,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PrimaryDark
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun TranslatedVersionCard(
    version: TranslatedVersion,
    badgeBg: Color,
    badgeInk: Color,
    showPinyin: Boolean,
    isSpeaking: Boolean,
    isSaved: Boolean,
    onSpeak: () -> Unit,
    onCopy: () -> Unit,
    onSave: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(10.dp), color = badgeBg) {
                    Text(
                        text = version.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = badgeInk,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = version.audience,
                    style = MaterialTheme.typography.labelSmall,
                    color = SecondaryText
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = version.hanzi,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = PrimaryDark
            )

            AnimatedVisibility(visible = showPinyin) {
                Text(
                    text = version.pinyin,
                    fontFamily = PinyinFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryAccent,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PastelSky.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = version.breakdownId,
                    style = MaterialTheme.typography.bodySmall,
                    color = PastelSkyInk,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onSpeak,
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSpeaking) PrimaryAccent else PastelIndigo,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Default.GraphicEq else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = stringResource(R.string.cd_play_audio),
                            tint = if (isSpeaking) Color.White else PrimaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Audio",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSpeaking) Color.White else PrimaryAccent
                        )
                    }
                }

                Surface(
                    onClick = onCopy,
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("copy_translation_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_text),
                            tint = PrimaryDark,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Copy",
                            style = MaterialTheme.typography.labelMedium,
                            color = PrimaryDark
                        )
                    }
                }

                Surface(
                    onClick = onSave,
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSaved) PastelViolet else Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, if (isSaved) BrandViolet.copy(alpha = 0.4f) else SubtleBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("save_translation_flashcard")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.cd_save_flashcard),
                            tint = if (isSaved) BrandViolet else PrimaryDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
