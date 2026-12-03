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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.LaoshiChatMessage
import com.example.data.LearningModule
import com.example.data.ModuleProgressEntity
import com.example.data.Profession
import com.example.data.QuizQuestion
import com.example.data.ToneDrillItem
import com.example.ui.components.AiErrorCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.MandarinPhraseCard
import com.example.ui.components.SmallAudioChip
import com.example.ui.components.StudyControlsPillRow
import com.example.ui.theme.BrandGradientBrush
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.CardSurface
import com.example.ui.theme.PastelAmber
import com.example.ui.theme.PastelAmberInk
import com.example.ui.theme.PastelIndigo
import com.example.ui.theme.PastelMint
import com.example.ui.theme.PastelMintInk
import com.example.ui.theme.PastelRose
import com.example.ui.theme.PastelRoseInk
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
fun ModulesScreen(
    selectedModuleId: Int?,
    profession: Profession,
    showPinyin: Boolean,
    speechRate: Float,
    progressList: List<ModuleProgressEntity>,
    flashcards: List<FlashcardEntity>,
    speakingText: String?,
    customQuizzes: Map<Int, List<QuizQuestion>>,
    aiGeneratedQuizIds: Set<Int>,
    isGeneratingQuiz: Boolean,
    quizError: String?,
    laoshiMessages: List<LaoshiChatMessage>,
    laoshiStreamingText: String,
    isLaoshiLoading: Boolean,
    laoshiError: String?,
    onOpenModule: (Int) -> Unit,
    onCloseModule: () -> Unit,
    onTogglePinyin: () -> Unit,
    onSelectSpeechRate: (Float) -> Unit,
    onSpeakMandarin: (String) -> Unit,
    onSavePhrase: (hanzi: String, pinyin: String, meaning: String, tip: String, category: String) -> Unit,
    onGenerateAiQuiz: (Int) -> Unit,
    onQuizCompleted: (moduleId: Int, score: Int, total: Int) -> Unit,
    onMarkModuleDone: (Int) -> Unit,
    onAskLaoshi: (moduleTitle: String, question: String) -> Unit
) {
    val activeModule = selectedModuleId?.let { id -> CurriculumData.modules.find { it.id == id } }
    if (activeModule != null) {
        ModuleDetailView(
            module = activeModule,
            profession = profession,
            showPinyin = showPinyin,
            speechRate = speechRate,
            progress = progressList.find { it.moduleId == activeModule.id },
            savedHanziSet = flashcards.map { it.hanzi }.toSet(),
            speakingText = speakingText,
            quizQuestions = customQuizzes[activeModule.id] ?: activeModule.starterQuiz,
            isAiQuiz = aiGeneratedQuizIds.contains(activeModule.id),
            isGeneratingQuiz = isGeneratingQuiz,
            quizError = quizError,
            laoshiMessages = laoshiMessages,
            laoshiStreamingText = laoshiStreamingText,
            isLaoshiLoading = isLaoshiLoading,
            laoshiError = laoshiError,
            onBack = onCloseModule,
            onTogglePinyin = onTogglePinyin,
            onSelectSpeechRate = onSelectSpeechRate,
            onSpeakMandarin = onSpeakMandarin,
            onSavePhrase = onSavePhrase,
            onGenerateAiQuiz = { onGenerateAiQuiz(activeModule.id) },
            onQuizCompleted = { score, total -> onQuizCompleted(activeModule.id, score, total) },
            onMarkModuleDone = { onMarkModuleDone(activeModule.id) },
            onAskLaoshi = { q -> onAskLaoshi("${activeModule.badge}: ${activeModule.title}", q) }
        )
    } else {
        ModulesOverviewList(
            showPinyin = showPinyin,
            speechRate = speechRate,
            progressList = progressList,
            onTogglePinyin = onTogglePinyin,
            onSelectSpeechRate = onSelectSpeechRate,
            onOpenModule = onOpenModule
        )
    }
}

