package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.HaibeiAiService
import com.example.audio.MandarinTtsManager
import com.example.data.AppDestination
import com.example.data.AsyncState
import com.example.data.BusinessTranslationResult
import com.example.data.CurriculumData
import com.example.data.DailyPhrase
import com.example.data.FlashcardEntity
import com.example.data.HaibeiDatabase
import com.example.data.HaibeiLocalRepository
import com.example.data.LaoshiChatMessage
import com.example.data.ModuleProgressEntity
import com.example.data.Profession
import com.example.data.QuizQuestion
import com.example.data.RoleplayMessage
import com.example.data.RoleplayReplyOption
import com.example.data.RoleplayScenario
import com.example.data.RoleplaySessionEntity
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "HaibeiViewModel"

class HaibeiViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application)
    private val localRepo = HaibeiLocalRepository(HaibeiDatabase.getInstance(application))
    private val aiService = HaibeiAiService()
    private val ttsManager = MandarinTtsManager(application)

    // --- Core Reactive State ---

    private val _prefsLoaded = MutableStateFlow(false)
    val prefsLoaded: StateFlow<Boolean> = _prefsLoaded.asStateFlow()

    val userPrefs: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserPreferences()
    )

    val flashcards: StateFlow<List<FlashcardEntity>> = localRepo.flashcards.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val moduleProgress: StateFlow<List<ModuleProgressEntity>> = localRepo.moduleProgress.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val roleplaySessions: StateFlow<List<RoleplaySessionEntity>> = localRepo.roleplaySessions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val speakingText: StateFlow<String?> = ttsManager.speakingText
    val ttsNotice: StateFlow<String?> = ttsManager.ttsNotice

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    // --- Navigation State ---

    private val _currentDestination = MutableStateFlow(AppDestination.HOME)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _selectedModuleId = MutableStateFlow<Int?>(null)
    val selectedModuleId: StateFlow<Int?> = _selectedModuleId.asStateFlow()

    private val _showProfessionSheet = MutableStateFlow(false)
    val showProfessionSheet: StateFlow<Boolean> = _showProfessionSheet.asStateFlow()

    // --- Daily Phrase State ---

    private val _isRefreshingDailyPhrase = MutableStateFlow(false)
    val isRefreshingDailyPhrase: StateFlow<Boolean> = _isRefreshingDailyPhrase.asStateFlow()

    private val _dailyPhraseError = MutableStateFlow<String?>(null)
    val dailyPhraseError: StateFlow<String?> = _dailyPhraseError.asStateFlow()

    // --- Module Dynamic Quiz & Laoshi Tutor State ---

    private val _moduleQuizzes = MutableStateFlow<Map<Int, List<QuizQuestion>>>(emptyMap())
    val moduleQuizzes: StateFlow<Map<Int, List<QuizQuestion>>> = _moduleQuizzes.asStateFlow()

    private val _moduleQuizIsAiGenerated = MutableStateFlow<Set<Int>>(emptySet())
    val moduleQuizIsAiGenerated: StateFlow<Set<Int>> = _moduleQuizIsAiGenerated.asStateFlow()

    private val _isGeneratingQuiz = MutableStateFlow(false)
    val isGeneratingQuiz: StateFlow<Boolean> = _isGeneratingQuiz.asStateFlow()

    private val _quizError = MutableStateFlow<String?>(null)
    val quizError: StateFlow<String?> = _quizError.asStateFlow()

    private val _laoshiMessages = MutableStateFlow<List<LaoshiChatMessage>>(emptyList())
    val laoshiMessages: StateFlow<List<LaoshiChatMessage>> = _laoshiMessages.asStateFlow()

    private val _laoshiStreamingText = MutableStateFlow("")
    val laoshiStreamingText: StateFlow<String> = _laoshiStreamingText.asStateFlow()

    private val _isLaoshiLoading = MutableStateFlow(false)
    val isLaoshiLoading: StateFlow<Boolean> = _isLaoshiLoading.asStateFlow()

    private val _laoshiError = MutableStateFlow<String?>(null)
    val laoshiError: StateFlow<String?> = _laoshiError.asStateFlow()

    // --- Roleplay State ---

    private val _activeScenario = MutableStateFlow<RoleplayScenario?>(null)
    val activeScenario: StateFlow<RoleplayScenario?> = _activeScenario.asStateFlow()

    private val _activeSessionId = MutableStateFlow<Long?>(null)

    private val _roleplayMessages = MutableStateFlow<List<RoleplayMessage>>(emptyList())
    val roleplayMessages: StateFlow<List<RoleplayMessage>> = _roleplayMessages.asStateFlow()

    private val _roleplaySuggestions = MutableStateFlow<List<RoleplayReplyOption>>(emptyList())
    val roleplaySuggestions: StateFlow<List<RoleplayReplyOption>> = _roleplaySuggestions.asStateFlow()

    private val _isRoleplayLoading = MutableStateFlow(false)
    val isRoleplayLoading: StateFlow<Boolean> = _isRoleplayLoading.asStateFlow()

    private val _roleplayError = MutableStateFlow<String?>(null)
    val roleplayError: StateFlow<String?> = _roleplayError.asStateFlow()

    // --- Work Chat Translator State ---

    private val _translationState = MutableStateFlow<AsyncState<BusinessTranslationResult>>(AsyncState.Idle)
    val translationState: StateFlow<AsyncState<BusinessTranslationResult>> = _translationState.asStateFlow()

    init {
        viewModelScope.launch {
            localRepo.ensureSeeded()
        }
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                ttsManager.setSpeechRate(prefs.speechRate)
                if (!_prefsLoaded.value) {
                    _prefsLoaded.value = true
                    if (prefs.profession != null) {
                        prefsRepo.touchDailyActivity()
                    }
                }
            }
        }
    }

    // --- Navigation & Preferences Actions ---

    fun selectDestination(dest: AppDestination) {
        _currentDestination.value = dest
        if (dest != AppDestination.MODULES) {
            _selectedModuleId.value = null
        }
    }

    fun openModule(moduleId: Int) {
        _currentDestination.value = AppDestination.MODULES
        _selectedModuleId.value = moduleId
        _quizError.value = null
        _laoshiMessages.value = emptyList()
        _laoshiStreamingText.value = ""
        _laoshiError.value = null
        viewModelScope.launch {
            prefsRepo.setLastModuleId(moduleId)
            prefsRepo.touchDailyActivity()
            localRepo.recordModuleStudy(moduleId, viewedCount = 3)
        }
    }

    fun closeModuleDetail() {
        _selectedModuleId.value = null
        _laoshiMessages.value = emptyList()
        _laoshiStreamingText.value = ""
    }

    fun openProfessionSheet(show: Boolean) {
        _showProfessionSheet.value = show
    }

    fun selectProfession(profession: Profession) {
        viewModelScope.launch {
            prefsRepo.setProfession(profession)
            prefsRepo.touchDailyActivity()
            _showProfessionSheet.value = false
            _dailyPhraseError.value = null
            _snackbarEvents.tryEmit("Profil profesi diatur ke ${profession.label}")
        }
    }

    fun togglePinyin() {
        viewModelScope.launch {
            prefsRepo.setShowPinyin(!userPrefs.value.showPinyin)
        }
    }

    fun setSpeechRate(rate: Float) {
        ttsManager.setSpeechRate(rate)
        viewModelScope.launch {
            prefsRepo.setSpeechRate(rate)
        }
    }

    fun speakMandarin(hanzi: String, rateOverride: Float? = null) {
        ttsManager.speak(hanzi, rateOverride)
    }

    fun stopAudio() {
        ttsManager.stop()
    }

    fun dismissTtsNotice() {
        ttsManager.dismissNotice()
    }

    fun notifyMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    // --- Daily Business Phrase (AI) ---

    fun currentDailyPhrase(): DailyPhrase {
        val prof = userPrefs.value.profession ?: Profession.GENERAL
        val cached = userPrefs.value.cachedDailyPhrase
        return if (cached != null && cached.professionTag == prof.label) {
            cached
        } else {
            CurriculumData.defaultDailyPhraseFor(prof)
        }
    }

    fun refreshDailyPhraseWithAi() {
        if (_isRefreshingDailyPhrase.value) return
        val prof = userPrefs.value.profession ?: Profession.GENERAL
        val previousHanzi = currentDailyPhrase().hanzi
        viewModelScope.launch {
            _isRefreshingDailyPhrase.value = true
            _dailyPhraseError.value = null
            try {
                val phrase = aiService.generateDailyPhrase(prof, avoidHanzi = previousHanzi)
                prefsRepo.saveCachedDailyPhrase(phrase)
                prefsRepo.touchDailyActivity()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Daily phrase generation timed out", e)
                _dailyPhraseError.value = "Waktu permintaan AI habis. Silakan coba lagi."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate daily phrase", e)
                _dailyPhraseError.value = e.localizedMessage ?: "Gagal memuat frasa baru dari AI."
            } finally {
                _isRefreshingDailyPhrase.value = false
            }
        }
    }

    // --- Module Progress, Dynamic AI Quiz & Laoshi Tutor ---

    fun recordModuleQuizCompleted(moduleId: Int, score: Int, total: Int) {
        viewModelScope.launch {
            localRepo.recordQuizResult(moduleId, score, total)
            prefsRepo.touchDailyActivity()
        }
    }

    fun markModuleCompleted(moduleId: Int) {
        viewModelScope.launch {
            localRepo.markModuleCompleted(moduleId)
            prefsRepo.touchDailyActivity()
            _snackbarEvents.tryEmit("Modul $moduleId ditandai selesai!")
        }
    }

    fun generateAiQuizForModule(moduleId: Int) {
        if (_isGeneratingQuiz.value) return
        val module = CurriculumData.modules.find { it.id == moduleId } ?: return
        val prof = userPrefs.value.profession ?: Profession.GENERAL
        val vocabSummary = module.phrases.joinToString("; ") { "${it.hanzi} (${it.pinyin}) = ${it.meaningId}" }

        viewModelScope.launch {
            _isGeneratingQuiz.value = true
            _quizError.value = null
            try {
                val generated = aiService.generateModuleQuiz(
                    profession = prof,
                    moduleTitle = "${module.badge}: ${module.title}",
                    vocabSummary = vocabSummary
                )
                if (generated.isNotEmpty()) {
                    _moduleQuizzes.value = _moduleQuizzes.value + (moduleId to generated)
                    _moduleQuizIsAiGenerated.value = _moduleQuizIsAiGenerated.value + moduleId
                    prefsRepo.touchDailyActivity()
                    _snackbarEvents.tryEmit("5 soal latihan baru dari AI siap dikerjakan!")
                } else {
                    _quizError.value = "AI tidak mengembalikan soal kuis. Coba lagi."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI quiz generation timed out", e)
                _quizError.value = "Pembuatan kuis AI kehabisan waktu. Coba ketuk ulang."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI quiz generation failed", e)
                _quizError.value = e.localizedMessage ?: "Gagal membuat latihan baru dengan AI."
            } finally {
                _isGeneratingQuiz.value = false
            }
        }
    }

    fun askLaoshi(moduleTitle: String, question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _isLaoshiLoading.value) return
        val prof = userPrefs.value.profession ?: Profession.GENERAL
        val previousHistory = _laoshiMessages.value
        val userMsg = LaoshiChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = trimmed
        )
        _laoshiMessages.value = previousHistory + userMsg
        _laoshiStreamingText.value = ""
        _laoshiError.value = null

        viewModelScope.launch {
            _isLaoshiLoading.value = true
            try {
                val finalAnswer = aiService.askLaoshiStream(
                    profession = prof,
                    moduleTitle = moduleTitle,
                    history = previousHistory,
                    question = trimmed,
                    onChunk = { partial ->
                        _laoshiStreamingText.value = partial
                    }
                )
                _laoshiMessages.value = _laoshiMessages.value + LaoshiChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = finalAnswer
                )
                _laoshiStreamingText.value = ""
                prefsRepo.touchDailyActivity()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Laoshi AI streaming timed out", e)
                _laoshiError.value = "Laoshi AI kehabisan waktu. Silakan kirim ulang pertanyaan Anda."
                _laoshiStreamingText.value = ""
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Laoshi AI error", e)
                _laoshiError.value = e.localizedMessage ?: "Gagal terhubung ke Laoshi AI."
                _laoshiStreamingText.value = ""
            } finally {
                _isLaoshiLoading.value = false
            }
        }
    }

    // --- Interactive Roleplay AI ---

    fun startRoleplayScenario(scenario: RoleplayScenario) {
        _activeScenario.value = scenario
        _activeSessionId.value = null
        _roleplayMessages.value = emptyList()
        _roleplaySuggestions.value = emptyList()
        _roleplayError.value = null

        val prof = userPrefs.value.profession ?: Profession.GENERAL
        viewModelScope.launch {
            _isRoleplayLoading.value = true
            try {
                val opening = aiService.startRoleplayOpening(prof, scenario)
                val firstMsg = RoleplayMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    hanzi = opening.aiHanzi,
                    pinyin = opening.aiPinyin,
                    meaningId = opening.aiMeaningId,
                    feedbackId = opening.feedbackId
                )
                val updatedMessages = listOf(firstMsg)
                _roleplayMessages.value = updatedMessages
                _roleplaySuggestions.value = opening.suggestedReplies
                val savedId = localRepo.saveRoleplaySession(null, scenario, updatedMessages)
                _activeSessionId.value = savedId
                prefsRepo.touchDailyActivity()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Roleplay opening timed out", e)
                _roleplayError.value = "Koneksi roleplay AI kehabisan waktu. Ketuk coba lagi."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Roleplay opening failed", e)
                _roleplayError.value = e.localizedMessage ?: "Gagal memulai simulasi roleplay AI."
            } finally {
                _isRoleplayLoading.value = false
            }
        }
    }

    fun startCustomRoleplay(situationPrompt: String) {
        val cleaned = situationPrompt.trim()
        if (cleaned.isEmpty()) return
        val customScenario = RoleplayScenario(
            id = "custom_${System.currentTimeMillis()}",
            title = cleaned.take(42),
            partnerName = "Zhāng Jīnglǐ (张经理)",
            partnerRole = "Mitra Bisnis Tiongkok",
            description = cleaned,
            goal = "Latih komunikasi Mandarin profesional untuk situasi: $cleaned",
            difficultyLabel = "Custom AI",
            isCustom = true
        )
        startRoleplayScenario(customScenario)
    }

    fun resumeRoleplaySession(entity: RoleplaySessionEntity) {
        val scenario = RoleplayScenario(
            id = entity.scenarioId,
            title = entity.scenarioTitle,
            partnerName = entity.partnerName,
            partnerRole = entity.partnerRole,
            description = entity.scenarioGoal,
            goal = entity.scenarioGoal,
            difficultyLabel = if (entity.isCustom) "Custom AI" else "Riwayat",
            isCustom = entity.isCustom
        )
        _activeScenario.value = scenario
        _activeSessionId.value = entity.id
        _roleplayMessages.value = HaibeiLocalRepository.deserializeMessages(entity.messagesJson)
        _roleplaySuggestions.value = emptyList()
        _roleplayError.value = null
    }

    fun closeActiveRoleplay() {
        _activeScenario.value = null
        _activeSessionId.value = null
        _roleplaySuggestions.value = emptyList()
        _roleplayError.value = null
    }

    fun deleteRoleplaySession(id: Long) {
        viewModelScope.launch {
            localRepo.deleteRoleplaySession(id)
        }
    }

    fun sendRoleplayReply(
        userText: String,
        pinyin: String = "",
        meaningId: String = ""
    ) {
        val scenario = _activeScenario.value ?: return
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _isRoleplayLoading.value) return
        val prof = userPrefs.value.profession ?: Profession.GENERAL

        val userMsg = RoleplayMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            hanzi = trimmed,
            pinyin = pinyin,
            meaningId = meaningId
        )
        val historyBefore = _roleplayMessages.value
        val withUserMsg = historyBefore + userMsg
        _roleplayMessages.value = withUserMsg
        _roleplayError.value = null

        viewModelScope.launch {
            _isRoleplayLoading.value = true
            try {
                val aiReply = aiService.sendRoleplayTurn(
                    profession = prof,
                    scenario = scenario,
                    history = historyBefore,
                    userInput = trimmed
                )
                val aiMsg = RoleplayMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    hanzi = aiReply.aiHanzi,
                    pinyin = aiReply.aiPinyin,
                    meaningId = aiReply.aiMeaningId,
                    feedbackId = aiReply.feedbackId
                )
                val finalMessages = withUserMsg + aiMsg
                _roleplayMessages.value = finalMessages
                _roleplaySuggestions.value = aiReply.suggestedReplies
                val savedId = localRepo.saveRoleplaySession(_activeSessionId.value, scenario, finalMessages)
                _activeSessionId.value = savedId
                prefsRepo.touchDailyActivity()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Roleplay turn timed out", e)
                _roleplayError.value = "Balasan roleplay AI kehabisan waktu. Silakan coba kirim ulang."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Roleplay turn failed", e)
                _roleplayError.value = e.localizedMessage ?: "Gagal mendapatkan balasan roleplay AI."
            } finally {
                _isRoleplayLoading.value = false
            }
        }
    }

    // --- Business Chat & Email Translator (AI) ---

    fun translateBusinessMessage(indonesianMessage: String) {
        val trimmed = indonesianMessage.trim()
        if (trimmed.isEmpty()) return
        val prof = userPrefs.value.profession ?: Profession.GENERAL

        viewModelScope.launch {
            _translationState.value = AsyncState.Loading
            try {
                val result = aiService.translateBusinessMessage(prof, trimmed)
                _translationState.value = AsyncState.Success(result)
                prefsRepo.touchDailyActivity()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Business translation timed out", e)
                _translationState.value = AsyncState.Error("Penerjemahan AI kehabisan waktu. Silakan coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Business translation failed", e)
                _translationState.value = AsyncState.Error(
                    e.localizedMessage ?: "Gagal menerjemahkan pesan kerja dengan AI."
                )
            }
        }
    }

    // --- Smart Flashcard Actions ---

    fun saveToFlashcards(
        hanzi: String,
        pinyin: String,
        meaningId: String,
        usageTip: String = "",
        category: String = "Bisnis",
        source: String = "Modul"
    ) {
        viewModelScope.launch {
            val inserted = localRepo.saveFlashcard(
                hanzi = hanzi,
                pinyin = pinyin,
                meaningId = meaningId,
                usageTip = usageTip,
                category = category,
                source = source
            )
            if (inserted) {
                _snackbarEvents.tryEmit("Tersimpan ke Smart Flashcard!")
            } else {
                _snackbarEvents.tryEmit("Kosakata ini sudah ada di Flashcard Anda.")
            }
        }
    }

    fun toggleFlashcardMastered(card: FlashcardEntity) {
        viewModelScope.launch {
            localRepo.toggleFlashcardMastered(card.id, !card.isMastered)
            prefsRepo.touchDailyActivity()
        }
    }

    fun deleteFlashcard(id: Long) {
        viewModelScope.launch {
            localRepo.deleteFlashcard(id)
            _snackbarEvents.tryEmit("Flashcard dihapus.")
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
