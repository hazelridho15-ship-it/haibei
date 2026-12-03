package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CurriculumData
import com.example.data.FlashcardEntity
import com.example.data.RoleplayMessage
import com.example.data.RoleplayReplyOption
import com.example.data.RoleplayScenario
import com.example.data.RoleplaySessionEntity
import com.example.ui.components.AiErrorCard
import com.example.ui.components.GradientActionButton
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

@Composable
fun RoleplayScreen(
    activeScenario: RoleplayScenario?,
    messages: List<RoleplayMessage>,
    suggestedReplies: List<RoleplayReplyOption>,
    isLoading: Boolean,
    error: String?,
    historySessions: List<RoleplaySessionEntity>,
    flashcards: List<FlashcardEntity>,
    showPinyin: Boolean,
    speechRate: Float,
    speakingText: String?,
    onStartScenario: (RoleplayScenario) -> Unit,
    onStartCustomScenario: (String) -> Unit,
    onResumeSession: (RoleplaySessionEntity) -> Unit,
    onDeleteSession: (Long) -> Unit,
    onCloseScenario: () -> Unit,
    onSendReply: (text: String, pinyin: String, meaningId: String) -> Unit,
    onSpeakMandarin: (String) -> Unit,
    onTogglePinyin: () -> Unit,
    onSelectSpeechRate: (Float) -> Unit,
    onSaveToFlashcard: (hanzi: String, pinyin: String, meaningId: String, category: String) -> Unit
) {
    if (activeScenario != null) {
        RoleplayActiveChatView(
            scenario = activeScenario,
            messages = messages,
            suggestedReplies = suggestedReplies,
            isLoading = isLoading,
            error = error,
            savedHanziSet = flashcards.map { it.hanzi }.toSet(),
            showPinyin = showPinyin,
            speechRate = speechRate,
            speakingText = speakingText,
            onBack = onCloseScenario,
            onRetryOpening = { onStartScenario(activeScenario) },
            onSendReply = onSendReply,
            onSpeakMandarin = onSpeakMandarin,
            onTogglePinyin = onTogglePinyin,
            onSelectSpeechRate = onSelectSpeechRate,
            onSaveToFlashcard = onSaveToFlashcard
        )
    } else {
        RoleplayLobbyView(
            historySessions = historySessions,
            onStartScenario = onStartScenario,
            onStartCustomScenario = onStartCustomScenario,
            onResumeSession = onResumeSession,
            onDeleteSession = onDeleteSession
        )
    }
}

