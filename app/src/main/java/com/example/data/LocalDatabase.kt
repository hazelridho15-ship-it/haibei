package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val hanzi: String,
    val pinyin: String,
    val meaningId: String,
    val usageTip: String = "",
    val category: String = "Bisnis",
    val source: String = "Modul", // "Modul", "Roleplay AI", "Chat Kerja", "Beranda AI", "Custom"
    val isMastered: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "module_progress")
data class ModuleProgressEntity(
    @PrimaryKey val moduleId: Int,
    val viewedPhrasesCount: Int = 0,
    val quizBestScore: Int = 0,
    val quizTotalQuestions: Int = 5,
    val isCompleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "roleplay_sessions")
data class RoleplaySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val scenarioId: String,
    val scenarioTitle: String,
    val partnerName: String,
    val partnerRole: String,
    val scenarioGoal: String,
    val isCustom: Boolean = false,
    val messagesJson: String = "[]",
    val turnCount: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface FlashcardDao {
    @Query("SELECT * FROM flashcards ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FlashcardEntity>>

    @Query("SELECT COUNT(*) FROM flashcards")
    suspend fun count(): Int

    @Query("SELECT * FROM flashcards WHERE hanzi = :hanzi LIMIT 1")
    suspend fun findByHanzi(hanzi: String): FlashcardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: FlashcardEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cards: List<FlashcardEntity>)

    @Query("UPDATE flashcards SET isMastered = :mastered WHERE id = :id")
    suspend fun setMastered(id: Long, mastered: Boolean)

    @Query("DELETE FROM flashcards WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ModuleProgressDao {
    @Query("SELECT * FROM module_progress ORDER BY moduleId ASC")
    fun observeAll(): Flow<List<ModuleProgressEntity>>

    @Query("SELECT * FROM module_progress WHERE moduleId = :moduleId LIMIT 1")
    suspend fun getByModuleId(moduleId: Int): ModuleProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: ModuleProgressEntity)
}

