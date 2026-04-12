package com.lernworter.app.data.repository

import android.content.Context
import com.lernworter.app.data.local.JsonLoader
import com.lernworter.app.data.model.Category
import com.lernworter.app.data.model.Word

class WordRepository(context: Context) {
    
    private val jsonLoader = JsonLoader(context)
    private val words: List<Word> by lazy {
        // Load from three separate files: nomen.json, verben.json, sonstiges.json
        val allWords = mutableListOf<Word>()
        
        // Load nomen.json
        val nomenResourceId = context.resources.getIdentifier("nomen", "raw", context.packageName)
        if (nomenResourceId != 0) {
            val nomenList = jsonLoader.loadWordsFromRaw(nomenResourceId)
            allWords.addAll(nomenList.words)
        }
        
        // Load verben.json
        val verbenResourceId = context.resources.getIdentifier("verben", "raw", context.packageName)
        if (verbenResourceId != 0) {
            val verbenList = jsonLoader.loadWordsFromRaw(verbenResourceId)
            allWords.addAll(verbenList.words)
        }
        
        // Load sonstiges.json
        val sonstigesResourceId = context.resources.getIdentifier("sonstiges", "raw", context.packageName)
        if (sonstigesResourceId != 0) {
            val sonstigesList = jsonLoader.loadWordsFromRaw(sonstigesResourceId)
            allWords.addAll(sonstigesList.words)
        }
        
        allWords
    }
    
    fun getAllWords(): List<Word> = words
    
    fun getWordsByCategory(category: Category): List<Word> {
        return words.filter { it.category == category }
    }
    
    fun getRandomWord(): Word? {
        return if (words.isEmpty()) null else words.random()
    }
    
    fun getRandomWordByCategory(category: Category): Word? {
        val categoryWords = getWordsByCategory(category)
        return if (categoryWords.isEmpty()) null else categoryWords.random()
    }
    
    fun getWordById(id: String): Word? {
        return words.find { it.id == id }
    }
}

