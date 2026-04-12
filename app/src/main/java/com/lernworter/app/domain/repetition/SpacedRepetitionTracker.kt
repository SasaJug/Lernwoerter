package com.lernworter.app.domain.repetition

import android.content.Context
import android.content.SharedPreferences
import com.lernworter.app.data.model.Word
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

@OptIn(InternalSerializationApi::class)
class SpacedRepetitionTracker(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        "word_progress",
        Context.MODE_PRIVATE
    )

    private val json = Json { ignoreUnknownKeys = true }

    @OptIn(InternalSerializationApi::class)
    fun getNextWord(words: List<Word>, questionIndex: Int, sessionMistakes: List<String>): Word? {
        if (words.isEmpty()) return null

        val progress = loadAllProgress()

        // Every 4th question (positions 4, 8, 12, 16, 20): review mistakes
        if ((questionIndex + 1) % 4 == 0) {
            // Priority 1: words answered wrong in current session
            val sessionMistakeWords = words.filter { it.id in sessionMistakes }
            if (sessionMistakeWords.isNotEmpty()) return sessionMistakeWords.random()

            // Priority 2: words with highest incorrectCount overall
            val wordsWithErrors = words.filter { (progress[it.id]?.incorrectCount ?: 0) > 0 }
            if (wordsWithErrors.isNotEmpty()) {
                val maxIncorrect = wordsWithErrors.maxOf { progress[it.id]?.incorrectCount ?: 0 }
                val topGroup = wordsWithErrors.filter { (progress[it.id]?.incorrectCount ?: 0) == maxIncorrect }
                return topGroup.random()
            }
            // Fall through to least-shown if no mistakes exist yet
        }

        // Default: pick randomly from least-shown words
        val minShowCount = words.minOf { progress[it.id]?.showCount ?: 0 }
        val leastShown = words.filter { (progress[it.id]?.showCount ?: 0) == minShowCount }
        return leastShown.random()
    }


    fun recordWordShown(wordId: String) {
        val progress = loadProgress(wordId)
        saveProgress(progress.copy(
            showCount = progress.showCount + 1,
            lastSeen = System.currentTimeMillis()
        ))
    }

    fun updateProgress(wordId: String, isCorrect: Boolean) {
        val progress = loadProgress(wordId)
        saveProgress(progress.copy(
            correctCount = if (isCorrect) progress.correctCount + 1 else progress.correctCount,
            incorrectCount = if (!isCorrect) progress.incorrectCount + 1 else progress.incorrectCount
        ))
    }

    fun loadProgress(wordId: String): WordProgress {
        val jsonString = prefs.getString(wordId, null) ?: return WordProgress(wordId)
        return try {
            json.decodeFromString<WordProgress>(jsonString)
        } catch (e: Exception) {
            WordProgress(wordId)
        }
    }

    fun loadAllProgress(): Map<String, WordProgress> {
        val progressMap = mutableMapOf<String, WordProgress>()
        prefs.all.forEach { (_, value) ->
            if (value is String) {
                try {
                    val progress = json.decodeFromString<WordProgress>(value)
                    progressMap[progress.wordId] = progress
                } catch (e: Exception) { }
            }
        }
        return progressMap
    }

    private fun saveProgress(progress: WordProgress) {
        prefs.edit().putString(progress.wordId, json.encodeToString(progress)).apply()
    }
}
