package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppDestination
import com.example.data.Profession
import com.example.ui.components.HaibeiLogoMark
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ModulesScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfessionOptionCard
import com.example.ui.screens.RoleplayScreen
import com.example.ui.screens.WorkChatScreen
import com.example.ui.theme.BackgroundTint
import com.example.ui.theme.CardSurface
import com.example.ui.theme.PastelIndigo
import com.example.ui.theme.PrimaryAccent
import com.example.ui.theme.PrimaryDark
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SubtleBorder
import com.example.viewmodel.HaibeiViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HaibeiApp(viewModel: HaibeiViewModel) {
    val prefsLoaded by viewModel.prefsLoaded.collectAsStateWithLifecycle()
    val prefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val flashcards by viewModel.flashcards.collectAsStateWithLifecycle()
    val progressList by viewModel.moduleProgress.collectAsStateWithLifecycle()
    val roleplaySessions by viewModel.roleplaySessions.collectAsStateWithLifecycle()
    val speakingText by viewModel.speakingText.collectAsStateWithLifecycle()
    val ttsNotice by viewModel.ttsNotice.collectAsStateWithLifecycle()

    val currentDestination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val selectedModuleId by viewModel.selectedModuleId.collectAsStateWithLifecycle()
    val showProfessionSheet by viewModel.showProfessionSheet.collectAsStateWithLifecycle()

    val isRefreshingPhrase by viewModel.isRefreshingDailyPhrase.collectAsStateWithLifecycle()
    val dailyPhraseError by viewModel.dailyPhraseError.collectAsStateWithLifecycle()

    val moduleQuizzes by viewModel.moduleQuizzes.collectAsStateWithLifecycle()
    val aiQuizIds by viewModel.moduleQuizIsAiGenerated.collectAsStateWithLifecycle()
    val isGeneratingQuiz by viewModel.isGeneratingQuiz.collectAsStateWithLifecycle()
    val quizError by viewModel.quizError.collectAsStateWithLifecycle()

    val laoshiMessages by viewModel.laoshiMessages.collectAsStateWithLifecycle()
    val laoshiStreamingText by viewModel.laoshiStreamingText.collectAsStateWithLifecycle()
    val isLaoshiLoading by viewModel.isLaoshiLoading.collectAsStateWithLifecycle()
    val laoshiError by viewModel.laoshiError.collectAsStateWithLifecycle()

    val activeScenario by viewModel.activeScenario.collectAsStateWithLifecycle()
    val roleplayMessages by viewModel.roleplayMessages.collectAsStateWithLifecycle()
    val roleplaySuggestions by viewModel.roleplaySuggestions.collectAsStateWithLifecycle()
    val isRoleplayLoading by viewModel.isRoleplayLoading.collectAsStateWithLifecycle()
    val roleplayError by viewModel.roleplayError.collectAsStateWithLifecycle()

    val translationState by viewModel.translationState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(ttsNotice) {
        val notice = ttsNotice
        if (!notice.isNullOrBlank()) {
            snackbarHostState.showSnackbar(notice)
            viewModel.dismissTtsNotice()
        }
    }

    if (!prefsLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundTint),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = PrimaryAccent)
        }
        return
    }

    if (prefs.profession == null) {
        OnboardingScreen(
            onConfirmProfession = { profession -> viewModel.selectProfession(profession) }
        )
        return
    }

    val activeProfession = prefs.profession ?: Profession.GENERAL

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundTint)
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        val mainContent: @Composable (Modifier) -> Unit = { contentModifier ->
            Box(
                modifier = contentModifier
                    .fillMaxSize()
                    .background(BackgroundTint),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 840.dp)
                ) {
                    when (currentDestination) {
                        AppDestination.HOME -> HomeScreen(
                            prefs = prefs,
                            progressList = progressList,
                            flashcards = flashcards,
                            dailyPhrase = viewModel.currentDailyPhrase(),
                            isRefreshingPhrase = isRefreshingPhrase,
                            dailyPhraseError = dailyPhraseError,
                            speakingText = speakingText,
                            onChangeProfessionClick = { viewModel.openProfessionSheet(true) },
                            onContinueLearning = { id -> viewModel.openModule(id) },
                            onRefreshDailyPhrase = { viewModel.refreshDailyPhraseWithAi() },
                            onSpeakMandarin = { hanzi -> viewModel.speakMandarin(hanzi) },
                            onSaveDailyPhrase = { phrase ->
                                viewModel.saveToFlashcards(
                                    hanzi = phrase.hanzi,
                                    pinyin = phrase.pinyin,
                                    meaningId = phrase.meaningId,
                                    usageTip = phrase.contextNote,
                                    category = "Frasa Harian",
                                    source = "Beranda AI"
                                )
                            },
                            onTogglePinyin = { viewModel.togglePinyin() },
                            onSelectSpeechRate = { rate -> viewModel.setSpeechRate(rate) },
                            onNavigate = { dest -> viewModel.selectDestination(dest) }
                        )

                        AppDestination.MODULES -> ModulesScreen(
                            selectedModuleId = selectedModuleId,
                            profession = activeProfession,
                            showPinyin = prefs.showPinyin,
                            speechRate = prefs.speechRate,
                            progressList = progressList,
                            flashcards = flashcards,
                            speakingText = speakingText,
                            customQuizzes = moduleQuizzes,
                            aiGeneratedQuizIds = aiQuizIds,
                            isGeneratingQuiz = isGeneratingQuiz,
                            quizError = quizError,
                            laoshiMessages = laoshiMessages,
                            laoshiStreamingText = laoshiStreamingText,
                            isLaoshiLoading = isLaoshiLoading,
                            laoshiError = laoshiError,
                            onOpenModule = { id -> viewModel.openModule(id) },
                            onCloseModule = { viewModel.closeModuleDetail() },
                            onTogglePinyin = { viewModel.togglePinyin() },
                            onSelectSpeechRate = { rate -> viewModel.setSpeechRate(rate) },
                            onSpeakMandarin = { hanzi -> viewModel.speakMandarin(hanzi) },
                            onSavePhrase = { hanzi, pinyin, meaning, tip, cat ->
                                viewModel.saveToFlashcards(
                                    hanzi = hanzi,
                                    pinyin = pinyin,
                                    meaningId = meaning,
                                    usageTip = tip,
                                    category = cat,
                                    source = "Modul"
                                )
                            },
                            onGenerateAiQuiz = { id -> viewModel.generateAiQuizForModule(id) },
                            onQuizCompleted = { id, score, total ->
                                viewModel.recordModuleQuizCompleted(id, score, total)
                            },
                            onMarkModuleDone = { id -> viewModel.markModuleCompleted(id) },
                            onAskLaoshi = { title, q -> viewModel.askLaoshi(title, q) }
                        )

                        AppDestination.ROLEPLAY -> RoleplayScreen(
                            activeScenario = activeScenario,
                            messages = roleplayMessages,
                            suggestedReplies = roleplaySuggestions,
                            isLoading = isRoleplayLoading,
                            error = roleplayError,
                            historySessions = roleplaySessions,
                            flashcards = flashcards,
                            showPinyin = prefs.showPinyin,
                            speechRate = prefs.speechRate,
                            speakingText = speakingText,
                            onStartScenario = { scenario -> viewModel.startRoleplayScenario(scenario) },
                            onStartCustomScenario = { prompt -> viewModel.startCustomRoleplay(prompt) },
                            onResumeSession = { session -> viewModel.resumeRoleplaySession(session) },
                            onDeleteSession = { id -> viewModel.deleteRoleplaySession(id) },
                            onCloseScenario = { viewModel.closeActiveRoleplay() },
                            onSendReply = { text, pinyin, meaning ->
                                viewModel.sendRoleplayReply(text, pinyin, meaning)
                            },
                            onSpeakMandarin = { hanzi -> viewModel.speakMandarin(hanzi) },
                            onTogglePinyin = { viewModel.togglePinyin() },
                            onSelectSpeechRate = { rate -> viewModel.setSpeechRate(rate) },
                            onSaveToFlashcard = { hanzi, pinyin, meaning, cat ->
                                viewModel.saveToFlashcards(
                                    hanzi = hanzi,
                                    pinyin = pinyin,
                                    meaningId = meaning,
                                    category = cat,
                                    source = "Roleplay AI"
                                )
                            }
                        )

                        AppDestination.WORK_CHAT -> WorkChatScreen(
                            profession = activeProfession,
                            translationState = translationState,
                            flashcards = flashcards,
                            showPinyin = prefs.showPinyin,
                            speechRate = prefs.speechRate,
                            speakingText = speakingText,
                            onTranslate = { msg -> viewModel.translateBusinessMessage(msg) },
                            onSpeakMandarin = { hanzi -> viewModel.speakMandarin(hanzi) },
                            onTogglePinyin = { viewModel.togglePinyin() },
                            onSelectSpeechRate = { rate -> viewModel.setSpeechRate(rate) },
                            onSaveToFlashcard = { hanzi, pinyin, meaning, tip ->
                                viewModel.saveToFlashcards(
                                    hanzi = hanzi,
                                    pinyin = pinyin,
                                    meaningId = meaning,
                                    usageTip = tip,
                                    category = "Chat Kerja",
                                    source = "Chat Kerja"
                                )
                            },
                            onCopiedNotice = { msg -> viewModel.notifyMessage(msg) }
                        )

                        AppDestination.FLASHCARDS -> FlashcardsScreen(
                            flashcards = flashcards,
                            showPinyin = prefs.showPinyin,
                            speechRate = prefs.speechRate,
                            speakingText = speakingText,
                            onTogglePinyin = { viewModel.togglePinyin() },
                            onSelectSpeechRate = { rate -> viewModel.setSpeechRate(rate) },
                            onSpeakMandarin = { hanzi, rate -> viewModel.speakMandarin(hanzi, rate) },
                            onToggleMastered = { card -> viewModel.toggleFlashcardMastered(card) },
                            onDeleteCard = { id -> viewModel.deleteFlashcard(id) }
                        )
                    }
                }
            }
        }

        if (useNavigationRail) {
            Scaffold(
                containerColor = BackgroundTint,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = CardSurface,
                        header = {
                            Spacer(modifier = Modifier.height(10.dp))
                            HaibeiLogoMark(size = 38.dp)
                            Spacer(modifier = Modifier.height(8.dp))
                        },
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            val (filledIcon, outlinedIcon) = destinationIcons(dest)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectDestination(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) filledIcon else outlinedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PrimaryAccent,
                                    selectedTextColor = PrimaryAccent,
                                    indicatorColor = PastelIndigo,
                                    unselectedIconColor = SecondaryText,
                                    unselectedTextColor = SecondaryText
                                ),
                                modifier = Modifier.testTag("nav_rail_${dest.route}")
                            )
                        }
                    }
                    VerticalDivider(color = SubtleBorder)
                    mainContent(Modifier.weight(1f))
                }
            }
        } else {
            Scaffold(
                containerColor = BackgroundTint,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CardSurface)
                    ) {
                        HorizontalDivider(color = SubtleBorder)
                        NavigationBar(
                            containerColor = CardSurface,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            AppDestination.entries.forEach { dest ->
                                val selected = currentDestination == dest
                                val (filledIcon, outlinedIcon) = destinationIcons(dest)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectDestination(dest) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) filledIcon else outlinedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PrimaryAccent,
                                        selectedTextColor = PrimaryAccent,
                                        indicatorColor = PastelIndigo,
                                        unselectedIconColor = SecondaryText,
                                        unselectedTextColor = SecondaryText
                                    ),
                                    modifier = Modifier.testTag("nav_bar_${dest.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                mainContent(Modifier.padding(innerPadding))
            }
        }
    }

    // Profession Switcher Modal Bottom Sheet
    if (showProfessionSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { viewModel.openProfessionSheet(false) },
            sheetState = sheetState,
            containerColor = CardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Ubah Profesi / Bidang Kerja",
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryDark
                )
                Text(
                    text = "AI akan langsung menyesuaikan contoh frasa harian, kuis, dan roleplay Anda.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
                Profession.entries.forEach { prof ->
                    ProfessionOptionCard(
                        profession = prof,
                        isSelected = prof == activeProfession,
                        onClick = { viewModel.selectProfession(prof) }
                    )
                }
            }
        }
    }
}

private fun destinationIcons(dest: AppDestination): Pair<ImageVector, ImageVector> = when (dest) {
    AppDestination.HOME -> Icons.Filled.Home to Icons.Outlined.Home
    AppDestination.MODULES -> Icons.AutoMirrored.Filled.MenuBook to Icons.AutoMirrored.Outlined.MenuBook
    AppDestination.ROLEPLAY -> Icons.Filled.ChatBubble to Icons.Outlined.ChatBubbleOutline
    AppDestination.WORK_CHAT -> Icons.Filled.Translate to Icons.Outlined.Translate
    AppDestination.FLASHCARDS -> Icons.Filled.Style to Icons.Outlined.Style
}