@Composable
private fun RoleplayLobbyView(
    historySessions: List<RoleplaySessionEntity>,
    onStartScenario: (RoleplayScenario) -> Unit,
    onStartCustomScenario: (String) -> Unit,
    onResumeSession: (RoleplaySessionEntity) -> Unit,
    onDeleteSession: (Long) -> Unit
) {
    var customSituation by remember { mutableStateOf("") }
    val customPresets = listOf(
        "Negosiasi deadline dengan vendor Tiongkok",
        "Follow-up status pengiriman sampel produk",
        "Meminta izin menjadwalkan ulang rapat direktur"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Simulasi Roleplay Bisnis AI",
                style = MaterialTheme.typography.headlineMedium,
                color = PrimaryDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Berlatih percakapan nyata dengan klien & atasan Tiongkok. Dilengkapi tombol 'Bantu Saya Balas (AI)' dan koreksi kesopanan otomatis.",
                style = MaterialTheme.typography.bodyMedium,
                color = SecondaryText
            )
        }

        // Built-in 3 Scenarios
        item {
            Text(
                text = "3 Skenario Populer",
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryDark
            )
        }

        items(CurriculumData.builtInScenarios, key = { it.id }) { scenario ->
            Surface(
                onClick = { onStartScenario(scenario) },
                shape = RoundedCornerShape(20.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("scenario_card_${scenario.id}")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PastelViolet),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = BrandViolet,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = scenario.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryDark
                                )
                                Text(
                                    text = "${scenario.partnerName} • ${scenario.partnerRole}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryAccent
                                )
                            }
                        }
                        Surface(shape = RoundedCornerShape(8.dp), color = PastelSky) {
                            Text(
                                text = scenario.difficultyLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = PastelSkyInk,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = scenario.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF5F7FF),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Target: ${scenario.goal}",
                            style = MaterialTheme.typography.bodySmall,
                            color = PrimaryDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Custom Scenario Builder Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardSurface,
                border = BorderStroke(1.5.dp, PrimaryAccent.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = BrandViolet,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Buat Skenario Custom",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryDark
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ketik situasi kerja Anda sendiri, misalnya negosiasi deadline dengan vendor atau presentasi proyek.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = customSituation,
                        onValueChange = { customSituation = it },
                        placeholder = { Text("Contoh: Negosiasi deadline pengiriman dengan vendor") },
                        shape = RoundedCornerShape(14.dp),
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_scenario_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryAccent,
                            unfocusedBorderColor = SubtleBorder
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    customPresets.forEach { preset ->
                        Surface(
                            onClick = { customSituation = preset },
                            shape = RoundedCornerShape(10.dp),
                            color = PastelIndigo.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text(
                                text = "+ $preset",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    GradientActionButton(
                        text = "Mulai Skenario Custom (AI)",
                        onClick = { onStartCustomScenario(customSituation) },
                        enabled = customSituation.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "start_custom_scenario_button"
                    )
                }
            }
        }

        // Saved Roleplay History
        if (historySessions.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = SecondaryText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Riwayat Roleplay Tersimpan",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryDark
                    )
                }
            }
            items(historySessions, key = { it.id }) { session ->
                Surface(
                    onClick = { onResumeSession(session) },
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.scenarioTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = PrimaryDark
                            )
                            Text(
                                text = "${session.partnerName} • ${session.turnCount} balasan Anda",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        }
                        IconButton(onClick = { onDeleteSession(session.id) }) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Hapus riwayat",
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

@Composable
private fun RoleplayActiveChatView(
    scenario: RoleplayScenario,
    messages: List<RoleplayMessage>,
    suggestedReplies: List<RoleplayReplyOption>,
    isLoading: Boolean,
    error: String?,
    savedHanziSet: Set<String>,
    showPinyin: Boolean,
    speechRate: Float,
    speakingText: String?,
    onBack: () -> Unit,
    onRetryOpening: () -> Unit,
    onSendReply: (text: String, pinyin: String, meaningId: String) -> Unit,
    onSpeakMandarin: (String) -> Unit,
    onTogglePinyin: () -> Unit,
    onSelectSpeechRate: (Float) -> Unit,
    onSaveToFlashcard: (hanzi: String, pinyin: String, meaningId: String, category: String) -> Unit
) {
    BackHandler { onBack() }

    var inputText by remember { mutableStateOf("") }
    var showHelperPanel by remember { mutableStateOf(true) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, isLoading) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Header Bar
        Surface(
            color = CardSurface,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("roleplay_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = PrimaryDark
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = scenario.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryDark,
                            maxLines = 1
                        )
                        Text(
                            text = "${scenario.partnerName} (${scenario.partnerRole})",
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryAccent,
                            maxLines = 1
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                StudyControlsPillRow(
                    showPinyin = showPinyin,
                    speechRate = speechRate,
                    onTogglePinyin = onTogglePinyin,
                    onSelectSpeechRate = onSelectSpeechRate
                )
            }
        }

        // Chat Transcript
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                if (msg.isUser) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp),
                            color = PrimaryAccent,
                            modifier = Modifier.fillMaxWidth(0.84f)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = msg.hanzi,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                if (showPinyin && msg.pinyin.isNotBlank()) {
                                    Text(
                                        text = msg.pinyin,
                                        fontFamily = PinyinFontFamily,
                                        fontSize = 13.sp,
                                        color = Color.White.copy(alpha = 0.88f),
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                                if (msg.meaningId.isNotBlank()) {
                                    Text(
                                        text = msg.meaningId,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.82f),
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(0.92f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Gentle AI Feedback Box (in Indonesian)
                        if (msg.feedbackId.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = PastelMint,
                                border = BorderStroke(1.dp, PastelMintInk.copy(alpha = 0.28f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lightbulb,
                                        contentDescription = null,
                                        tint = PastelMintInk,
                                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Feedback AI: ${msg.feedbackId}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PrimaryDark
                                    )
                                }
                            }
                        }

                        // AI Character Bubble (Hanzi + Pinyin + Indonesian + Audio + Save)
                        Surface(
                            shape = RoundedCornerShape(4.dp, 18.dp, 18.dp, 18.dp),
                            color = CardSurface,
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = scenario.partnerName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandViolet
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = msg.hanzi,
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                                    color = PrimaryDark
                                )
                                AnimatedVisibility(visible = showPinyin && msg.pinyin.isNotBlank()) {
                                    Text(
                                        text = msg.pinyin,
                                        fontFamily = PinyinFontFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = PrimaryAccent,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                if (msg.meaningId.isNotBlank()) {
                                    Text(
                                        text = msg.meaningId,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SecondaryText,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val isSpeaking = speakingText == msg.hanzi
                                    Surface(
                                        onClick = { onSpeakMandarin(msg.hanzi) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSpeaking) PrimaryAccent else PastelIndigo,
                                        modifier = Modifier.heightIn(min = 42.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (isSpeaking) Icons.Default.GraphicEq else Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = stringResource(R.string.cd_play_audio),
                                                tint = if (isSpeaking) Color.White else PrimaryAccent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Audio",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSpeaking) Color.White else PrimaryAccent
                                            )
                                        }
                                    }

                                    val saved = savedHanziSet.contains(msg.hanzi)
                                    Surface(
                                        onClick = {
                                            onSaveToFlashcard(
                                                msg.hanzi,
                                                msg.pinyin,
                                                msg.meaningId,
                                                "Roleplay • ${scenario.title.take(18)}"
                                            )
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (saved) PastelViolet else Color(0xFFF8FAFC),
                                        border = BorderStroke(1.dp, SubtleBorder),
                                        modifier = Modifier.heightIn(min = 42.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                                contentDescription = stringResource(R.string.cd_save_flashcard),
                                                tint = if (saved) BrandViolet else SecondaryText,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (saved) "Tersimpan" else "Flashcard",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (saved) BrandViolet else SecondaryText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = PastelIndigo.copy(alpha = 0.7f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = PrimaryAccent
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${scenario.partnerName} sedang membalas...",
                                style = MaterialTheme.typography.bodySmall,
                                color = PrimaryDark
                            )
                        }
                    }
                }
            }

            if (error != null) {
                item {
                    AiErrorCard(
                        message = error,
                        onRetry = if (messages.isEmpty()) onRetryOpening else null
                    )
                }
            }
        }

        // "Bantu Saya Balas (AI)" Beginner Helper Drawer
        if (suggestedReplies.isNotEmpty()) {
            Surface(
                color = Color(0xFFF3F4FF),
                border = BorderStroke(1.dp, PrimaryAccent.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Surface(
                        onClick = { showHelperPanel = !showHelperPanel },
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("toggle_ai_reply_helper")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = PrimaryAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Bantu Saya Balas (AI) — Ketuk untuk Kirim",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PrimaryDark
                                )
                            }
                            Icon(
                                imageVector = if (showHelperPanel) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                                contentDescription = null,
                                tint = PrimaryAccent
                            )
                        }
                    }

                    AnimatedVisibility(visible = showHelperPanel) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            suggestedReplies.forEachIndexed { idx, opt ->
                                val (chipBg, chipInk) = when (opt.toneLabel.lowercase()) {
                                    "formal" -> PastelIndigo to PrimaryAccent
                                    "ramah" -> PastelMint to PastelMintInk
                                    else -> PastelAmber to PastelAmberInk
                                }
                                Surface(
                                    onClick = {
                                        if (!isLoading) {
                                            onSendReply(opt.hanzi, opt.pinyin, opt.meaningId)
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = CardSurface,
                                    border = BorderStroke(1.dp, SubtleBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ai_reply_option_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Surface(shape = RoundedCornerShape(6.dp), color = chipBg) {
                                                    Text(
                                                        text = opt.toneLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = chipInk,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = opt.hanzi,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = PrimaryDark
                                                )
                                            }
                                            if (showPinyin) {
                                                Text(
                                                    text = opt.pinyin,
                                                    fontFamily = PinyinFontFamily,
                                                    fontSize = 12.sp,
                                                    color = PrimaryAccent,
                                                    modifier = Modifier.padding(top = 2.dp)
                                                )
                                            }
                                            Text(
                                                text = opt.meaningId,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SecondaryText
                                            )
                                        }
                                        IconButton(onClick = { onSpeakMandarin(opt.hanzi) }) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = stringResource(R.string.cd_play_audio),
                                                tint = PrimaryAccent,
                                                modifier = Modifier.size(18.dp)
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

        // Message Composer Bar
        Surface(
            color = CardSurface,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Balas (Pinyin, Hanzi, atau Indonesia)...") },
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("roleplay_input_field"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryAccent,
                        unfocusedBorderColor = SubtleBorder
                    )
                )
                Surface(
                    onClick = {
                        val txt = inputText.trim()
                        if (txt.isNotEmpty() && !isLoading) {
                            inputText = ""
                            onSendReply(txt, "", "")
                        }
                    },
                    enabled = inputText.isNotBlank() && !isLoading,
                    shape = CircleShape,
                    color = if (inputText.isNotBlank() && !isLoading) PrimaryAccent else Color(0xFFCBD5E1),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("roleplay_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = stringResource(R.string.cd_send),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
