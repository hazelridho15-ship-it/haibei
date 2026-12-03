package com.example.ai

import android.util.Log
import com.example.data.BusinessTranslationResult
import com.example.data.DailyPhrase
import com.example.data.LaoshiChatMessage
import com.example.data.Profession
import com.example.data.QuizQuestion
import com.example.data.RoleplayAiTurnResponse
import com.example.data.RoleplayMessage
import com.example.data.RoleplayReplyOption
import com.example.data.RoleplayScenario
import com.example.data.TranslatedVersion
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "HaibeiAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class HaibeiAiService {

    // --- Schemas (Strict Schema.obj) ---

    private val dailyPhraseSchema = Schema.obj(
        properties = mapOf(
            "hanzi" to Schema.string(description = "Frasa Bahasa Mandarin bisnis dalam aksara Hanzi sederhana"),
            "pinyin" to Schema.string(description = "Pinyin lengkap dengan tanda nada (ā á ǎ à)"),
            "meaningId" to Schema.string(description = "Terjemahan akurat dalam Bahasa Indonesia"),
            "contextNote" to Schema.string(description = "Tips singkat 1-2 kalimat dalam Bahasa Indonesia kapan dan bagaimana memakai frasa ini di kantor"),
            "exampleHanzi" to Schema.string(description = "Satu kalimat contoh nyata di dunia kerja dalam Hanzi sederhana"),
            "examplePinyin" to Schema.string(description = "Pinyin bernada untuk kalimat contoh"),
            "exampleMeaningId" to Schema.string(description = "Terjemahan Bahasa Indonesia untuk kalimat contoh")
        )
    )

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                description = "Daftar tepat 5 soal kuis pilihan ganda Mandarin bisnis",
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string(description = "Pertanyaan kuis dalam Bahasa Indonesia"),
                        "hanziPrompt" to Schema.string(description = "Teks Hanzi terkait soal (boleh kosong jika soal konsep)"),
                        "pinyinPrompt" to Schema.string(description = "Pinyin bernada untuk hanziPrompt (boleh kosong)"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Tepat 4 opsi jawaban singkat"
                        ),
                        "correctIndex" to Schema.integer(description = "Indeks opsi benar (0 sampai 3)"),
                        "explanation" to Schema.string(description = "Penjelasan singkat 1 kalimat dalam Bahasa Indonesia")
                    ),
                    optionalProperties = listOf("hanziPrompt", "pinyinPrompt")
                )
            )
        )
    )

    private val roleplaySchema = Schema.obj(
        properties = mapOf(
            "aiHanzi" to Schema.string(description = "Balasan alami lawan bicara Tiongkok dalam Hanzi sederhana (1-2 kalimat singkat untuk pemula)"),
            "aiPinyin" to Schema.string(description = "Pinyin lengkap bernada untuk aiHanzi"),
            "aiMeaningId" to Schema.string(description = "Terjemahan Bahasa Indonesia yang natural untuk aiHanzi"),
            "feedbackId" to Schema.string(description = "Umpan balik singkat & ramah dalam Bahasa Indonesia yang mengoreksi atau memuji kesopanan/kata pengguna (kosong jika pembukaan)"),
            "suggestedReplies" to Schema.array(
                description = "Tepat 3 opsi balasan Mandarin siap klik untuk pemula: Formal, Ramah, Singkat",
                items = Schema.obj(
                    properties = mapOf(
                        "toneLabel" to Schema.string(description = "Salah satu dari: Formal, Ramah, Singkat"),
                        "hanzi" to Schema.string(description = "Kalimat balasan dalam Hanzi sederhana"),
                        "pinyin" to Schema.string(description = "Pinyin bernada lengkap"),
                        "meaningId" to Schema.string(description = "Arti dalam Bahasa Indonesia")
                    )
                )
            )
        )
    )

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "formalHanzi" to Schema.string(description = "Terjemahan Mandarin bisnis versi Formal (untuk atasan/klien) dalam Hanzi sederhana"),
            "formalPinyin" to Schema.string(description = "Pinyin bernada untuk versi Formal"),
            "formalBreakdownId" to Schema.string(description = "Penjelasan singkat 1 kalimat pilihan kata sopannya dalam Bahasa Indonesia"),
            "semiFormalHanzi" to Schema.string(description = "Terjemahan Mandarin bisnis versi Semi-Formal (untuk rekan kerja/WeChat) dalam Hanzi sederhana"),
            "semiFormalPinyin" to Schema.string(description = "Pinyin bernada untuk versi Semi-Formal"),
            "semiFormalBreakdownId" to Schema.string(description = "Penjelasan singkat 1 kalimat nuansa akrab/profesionalnya dalam Bahasa Indonesia"),
            "cultureTipId" to Schema.string(description = "Catatan budaya kerja Tiongkok 2 kalimat dalam Bahasa Indonesia terkait situasi pesan ini")
        )
    )

    // --- Lazy Model Pairs (Primary: gemini-4-hydrogen LOW -> Fallback: gemini-3.5-flash-lite MINIMAL) ---

    private fun structuredModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int = 4096
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private val primaryDailyPhraseModel by lazy {
        structuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, dailyPhraseSchema, 4096)
    }
    private val fallbackDailyPhraseModel by lazy {
        structuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, dailyPhraseSchema, 4096)
    }

    private val primaryQuizModel by lazy {
        structuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, quizSchema, 8192)
    }
    private val fallbackQuizModel by lazy {
        structuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, quizSchema, 8192)
    }

    private val primaryRoleplayModel by lazy {
        structuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, roleplaySchema, 4096)
    }
    private val fallbackRoleplayModel by lazy {
        structuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, roleplaySchema, 4096)
    }

    private val primaryTranslationModel by lazy {
        structuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, translationSchema, 4096)
    }
    private val fallbackTranslationModel by lazy {
        structuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, translationSchema, 4096)
    }

    private fun laoshiModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "Kamu adalah Laoshi AI dari Haibei Mandarin, tutor Bahasa Mandarin Bisnis yang ramah, praktis, dan ringkas untuk karyawan Indonesia pemula. " +
                        "Selalu jawab dalam Bahasa Indonesia yang mudah dipahami tanpa teori tata bahasa bertele-tele. " +
                        "SETIAP kali menulis kata atau kalimat Mandarin, WAJIB sertakan 3 lapisan secara jelas: Hanzi, Pinyin dengan tanda nada (ā á ǎ à), dan Terjemahan Indonesia. " +
                        "Sesuaikan contoh kalimat dengan bidang kerja pengguna."
                )
            }
        )

    private val primaryLaoshiModel by lazy { laoshiModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackLaoshiModel by lazy { laoshiModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    // --- Failover Engine ---

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamStructuredJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String
    ): String {
        val raw = runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }
        if (raw.isBlank()) {
            throw IllegalStateException("AI mengembalikan respons kosong. Silakan coba lagi.")
        }
        return raw
    }

    // --- 1. Daily Business Phrase ---

    suspend fun generateDailyPhrase(
        profession: Profession,
        avoidHanzi: String? = null
    ): DailyPhrase {
        val avoidClause = if (!avoidHanzi.isNullOrBlank()) {
            " Jangan ulangi frasa '$avoidHanzi'; buat frasa praktis baru yang berbeda."
        } else {
            ""
        }
        val prompt = """
            Buatkan 1 "Frasa Bisnis Hari Ini" dalam Bahasa Mandarin untuk profesional Indonesia pemula di bidang ${profession.label} (fokus: ${profession.focusExample}).
            Frasa harus singkat, sangat praktis dipakai di kantor/meeting/WeChat, menggunakan Hanzi sederhana dan Pinyin bernada lengkap.$avoidClause
        """.trimIndent()

        val jsonStr = streamStructuredJson(primaryDailyPhraseModel, fallbackDailyPhraseModel, prompt)
        val obj = JSONObject(jsonStr)
        return DailyPhrase(
            hanzi = obj.getString("hanzi"),
            pinyin = obj.getString("pinyin"),
            meaningId = obj.getString("meaningId"),
            contextNote = obj.getString("contextNote"),
            exampleHanzi = obj.getString("exampleHanzi"),
            examplePinyin = obj.getString("examplePinyin"),
            exampleMeaningId = obj.getString("exampleMeaningId"),
            professionTag = profession.label
        )
    }

    // --- 2. Laoshi AI Streaming Tutor ---

    suspend fun askLaoshiStream(
        profession: Profession,
        moduleTitle: String,
        history: List<LaoshiChatMessage>,
        question: String,
        onChunk: (String) -> Unit
    ): String {
        val chatHistory: List<Content> = history.takeLast(8).map { msg ->
            content(if (msg.isUser) "user" else "model") { text(msg.text) }
        }
        val enrichedQuestion =
            "[Konteks Belajar: Modul '$moduleTitle' | Profesi Pengguna: ${profession.label} (${profession.focusExample})]\n" +
                "Pertanyaan pengguna: $question"

        return runWithFallback(primaryLaoshiModel, fallbackLaoshiModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(enrichedQuestion).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            val result = accumulated.toString()
            if (result.isBlank()) {
                throw IllegalStateException("Laoshi AI belum memberikan jawaban. Silakan coba lagi.")
            }
            result
        }
    }

    // --- 3. Dynamic 5-Question Module Quiz Generator ---

    suspend fun generateModuleQuiz(
        profession: Profession,
        moduleTitle: String,
        vocabSummary: String
    ): List<QuizQuestion> {
        val prompt = """
            Buatkan tepat 5 soal kuis pilihan ganda Bahasa Mandarin Bisnis baru untuk pemula Indonesia.
            Modul: $moduleTitle
            Profesi pengguna: ${profession.label} (${profession.focusExample})
            Kosakata acuan modul: $vocabSummary
            Aturan:
            - Setiap soal memiliki tepat 4 pilihan jawaban singkat dan 1 jawaban benar (correctIndex 0..3).
            - Gunakan Bahasa Indonesia untuk pertanyaan & penjelasan.
            - Setiap teks Mandarin wajib dilengkapi Pinyin bernada (ā á ǎ à).
            - Variasikan jenis soal: arti frasa, pilihan respons sopan di kantor, dan konteks bidang kerja pengguna.
        """.trimIndent()

        val jsonStr = streamStructuredJson(primaryQuizModel, fallbackQuizModel, prompt)
        val root = JSONObject(jsonStr)
        val arr = root.getJSONArray("questions")
        return (0 until arr.length()).map { idx ->
            val q = arr.getJSONObject(idx)
            val optsArr = q.getJSONArray("options")
            val opts = (0 until optsArr.length()).map { i -> optsArr.getString(i) }
            val safeIdx = q.optInt("correctIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0))
            QuizQuestion(
                id = "ai_q_${System.currentTimeMillis()}_$idx",
                question = q.getString("question"),
                hanziPrompt = q.optString("hanziPrompt", ""),
                pinyinPrompt = q.optString("pinyinPrompt", ""),
                options = opts,
                correctIndex = safeIdx,
                explanation = q.getString("explanation")
            )
        }
    }

    // --- 4. Interactive Business Roleplay ---

    suspend fun startRoleplayOpening(
        profession: Profession,
        scenario: RoleplayScenario
    ): RoleplayAiTurnResponse {
        val prompt = """
            Mulai simulasi percakapan Roleplay Bahasa Mandarin Bisnis untuk karyawan Indonesia pemula.
            Peran Kamu: ${scenario.partnerName} (${scenario.partnerRole}).
            Situasi Skenario: ${scenario.title} — ${scenario.description}
            Tujuan Latihan Pengguna: ${scenario.goal}
            Bidang Kerja Pengguna: ${profession.label} (${profession.focusExample}).
            Tugas:
            1. Ucapkan kalimat pembuka alami (1-2 kalimat singkat & ramah untuk pemula) dalam Hanzi sederhana + Pinyin bernada + terjemahan Bahasa Indonesia.
            2. Isi feedbackId dengan tips pembuka singkat 1 kalimat dalam Bahasa Indonesia untuk membantu pemula memulai.
            3. Berikan tepat 3 opsi balasan siap klik di suggestedReplies dengan toneLabel persis "Formal", "Ramah", dan "Singkat".
        """.trimIndent()

        return parseRoleplayJson(
            streamStructuredJson(primaryRoleplayModel, fallbackRoleplayModel, prompt)
        )
    }

    suspend fun sendRoleplayTurn(
        profession: Profession,
        scenario: RoleplayScenario,
        history: List<RoleplayMessage>,
        userInput: String
    ): RoleplayAiTurnResponse {
        val transcript = history.takeLast(8).joinToString("\n") { msg ->
            if (msg.isUser) "Pengguna: ${msg.hanzi}" else "${scenario.partnerName}: ${msg.hanzi} (${msg.pinyin})"
        }
        val prompt = """
            Lanjutkan simulasi Roleplay Bahasa Mandarin Bisnis ini.
            Peran Kamu: ${scenario.partnerName} (${scenario.partnerRole}).
            Skenario: ${scenario.title} — ${scenario.goal}
            Bidang Kerja Pengguna: ${profession.label}.
            Riwayat percakapan terakhir:
            $transcript
            Pesan terbaru dari pengguna (bisa berupa Hanzi, Pinyin, atau Bahasa Indonesia): "$userInput"
            Tugas:
            1. Balas secara alami sesuai peran ${scenario.partnerName} dalam 1-2 kalimat Mandarin pemula (aiHanzi, aiPinyin bernada lengkap, aiMeaningId).
            2. Tulis feedbackId singkat (1-2 kalimat) yang ramah dalam Bahasa Indonesia: puji bagian yang sudah baik, dan jika ada kesalahan kata/nada/kesopanan (atau jika pengguna mengetik Bahasa Indonesia), beri koreksi lembut versi Mandarin yang lebih profesional.
            3. Berikan tepat 3 opsi balasan lanjutan siap klik di suggestedReplies dengan toneLabel persis "Formal", "Ramah", dan "Singkat".
        """.trimIndent()

        return parseRoleplayJson(
            streamStructuredJson(primaryRoleplayModel, fallbackRoleplayModel, prompt)
        )
    }

    private fun parseRoleplayJson(jsonStr: String): RoleplayAiTurnResponse {
        val obj = JSONObject(jsonStr)
        val repliesArr = obj.getJSONArray("suggestedReplies")
        val replies = (0 until repliesArr.length()).map { i ->
            val r = repliesArr.getJSONObject(i)
            RoleplayReplyOption(
                toneLabel = r.optString("toneLabel", listOf("Formal", "Ramah", "Singkat").getOrElse(i) { "Formal" }),
                hanzi = r.getString("hanzi"),
                pinyin = r.getString("pinyin"),
                meaningId = r.getString("meaningId")
            )
        }
        return RoleplayAiTurnResponse(
            aiHanzi = obj.getString("aiHanzi"),
            aiPinyin = obj.getString("aiPinyin"),
            aiMeaningId = obj.getString("aiMeaningId"),
            feedbackId = obj.optString("feedbackId", ""),
            suggestedReplies = replies
        )
    }

    // --- 5. Business Chat & Email Translator ---

    suspend fun translateBusinessMessage(
        profession: Profession,
        indonesianMessage: String
    ): BusinessTranslationResult {
        val prompt = """
            Ubah pesan kerja Bahasa Indonesia berikut menjadi Bahasa Mandarin Bisnis yang alami dan sopan untuk profesional bidang ${profession.label}.
            Pesan Indonesia: "$indonesianMessage"
            Berikan tepat 2 versi:
            1. Versi Formal (untuk Atasan, Direktur, atau Klien via Email/WeChat formal) dengan Hanzi sederhana + Pinyin bernada lengkap + penjelasan singkat.
            2. Versi Semi-Formal (untuk Rekan Kerja satu tim di WeChat/chat kantor) dengan Hanzi sederhana + Pinyin bernada lengkap + penjelasan singkat.
            3. Sertakan cultureTipId: penjelasan singkat 2 kalimat tentang etika atau budaya kerja Tiongkok terkait pesan tersebut dalam Bahasa Indonesia.
        """.trimIndent()

        val jsonStr = streamStructuredJson(primaryTranslationModel, fallbackTranslationModel, prompt)
        val obj = JSONObject(jsonStr)
        return BusinessTranslationResult(
            originalIndonesia = indonesianMessage,
            formal = TranslatedVersion(
                label = "Versi Formal",
                audience = "Untuk Atasan & Klien",
                hanzi = obj.getString("formalHanzi"),
                pinyin = obj.getString("formalPinyin"),
                breakdownId = obj.getString("formalBreakdownId")
            ),
            semiFormal = TranslatedVersion(
                label = "Versi Semi-Formal",
                audience = "Untuk Rekan Kerja / WeChat",
                hanzi = obj.getString("semiFormalHanzi"),
                pinyin = obj.getString("semiFormalPinyin"),
                breakdownId = obj.getString("semiFormalBreakdownId")
            ),
            cultureTipId = obj.getString("cultureTipId")
        )
    }
}