@Composable
private fun ModulesOverviewList(
    showPinyin: Boolean,
    speechRate: Float,
    progressList: List<ModuleProgressEntity>,
    onTogglePinyin: () -> Unit,
    onSelectSpeechRate: (Float) -> Unit,
    onOpenModule: (Int) -> Unit
) {
    val pastelBadges = listOf(
        PastelSky to PastelSkyInk,
        PastelViolet to PastelVioletInk,
        PastelMint to PastelMintInk,
        PastelAmber to PastelAmberInk,
        PastelRose to PastelRoseInk
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Kurikulum Pemula Bisnis",
                style = MaterialTheme.typography.headlineMedium,
                color = PrimaryDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "5 modul terstruktur 5–10 menit dilengkapi 3 lapis (Hanzi, Pinyin, Indonesia), Laoshi AI, dan Kuis AI dinamis.",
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

        itemsIndexed(CurriculumData.modules) { index, module ->
            val progress = progressList.find { it.moduleId == module.id }
            val (badgeBg, badgeInk) = pastelBadges[index % pastelBadges.size]

            Surface(
                onClick = { onOpenModule(module.id) },
                shape = RoundedCornerShape(20.dp),
                color = CardSurface,
                border = BorderStroke(
                    width = if (progress?.isCompleted == true) 1.5.dp else 1.dp,
                    color = if (progress?.isCompleted == true) PastelMintInk.copy(alpha = 0.45f) else SubtleBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("module_card_${module.id}")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(10.dp), color = badgeBg) {
                                Text(
                                    text = module.badge,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = badgeInk,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = SecondaryText,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${module.durationMinutes} mnt",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SecondaryText
                                )
                            }
                        }

                        if (progress?.isCompleted == true) {
                            Surface(shape = RoundedCornerShape(10.dp), color = PastelMint) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = PastelMintInk,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Selesai",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PastelMintInk
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = module.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = PrimaryDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = module.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${module.phrases.size} frasa inti • ${if (progress != null && progress.quizBestScore > 0) "Skor kuis: ${progress.quizBestScore}/${progress.quizTotalQuestions}" else "5 soal kuis + AI"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryAccent
                        )
                        Text(
                            text = "Buka Modul →",
                            style = MaterialTheme.typography.labelLarge,
                            color = PrimaryAccent
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModuleDetailView(
    module: LearningModule,
    profession: Profession,
    showPinyin: Boolean,
    speechRate: Float,
    progress: ModuleProgressEntity?,
    savedHanziSet: Set<String>,
    speakingText: String?,
    quizQuestions: List<QuizQuestion>,
    isAiQuiz: Boolean,
    isGeneratingQuiz: Boolean,
    quizError: String?,
    laoshiMessages: List<LaoshiChatMessage>,
    laoshiStreamingText: String,
    isLaoshiLoading: Boolean,
    laoshiError: String?,
    onBack: () -> Unit,
    onTogglePinyin: () -> Unit,
    onSelectSpeechRate: (Float) -> Unit,
    onSpeakMandarin: (String) -> Unit,
    onSavePhrase: (hanzi: String, pinyin: String, meaning: String, tip: String, category: String) -> Unit,
    onGenerateAiQuiz: () -> Unit,
    onQuizCompleted: (score: Int, total: Int) -> Unit,
    onMarkModuleDone: () -> Unit,
    onAskLaoshi: (String) -> Unit
) {
    BackHandler { onBack() }

    var activeTab by remember(module.id) { mutableIntStateOf(0) } // 0 = Materi, 1 = Kuis AI
    var showLaoshiSheet by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Detail Top Bar
        Surface(
            color = CardSurface,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("module_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = PrimaryDark
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = module.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryAccent
                        )
                        Text(
                            text = module.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryDark,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BrandGradientBrush)
                    ) {
                        Surface(
                            onClick = { showLaoshiSheet = true },
                            color = Color.Transparent,
                            modifier = Modifier.testTag("ask_laoshi_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Tanya Laoshi AI",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ModuleTabPill(
                        label = "Materi & Frasa",
                        icon = Icons.Default.School,
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        modifier = Modifier.weight(1f).testTag("module_tab_materi")
                    )
                    ModuleTabPill(
                        label = "Latihan Kuis",
                        icon = Icons.Default.Quiz,
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        modifier = Modifier.weight(1f).testTag("module_tab_kuis")
                    )
                }
            }
        }

        if (activeTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    StudyControlsPillRow(
                        showPinyin = showPinyin,
                        speechRate = speechRate,
                        onTogglePinyin = onTogglePinyin,
                        onSelectSpeechRate = onSelectSpeechRate
                    )
                }

                // Concept Overview Card
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PastelIndigo.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, PrimaryAccent.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = module.keyConceptTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryDark
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = module.overviewNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            module.keyConcepts.forEach { concept ->
                                Row(modifier = Modifier.padding(vertical = 3.dp)) {
                                    Text("• ", color = PrimaryAccent, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = concept,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PrimaryDark
                                    )
                                }
                            }
                        }
                    }
                }

                // Module 1 Interactive Tone Drill (Latihan Tebak Nada)
                if (module.toneDrills.isNotEmpty()) {
                    item {
                        ToneGuessingDrillCard(
                            drills = module.toneDrills,
                            speakingText = speakingText,
                            onSpeak = onSpeakMandarin
                        )
                    }
                }

                item {
                    Text(
                        text = "Frasa Praktis (3 Lapis: Hanzi • Pinyin • Arti)",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryDark
                    )
                }

                items(module.phrases, key = { it.id }) { phrase ->
                    MandarinPhraseCard(
                        hanzi = phrase.hanzi,
                        pinyin = phrase.pinyin,
                        meaningId = phrase.meaningId,
                        showPinyin = showPinyin,
                        isSpeaking = speakingText == phrase.hanzi,
                        isSaved = savedHanziSet.contains(phrase.hanzi),
                        onSpeak = { onSpeakMandarin(phrase.hanzi) },
                        onSaveFlashcard = {
                            onSavePhrase(
                                phrase.hanzi,
                                phrase.pinyin,
                                phrase.meaningId,
                                phrase.usageTip,
                                "${module.badge} • ${module.title.take(18)}"
                            )
                        },
                        usageTip = phrase.usageTip,
                        badgeText = phrase.toneHint
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (progress?.isCompleted != true) {
                            Surface(
                                onClick = onMarkModuleDone,
                                shape = RoundedCornerShape(16.dp),
                                color = PastelMint,
                                border = BorderStroke(1.dp, PastelMintInk.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("mark_module_done_button")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Tandai Selesai",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PastelMintInk
                                    )
                                }
                            }
                        }
                        GradientActionButton(
                            text = "Lanjut Kuis AI",
                            onClick = { activeTab = 1 },
                            modifier = Modifier.weight(1f),
                            testTag = "goto_quiz_button"
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        } else {
            ModuleQuizSection(
                module = module,
                showPinyin = showPinyin,
                questions = quizQuestions,
                isAiQuiz = isAiQuiz,
                isGeneratingQuiz = isGeneratingQuiz,
                quizError = quizError,
                onGenerateAiQuiz = onGenerateAiQuiz,
                onSpeakMandarin = onSpeakMandarin,
                onQuizCompleted = onQuizCompleted
            )
        }
    }

    if (showLaoshiSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showLaoshiSheet = false },
            sheetState = sheetState,
            containerColor = CardSurface
        ) {
            LaoshiTutorSheetContent(
                module = module,
                profession = profession,
                messages = laoshiMessages,
                streamingText = laoshiStreamingText,
                isLoading = isLaoshiLoading,
                error = laoshiError,
                onAsk = onAskLaoshi,
                onClose = { showLaoshiSheet = false }
            )
        }
    }
}