@Dao
interface RoleplaySessionDao {
    @Query("SELECT * FROM roleplay_sessions ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<RoleplaySessionEntity>>

    @Query("SELECT * FROM roleplay_sessions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): RoleplaySessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(session: RoleplaySessionEntity): Long

    @Query("DELETE FROM roleplay_sessions WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Database(
    entities = [
        FlashcardEntity::class,
        ModuleProgressEntity::class,
        RoleplaySessionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HaibeiDatabase : RoomDatabase() {
    abstract fun flashcardDao(): FlashcardDao
    abstract fun moduleProgressDao(): ModuleProgressDao
    abstract fun roleplaySessionDao(): RoleplaySessionDao

    companion object {
        @Volatile
        private var INSTANCE: HaibeiDatabase? = null

        fun getInstance(context: Context): HaibeiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HaibeiDatabase::class.java,
                    "haibei_mandarin.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class HaibeiLocalRepository(private val database: HaibeiDatabase) {
    private val flashcardDao = database.flashcardDao()
    private val progressDao = database.moduleProgressDao()
    private val roleplayDao = database.roleplaySessionDao()

    val flashcards: Flow<List<FlashcardEntity>> = flashcardDao.observeAll()
    val moduleProgress: Flow<List<ModuleProgressEntity>> = progressDao.observeAll()
    val roleplaySessions: Flow<List<RoleplaySessionEntity>> = roleplayDao.observeAll()

    suspend fun ensureSeeded() {
        if (flashcardDao.count() == 0) {
            val now = System.currentTimeMillis()
            val seeds = CurriculumData.starterFlashcards.mapIndexed { idx, (phrase, category, source) ->
                FlashcardEntity(
                    hanzi = phrase.hanzi,
                    pinyin = phrase.pinyin,
                    meaningId = phrase.meaningId,
                    usageTip = phrase.usageTip,
                    category = category,
                    source = source,
                    isMastered = false,
                    createdAt = now - (idx * 1000L)
                )
            }
            flashcardDao.insertAll(seeds)
        }
    }

    suspend fun saveFlashcard(
        hanzi: String,
        pinyin: String,
        meaningId: String,
        usageTip: String = "",
        category: String = "Bisnis",
        source: String = "Modul"
    ): Boolean {
        val existing = flashcardDao.findByHanzi(hanzi.trim())
        if (existing != null) return false
        flashcardDao.insert(
            FlashcardEntity(
                hanzi = hanzi.trim(),
                pinyin = pinyin.trim(),
                meaningId = meaningId.trim(),
                usageTip = usageTip.trim(),
                category = category,
                source = source
            )
        )
        return true
    }

    suspend fun toggleFlashcardMastered(id: Long, mastered: Boolean) {
        flashcardDao.setMastered(id, mastered)
    }

    suspend fun deleteFlashcard(id: Long) {
        flashcardDao.deleteById(id)
    }

    suspend fun recordModuleStudy(moduleId: Int, viewedCount: Int) {
        val current = progressDao.getByModuleId(moduleId)
        val mergedViewed = maxOf(current?.viewedPhrasesCount ?: 0, viewedCount)
        progressDao.upsert(
            ModuleProgressEntity(
                moduleId = moduleId,
                viewedPhrasesCount = mergedViewed,
                quizBestScore = current?.quizBestScore ?: 0,
                quizTotalQuestions = current?.quizTotalQuestions ?: 5,
                isCompleted = current?.isCompleted ?: false,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordQuizResult(moduleId: Int, score: Int, total: Int) {
        val current = progressDao.getByModuleId(moduleId)
        val bestScore = maxOf(current?.quizBestScore ?: 0, score)
        val completed = (current?.isCompleted == true) || (score >= ((total * 3) / 5).coerceAtLeast(1))
        progressDao.upsert(
            ModuleProgressEntity(
                moduleId = moduleId,
                viewedPhrasesCount = maxOf(current?.viewedPhrasesCount ?: 0, 6),
                quizBestScore = bestScore,
                quizTotalQuestions = total,
                isCompleted = completed,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun markModuleCompleted(moduleId: Int) {
        val current = progressDao.getByModuleId(moduleId)
        progressDao.upsert(
            ModuleProgressEntity(
                moduleId = moduleId,
                viewedPhrasesCount = maxOf(current?.viewedPhrasesCount ?: 0, 6),
                quizBestScore = current?.quizBestScore ?: 0,
                quizTotalQuestions = current?.quizTotalQuestions ?: 5,
                isCompleted = true,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveRoleplaySession(
        existingId: Long?,
        scenario: RoleplayScenario,
        messages: List<RoleplayMessage>
    ): Long {
        val entity = RoleplaySessionEntity(
            id = existingId ?: 0L,
            scenarioId = scenario.id,
            scenarioTitle = scenario.title,
            partnerName = scenario.partnerName,
            partnerRole = scenario.partnerRole,
            scenarioGoal = scenario.goal,
            isCustom = scenario.isCustom,
            messagesJson = serializeMessages(messages),
            turnCount = messages.count { it.isUser },
            updatedAt = System.currentTimeMillis()
        )
        return roleplayDao.upsert(entity)
    }

    suspend fun deleteRoleplaySession(id: Long) {
        roleplayDao.deleteById(id)
    }

    companion object {
        fun serializeMessages(messages: List<RoleplayMessage>): String {
            val array = JSONArray()
            messages.forEach { msg ->
                val obj = JSONObject()
                obj.put("id", msg.id)
                obj.put("isUser", msg.isUser)
                obj.put("hanzi", msg.hanzi)
                obj.put("pinyin", msg.pinyin)
                obj.put("meaningId", msg.meaningId)
                obj.put("feedbackId", msg.feedbackId)
                array.put(obj)
            }
            return array.toString()
        }

        fun deserializeMessages(json: String): List<RoleplayMessage> {
            if (json.isBlank()) return emptyList()
            return try {
                val array = JSONArray(json)
                (0 until array.length()).map { i ->
                    val obj = array.getJSONObject(i)
                    RoleplayMessage(
                        id = obj.optString("id", "msg_$i"),
                        isUser = obj.optBoolean("isUser", false),
                        hanzi = obj.optString("hanzi", ""),
                        pinyin = obj.optString("pinyin", ""),
                        meaningId = obj.optString("meaningId", ""),
                        feedbackId = obj.optString("feedbackId", "")
                    )
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}
