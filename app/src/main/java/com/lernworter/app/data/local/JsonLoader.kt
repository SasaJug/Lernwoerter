package com.lernworter.app.data.local

import android.content.Context
import com.lernworter.app.data.model.NounQuestionList
import com.lernworter.app.data.model.WordList
import kotlinx.serialization.json.Json
import java.io.IOException

class JsonLoader(private val context: Context) {
    
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }
    
    fun loadWordsFromRaw(resourceId: Int): WordList {
        return try {
            val jsonString = context.resources.openRawResource(resourceId)
                .bufferedReader()
                .use { it.readText() }
            json.decodeFromString<WordList>(jsonString)
        } catch (e: IOException) {
            // Return empty word list on failure (offline-first, fail gracefully)
            WordList(emptyList())
        } catch (e: Exception) {
            // Handle any other parsing errors
            WordList(emptyList())
        }
    }
    
    fun loadNounQuestionsFromRaw(resourceId: Int): NounQuestionList {
        return try {
            val jsonString = context.resources.openRawResource(resourceId)
                .bufferedReader()
                .use { it.readText() }
            json.decodeFromString<NounQuestionList>(jsonString)
        } catch (e: IOException) {
            // Return empty question list on failure
            NounQuestionList(emptyList())
        } catch (e: Exception) {
            // Handle any other parsing errors
            NounQuestionList(emptyList())
        }
    }
}