@Composable
private fun ModuleTabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) PastelIndigo else Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, if (selected) PrimaryAccent else SubtleBorder),
        modifier = modifier.heightIn(min = 44.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) PrimaryAccent else SecondaryText,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) PrimaryDark else SecondaryText
            )
        }
    }
}

@Composable
private fun ToneGuessingDrillCard(
    drills: List<ToneDrillItem>,
    speakingText: String?,
    onSpeak: (String) -> Unit
) {
    var drillIdx by remember { mutableIntStateOf(0) }
    var pickedTone by remember(drillIdx) { mutableStateOf<Int?>(null) }
    val item = drills[drillIdx % drills.size]
    val toneLabels = listOf(
        1 to "Nada 1 (ā) Datar",
        2 to "Nada 2 (á) Naik",
        3 to "Nada 3 (ǎ) Turun-Naik",
        4 to "Nada 4 (à) Turun Tegas"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        border = BorderStroke(1.5.dp, BrandViolet.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Latihan Tebak Nada (${drillIdx + 1}/${drills.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryDark
                )
                SmallAudioChip(
                    label = "Dengar",
                    isSpeaking = speakingText == item.hanzi,
                    onClick = { onSpeak(item.hanzi) }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Dengarkan bunyi '${item.syllableBase}' (${item.hanzi}) lalu tebak nadanya:",
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                toneLabels.take(2).forEach { (toneNum, label) ->
                    ToneOptionChip(
                        label = label,
                        isSelected = pickedTone == toneNum,
                        isCorrect = pickedTone != null && toneNum == item.correctTone,
                        isWrong = pickedTone == toneNum && toneNum != item.correctTone,
                        onClick = { pickedTone = toneNum },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                toneLabels.drop(2).forEach { (toneNum, label) ->
                    ToneOptionChip(
                        label = label,
                        isSelected = pickedTone == toneNum,
                        isCorrect = pickedTone != null && toneNum == item.correctTone,
                        isWrong = pickedTone == toneNum && toneNum != item.correctTone,
                        onClick = { pickedTone = toneNum },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            AnimatedVisibility(visible = pickedTone != null) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    val correct = pickedTone == item.correctTone
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (correct) PastelMint else PastelAmber,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (correct) {
                                    "Tepat! ${item.hanzi} (${item.pinyinWithTone}) = ${item.meaningId}"
                                } else {
                                    "Jawaban benar: Nada ${item.correctTone} → ${item.hanzi} (${item.pinyinWithTone}) = ${item.meaningId}"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (correct) PastelMintInk else PastelAmberInk
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Contoh: ${item.businessExample}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PrimaryDark
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        onClick = { drillIdx = (drillIdx + 1) % drills.size },
                        shape = RoundedCornerShape(12.dp),
                        color = PastelIndigo,
                        modifier = Modifier.align(Alignment.End).heightIn(min = 44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text("Kata Berikutnya →", style = MaterialTheme.typography.labelMedium, color = PrimaryAccent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToneOptionChip(
    label: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    isWrong: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when {
        isCorrect -> PastelMint
        isWrong -> Color(0xFFFEE2E2)
        isSelected -> PastelIndigo
        else -> Color(0xFFF8FAFC)
    }
    val border = when {
        isCorrect -> PastelMintInk
        isWrong -> Color(0xFFDC2626)
        isSelected -> PrimaryAccent
        else -> SubtleBorder
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PrimaryDark
            )
        }
    }
}

@Composable
private fun ModuleQuizSection(
    module: LearningModule,
    showPinyin: Boolean,
    questions: List<QuizQuestion>,
    isAiQuiz: Boolean,
    isGeneratingQuiz: Boolean,
    quizError: String?,
    onGenerateAiQuiz: () -> Unit,
    onSpeakMandarin: (String) -> Unit,
    onQuizCompleted: (score: Int, total: Int) -> Unit
) {
    val selectedAnswers = remember(questions) { mutableStateMapOf<Int, Int>() }
    var submitted by remember(questions) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAiQuiz) "Kuis Dinamis AI (${questions.size} Soal)" else "Kuis Evaluasi ${module.badge}",
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryDark
                            )
                            Text(
                                text = "Buat variasi 5 soal baru sesuai bidang kerja Anda kapan saja.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    GradientActionButton(
                        text = if (isGeneratingQuiz) "AI Sedang Membuat 5 Soal..." else "Generate Latihan Baru (AI)",
                        onClick = onGenerateAiQuiz,
                        enabled = !isGeneratingQuiz,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "generate_ai_quiz_button",
                        leadingIcon = {
                            if (isGeneratingQuiz) {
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

        if (quizError != null) {
            item {
                AiErrorCard(message = quizError, onRetry = onGenerateAiQuiz)
            }
        }

        itemsIndexed(questions) { qIdx, q ->
            val picked = selectedAnswers[qIdx]
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Soal ${qIdx + 1} dari ${questions.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = q.question,
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryDark
                    )

                    if (q.hanziPrompt.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PastelIndigo.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = q.hanziPrompt,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PrimaryDark
                                    )
                                    if (showPinyin && q.pinyinPrompt.isNotBlank()) {
                                        Text(
                                            text = q.pinyinPrompt,
                                            fontFamily = PinyinFontFamily,
                                            fontSize = 14.sp,
                                            color = PrimaryAccent
                                        )
                                    }
                                }
                                IconButton(onClick = { onSpeakMandarin(q.hanziPrompt) }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = stringResource(R.string.cd_play_audio),
                                        tint = PrimaryAccent
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    q.options.forEachIndexed { optIdx, optText ->
                        val isChosen = picked == optIdx
                        val showResult = submitted || picked != null
                        val isCorrectOpt = optIdx == q.correctIndex
                        val bg = when {
                            showResult && isCorrectOpt -> PastelMint
                            showResult && isChosen && !isCorrectOpt -> Color(0xFFFEE2E2)
                            isChosen -> PastelIndigo
                            else -> Color(0xFFF8FAFC)
                        }
                        val border = when {
                            showResult && isCorrectOpt -> PastelMintInk
                            showResult && isChosen && !isCorrectOpt -> Color(0xFFDC2626)
                            isChosen -> PrimaryAccent
                            else -> SubtleBorder
                        }
                        Surface(
                            onClick = {
                                if (picked == null) {
                                    selectedAnswers[qIdx] = optIdx
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = bg,
                            border = BorderStroke(1.dp, border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${('A' + optIdx)}. ",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PrimaryAccent
                                )
                                Text(
                                    text = optText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PrimaryDark
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = picked != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PastelSky.copy(alpha = 0.6f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        ) {
                            Text(
                                text = "Penjelasan: ${q.explanation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PastelSkyInk,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            val score = questions.indices.count { i -> selectedAnswers[i] == questions[i].correctIndex }
            val allAnswered = selectedAnswers.size == questions.size && questions.isNotEmpty()
            if (submitted) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PastelMint,
                    border = BorderStroke(1.dp, PastelMintInk.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Skor Anda: $score / ${questions.size}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = PastelMintInk
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (score >= 3) {
                                "Hebat! Progres modul Anda telah tersimpan. Coba 'Generate Latihan Baru (AI)' untuk mengasah variasi baru."
                            } else {
                                "Bagus sudah mencoba! Tinjau penjelasan di atas lalu coba latihan baru."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = PrimaryDark
                        )
                    }
                }
            } else {
                GradientActionButton(
                    text = if (allAnswered) "Simpan Skor Kuis ($score/${questions.size})" else "Jawab Semua Soal (${selectedAnswers.size}/${questions.size})",
                    onClick = {
                        submitted = true
                        onQuizCompleted(score, questions.size)
                    },
                    enabled = allAnswered,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "submit_quiz_button"
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun LaoshiTutorSheetContent(
    module: LearningModule,
    profession: Profession,
    messages: List<LaoshiChatMessage>,
    streamingText: String,
    isLoading: Boolean,
    error: String?,
    onAsk: (String) -> Unit,
    onClose: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(BrandGradientBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Tanya Laoshi AI", style = MaterialTheme.typography.titleLarge, color = PrimaryDark)
                    Text(
                        text = "${module.badge} • Konteks ${profession.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
            }
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.cd_close),
                    tint = SecondaryText
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (messages.isEmpty() && !isLoading) {
            Text(
                text = "Pertanyaan populer untuk mulai:",
                style = MaterialTheme.typography.labelMedium,
                color = SecondaryText
            )
            Spacer(modifier = Modifier.height(8.dp))
            module.suggestedLaoshiQuestions.forEach { suggestion ->
                Surface(
                    onClick = { onAsk(suggestion) },
                    shape = RoundedCornerShape(14.dp),
                    color = PastelIndigo.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, PrimaryAccent.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        text = suggestion,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = PrimaryDark,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (msg.isUser) PrimaryAccent else Color(0xFFF5F7FF),
                            border = if (msg.isUser) null else BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.fillMaxWidth(0.88f)
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isUser) Color.White else PrimaryDark,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                if (isLoading) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF5F7FF),
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.fillMaxWidth(0.88f)
                        ) {
                            if (streamingText.isNotBlank()) {
                                Text(
                                    text = streamingText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PrimaryDark,
                                    modifier = Modifier.padding(12.dp)
                                )
                            } else {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = PrimaryAccent
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Laoshi AI sedang mengetik...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryText
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (error != null) {
            AiErrorCard(message = error)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Tanya Laoshi (cth: Kapan pakai Nín?)") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("laoshi_input_field"),
                shape = RoundedCornerShape(16.dp),
                singleLine = false,
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryAccent,
                    unfocusedBorderColor = SubtleBorder
                )
            )
            Surface(
                onClick = {
                    val q = inputText.trim()
                    if (q.isNotEmpty()) {
                        inputText = ""
                        onAsk(q)
                    }
                },
                enabled = inputText.isNotBlank() && !isLoading,
                shape = CircleShape,
                color = if (inputText.isNotBlank() && !isLoading) PrimaryAccent else Color(0xFFCBD5E1),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("laoshi_send_button")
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
