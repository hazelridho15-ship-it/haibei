package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

private const val TAG = "MandarinTtsManager"

class MandarinTtsManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isReady = false
    private var currentSpeechRate = 1.0f

    private val _speakingText = MutableStateFlow<String?>(null)
    val speakingText: StateFlow<String?> = _speakingText.asStateFlow()

    private val _ttsNotice = MutableStateFlow<String?>(null)
    val ttsNotice: StateFlow<String?> = _ttsNotice.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val engine = tts ?: return
            val zhResult = engine.setLanguage(Locale.SIMPLIFIED_CHINESE)
            if (zhResult == TextToSpeech.LANG_MISSING_DATA || zhResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                val fallback = engine.setLanguage(Locale.CHINESE)
                if (fallback == TextToSpeech.LANG_MISSING_DATA || fallback == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.w(TAG, "Chinese TTS voice not installed on device.")
                    _ttsNotice.value = "Suara zh-CN belum terpasang di pengaturan Text-to-Speech perangkat."
                }
            }
            engine.setSpeechRate(currentSpeechRate)
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    _speakingText.value = null
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _speakingText.value = null
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _speakingText.value = null
                }
            })
            isReady = true
        } else {
            Log.e(TAG, "TextToSpeech initialization failed with status=$status")
            _ttsNotice.value = "Audio pelafalan tidak tersedia di perangkat ini."
        }
    }

    fun setSpeechRate(rate: Float) {
        currentSpeechRate = rate.coerceIn(0.65f, 1.25f)
        tts?.setSpeechRate(currentSpeechRate)
    }

    fun speak(hanziText: String, rateOverride: Float? = null) {
        val cleaned = hanziText.trim()
        if (cleaned.isEmpty()) return
        val engine = tts
        if (!isReady || engine == null) {
            _ttsNotice.value = "Menyiapkan mesin audio Mandarin..."
            return
        }
        val effectiveRate = rateOverride ?: currentSpeechRate
        engine.setSpeechRate(effectiveRate)
        _speakingText.value = cleaned
        val utteranceId = UUID.randomUUID().toString()
        engine.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        tts?.stop()
        _speakingText.value = null
    }

    fun dismissNotice() {
        _ttsNotice.value = null
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
        _speakingText.value = null
    }
}
