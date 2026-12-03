package com.example.data

enum class Profession(
    val id: String,
    val label: String,
    val subtitle: String,
    val focusExample: String
) {
    SALES_MARKETING(
        id = "sales_marketing",
        label = "Sales / Marketing",
        subtitle = "Negosiasi klien, presentasi produk & follow-up penawaran",
        focusExample = "klien, penawaran harga, promosi, dan meeting penjualan"
    ),
    HR_ADMIN(
        id = "hr_admin",
        label = "HR / Admin",
        subtitle = "Koordinasi tim, rekrutmen, jadwal & administrasi kantor",
        focusExample = "jadwal wawancara, dokumen administrasi, tamu kantor, dan koordinasi karyawan"
    ),
    IT_PRODUCT(
        id = "it_product",
        label = "IT / Produk",
        subtitle = "Diskusi fitur, timeline rilis, laporan bug & kolaborasi teknis",
        focusExample = "update proyek, deadline pengembangan, demo produk, dan kolaborasi tim tech"
    ),
    OPERATIONS_SUPPLY(
        id = "ops_supply",
        label = "Operasional / Supply Chain",
        subtitle = "Komunikasi vendor, pengiriman, stok & kontrol kualitas",
        focusExample = "pengiriman barang, invoice, koordinasi pabrik/supplier, dan jadwal logistik"
    ),
    GENERAL(
        id = "general",
        label = "Umum / Profesional",
        subtitle = "Komunikasi kantor sehari-hari, meeting & etika bisnis dasar",
        focusExample = "sapaan profesional, meeting harian, chat kantor, dan jamuan bisnis"
    );

    companion object {
        fun fromId(id: String?): Profession? = entries.find { it.id == id }
    }
}

enum class AppDestination(val route: String, val label: String) {
    HOME("home", "Beranda"),
    MODULES("modules", "Modul AI"),
    ROLEPLAY("roleplay", "Roleplay"),
    WORK_CHAT("work_chat", "Chat Kerja"),
    FLASHCARDS("flashcards", "Flashcard")
}

data class MandarinPhrase(
    val id: String,
    val hanzi: String,
    val pinyin: String,
    val meaningId: String,
    val usageTip: String = "",
    val toneHint: String = ""
)

data class ToneDrillItem(
    val id: String,
    val hanzi: String,
    val syllableBase: String,
    val pinyinWithTone: String,
    val correctTone: Int, // 1, 2, 3, or 4
    val meaningId: String,
    val businessExample: String
)

data class QuizQuestion(
    val id: String,
    val question: String,
    val hanziPrompt: String = "",
    val pinyinPrompt: String = "",
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class LearningModule(
    val id: Int,
    val badge: String,
    val title: String,
    val subtitle: String,
    val durationMinutes: Int,
    val overviewNote: String,
    val keyConceptTitle: String,
    val keyConcepts: List<String>,
    val phrases: List<MandarinPhrase>,
    val toneDrills: List<ToneDrillItem> = emptyList(),
    val starterQuiz: List<QuizQuestion>,
    val suggestedLaoshiQuestions: List<String>
)

data class DailyPhrase(
    val hanzi: String,
    val pinyin: String,
    val meaningId: String,
    val contextNote: String,
    val exampleHanzi: String,
    val examplePinyin: String,
    val exampleMeaningId: String,
    val professionTag: String
)

data class RoleplayScenario(
    val id: String,
    val title: String,
    val partnerName: String,
    val partnerRole: String,
    val description: String,
    val goal: String,
    val difficultyLabel: String,
    val isCustom: Boolean = false
)

data class RoleplayReplyOption(
    val toneLabel: String, // "Formal", "Ramah", "Singkat"
    val hanzi: String,
    val pinyin: String,
    val meaningId: String
)

data class RoleplayMessage(
    val id: String,
    val isUser: Boolean,
    val hanzi: String,
    val pinyin: String = "",
    val meaningId: String = "",
    val feedbackId: String = ""
)

data class RoleplayAiTurnResponse(
    val aiHanzi: String,
    val aiPinyin: String,
    val aiMeaningId: String,
    val feedbackId: String,
    val suggestedReplies: List<RoleplayReplyOption>
)

data class LaoshiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String
)

data class TranslatedVersion(
    val label: String,
    val audience: String,
    val hanzi: String,
    val pinyin: String,
    val breakdownId: String
)

data class BusinessTranslationResult(
    val originalIndonesia: String,
    val formal: TranslatedVersion,
    val semiFormal: TranslatedVersion,
    val cultureTipId: String
)

sealed interface AsyncState<out T> {
    data object Idle : AsyncState<Nothing>
    data object Loading : AsyncState<Nothing>
    data class Success<T>(val data: T) : AsyncState<T>
    data class Error(val message: String) : AsyncState<Nothing>
}
