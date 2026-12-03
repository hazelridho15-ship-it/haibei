package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Context.haibeiDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "haibei_mandarin_prefs"
)

data class UserPreferences(
    val profession: Profession? = null,
    val showPinyin: Boolean = true,
    val speechRate: Float = 1.0f, // 1.0f Normal, 0.75f Lambat
    val streakDays: Int = 1,
    val lastActiveDate: String = "",
    val lastModuleId: Int = 1,
    val cachedDailyPhrase: DailyPhrase? = null
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val PROFESSION_ID = stringPreferencesKey("profession_id")
        val SHOW_PINYIN = booleanPreferencesKey("show_pinyin")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_ACTIVE_DATE = stringPreferencesKey("last_active_date")
        val LAST_MODULE_ID = intPreferencesKey("last_module_id")
        val CACHED_DAILY_PHRASE = stringPreferencesKey("cached_daily_phrase")
    }

    val preferencesFlow: Flow<UserPreferences> = context.haibeiDataStore.data.map { prefs ->
        UserPreferences(
            profession = Profession.fromId(prefs[Keys.PROFESSION_ID]),
            showPinyin = prefs[Keys.SHOW_PINYIN] ?: true,
            speechRate = prefs[Keys.SPEECH_RATE] ?: 1.0f,
            streakDays = prefs[Keys.STREAK_DAYS] ?: 1,
            lastActiveDate = prefs[Keys.LAST_ACTIVE_DATE].orEmpty(),
            lastModuleId = prefs[Keys.LAST_MODULE_ID] ?: 1,
            cachedDailyPhrase = parseDailyPhrase(prefs[Keys.CACHED_DAILY_PHRASE])
        )
    }

    suspend fun setProfession(profession: Profession) {
        val today = todayIso()
        context.haibeiDataStore.edit { prefs ->
            prefs[Keys.PROFESSION_ID] = profession.id
            if (prefs[Keys.LAST_ACTIVE_DATE].isNullOrEmpty()) {
                prefs[Keys.LAST_ACTIVE_DATE] = today
                prefs[Keys.STREAK_DAYS] = 1
            }
            // Clear cached daily phrase so it refreshes cleanly for the new profession
            prefs.remove(Keys.CACHED_DAILY_PHRASE)
        }
    }

    suspend fun setShowPinyin(show: Boolean) {
        context.haibeiDataStore.edit { prefs ->
            prefs[Keys.SHOW_PINYIN] = show
        }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.haibeiDataStore.edit { prefs ->
            prefs[Keys.SPEECH_RATE] = rate
        }
    }

    suspend fun setLastModuleId(moduleId: Int) {
        context.haibeiDataStore.edit { prefs ->
            prefs[Keys.LAST_MODULE_ID] = moduleId
        }
    }

    suspend fun touchDailyActivity() {
        val today = todayIso()
        val yesterday = yesterdayIso()
        context.haibeiDataStore.edit { prefs ->
            val last = prefs[Keys.LAST_ACTIVE_DATE].orEmpty()
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 1
            when {
                last == today -> Unit
                last == yesterday -> {
                    prefs[Keys.STREAK_DAYS] = currentStreak + 1
                    prefs[Keys.LAST_ACTIVE_DATE] = today
                }
                else -> {
                    prefs[Keys.STREAK_DAYS] = 1
                    prefs[Keys.LAST_ACTIVE_DATE] = today
                }
            }
        }
    }

    suspend fun saveCachedDailyPhrase(phrase: DailyPhrase) {
        val obj = JSONObject().apply {
            put("hanzi", phrase.hanzi)
            put("pinyin", phrase.pinyin)
            put("meaningId", phrase.meaningId)
            put("contextNote", phrase.contextNote)
            put("exampleHanzi", phrase.exampleHanzi)
            put("examplePinyin", phrase.examplePinyin)
            put("exampleMeaningId", phrase.exampleMeaningId)
            put("professionTag", phrase.professionTag)
        }
        context.haibeiDataStore.edit { prefs ->
            prefs[Keys.CACHED_DAILY_PHRASE] = obj.toString()
        }
    }

    private fun parseDailyPhrase(raw: String?): DailyPhrase? {
        if (raw.isNullOrBlank()) return null
        return try {
            val obj = JSONObject(raw)
            DailyPhrase(
                hanzi = obj.getString("hanzi"),
                pinyin = obj.getString("pinyin"),
                meaningId = obj.getString("meaningId"),
                contextNote = obj.optString("contextNote", ""),
                exampleHanzi = obj.optString("exampleHanzi", ""),
                examplePinyin = obj.optString("examplePinyin", ""),
                exampleMeaningId = obj.optString("exampleMeaningId", ""),
                professionTag = obj.optString("professionTag", "")
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun todayIso(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date())
    }

    private fun yesterdayIso(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(cal.time)
    }
}
