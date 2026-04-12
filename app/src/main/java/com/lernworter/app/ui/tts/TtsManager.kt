package com.lernworter.app.ui.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class TtsManager(private val context: Context) {
    
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var initializationCallback: ((Boolean) -> Unit)? = null
    
    fun initialize(callback: (Boolean) -> Unit) {
        initializationCallback = callback
        
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale.GERMAN)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.w("TtsManager", "German language not supported")
                    isInitialized = false
                    initializationCallback?.invoke(false)
                } else {
                    isInitialized = true
                    initializationCallback?.invoke(true)
                }
            } else {
                Log.e("TtsManager", "TTS initialization failed")
                isInitialized = false
                initializationCallback?.invoke(false)
            }
            initializationCallback = null
        }
    }
    
    fun speak(text: String) {
        val sanitized = text.replace(Regex("_+"), "")
        if (isAvailable() && sanitized.isNotBlank()) {
            tts?.speak(sanitized, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }
    
    fun isAvailable(): Boolean {
        return isInitialized && tts != null
    }
    
    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
    }
}






