package com.lernworter.app.data.repository

import android.content.Context
import com.lernworter.app.data.local.JsonLoader
import com.lernworter.app.data.model.NounQuestionJson

class NounQuestionRepository(private val context: Context) {
    
    private val jsonLoader = JsonLoader(context)
    private val questionsByWordId: Map<String, List<NounQuestionJson>> by lazy {
        loadQuestions()
    }
    
    private fun loadQuestions(): Map<String, List<NounQuestionJson>> {
        val resourceId = context.resources.getIdentifier("nomen_fragen", "raw", context.packageName)
        if (resourceId == 0) {
            return emptyMap()
        }
        
        val questionList = jsonLoader.loadNounQuestionsFromRaw(resourceId)
        return questionList.quiz.groupBy { it.word_id }
    }
    
    fun getQuestionsForWord(wordId: String): List<NounQuestionJson> {
        return questionsByWordId[wordId] ?: emptyList()
    }
    
    fun getRandomQuestionForWord(wordId: String): NounQuestionJson? {
        val questions = getQuestionsForWord(wordId)
        return if (questions.isNotEmpty()) {
            questions.random()
        } else {
            null
        }
    }
    
    fun hasQuestionsForWord(wordId: String): Boolean {
        return questionsByWordId.containsKey(wordId) && questionsByWordId[wordId]?.isNotEmpty() == true
    }
}

