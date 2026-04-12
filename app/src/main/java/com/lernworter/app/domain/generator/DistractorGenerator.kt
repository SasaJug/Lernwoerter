package com.lernworter.app.domain.generator

import com.lernworter.app.data.model.Category
import com.lernworter.app.data.model.Word
import com.lernworter.app.data.repository.WordRepository
import com.lernworter.app.domain.question.Template

class DistractorGenerator(private val wordRepository: WordRepository) {
    
    private val articles = listOf("der", "die", "das")
    
    fun generateArticleDistractors(correctArticle: String): List<String> {
        val distractors = articles.filter { it != correctArticle }.shuffled()
        val options = mutableListOf(correctArticle)
        options.addAll(distractors.take(2)) // Total 3 options
        return options.shuffled()
    }
    
    fun generatePluralDistractors(correctPlural: String, word: Word): List<String> {
        val allNouns = wordRepository.getWordsByCategory(Category.NOUN)
            .filter { it.plural != null && it.id != word.id }
            .mapNotNull { it.plural }
            .distinct()
        
        val distractors = allNouns.shuffled().take(2)
        val options = mutableListOf(correctPlural)
        options.addAll(distractors)
        return options.shuffled()
    }
    
    fun generateArticlePluralDistractors(
        correctArticle: String,
        correctPlural: String,
        word: Word
    ): List<String> {
        val allNouns = wordRepository.getWordsByCategory(Category.NOUN)
            .filter { it.article != null && it.plural != null && it.id != word.id }
        
        val distractors = allNouns.shuffled().take(2).map { "die ${it.plural}" }
        val options = mutableListOf("$correctArticle $correctPlural")
        options.addAll(distractors)
        return options.shuffled()
    }
    
    fun generateTenseDistractors(
        correctTense: String,
        word: Word
    ): List<String> {
        val allVerbs = wordRepository.getWordsByCategory(Category.VERB)
            .filter { it.tenses != null && it.id != word.id }
        
        val distractors = mutableListOf<String>()
        
        // Add other tenses of the same verb
        word.tenses?.let { tenses ->
            val praesensForm = tenses.praesens?.ich ?: ""
            val praeteritumForm = tenses.praeteritum_ich ?: ""
            val futurIForm = tenses.futur_I_ich ?: ""
            
            if (praesensForm.isNotEmpty() && praesensForm != correctTense) {
                distractors.add(praesensForm)
            }
            if (praeteritumForm.isNotEmpty() && praeteritumForm != correctTense) {
                distractors.add(praeteritumForm)
            }
            if (futurIForm.isNotEmpty() && futurIForm != correctTense) {
                distractors.add(futurIForm)
            }
        }
        
        // Add tenses from other verbs
        allVerbs.shuffled().take(2).forEach { verb ->
            verb.tenses?.let { tenses ->
                tenses.praesens?.ich?.let { if (it.isNotEmpty()) distractors.add(it) }
                tenses.praeteritum_ich?.let { if (it.isNotEmpty()) distractors.add(it) }
            }
        }
        
        val options = mutableListOf(correctTense)
        options.addAll(distractors.distinct().shuffled().take(2))
        return options.shuffled()
    }
    
    fun generateFuturIDistractors(correctFuturI: String, word: Word): List<String> {
        val allVerbs = wordRepository.getWordsByCategory(Category.VERB)
            .filter { it.tenses != null && it.id != word.id }
        
        val distractors = allVerbs.shuffled().take(2)
            .mapNotNull { it.tenses?.futur_I_ich }
            .filter { it.isNotEmpty() }
        
        val options = mutableListOf(correctFuturI)
        options.addAll(distractors)
        return options.shuffled()
    }
    
    fun generateClozeDistractors(correctWord: String, word: Word): List<String> {
        val allSonstiges = wordRepository.getWordsByCategory(Category.SONSTIGES)
            .filter { it.word != correctWord && it.id != word.id }
            .map { it.word }
        
        val distractors = allSonstiges.shuffled().take(2)
        val options = mutableListOf(correctWord)
        options.addAll(distractors)
        return options.shuffled()
    }
    
    fun generateNounSelectDistractors(correctAnswer: String, word: Word): List<String> {
        val allNouns = wordRepository.getWordsByCategory(Category.NOUN)
            .filter { it.word != correctAnswer && it.id != word.id }
            .map { it.word }
        
        val distractors = allNouns.shuffled().take(2)
        val options = mutableListOf(correctAnswer)
        options.addAll(distractors)
        return options.shuffled()
    }
    
    fun generateVerbSelectDistractors(
        correctVerbPart: String,
        word: Word,
        tenseKey: String,
        person: String
    ): List<String> {
        val distractors = mutableListOf<String>()
        
        when (tenseKey) {
            "praesens" -> {
                // Multi-form tense: use other person forms from same tense
                val persons = listOf("ich", "du", "er_sie_es", "wir", "ihr", "sie")
                persons.forEach { p ->
                    if (p != person) {
                        val form = Template.getVerbFormByPersonAndTense(word, p, tenseKey)
                        form?.let {
                            val (verbPart, _) = Template.splitVerb(it)
                            if (verbPart.isNotEmpty() && verbPart != correctVerbPart) {
                                distractors.add(verbPart)
                            }
                        }
                    }
                }
            }
            "praeteritum_ich", "partizip_II" -> {
                // Single-form tense: use forms from other tenses
                // Try praesens forms
                val praesensPersons = listOf("ich", "du", "er_sie_es", "wir", "ihr", "sie")
                praesensPersons.forEach { p ->
                    val form = Template.getVerbFormByPersonAndTense(word, p, "praesens")
                    form?.let {
                        val (verbPart, _) = Template.splitVerb(it)
                        if (verbPart.isNotEmpty() && verbPart != correctVerbPart) {
                            distractors.add(verbPart)
                        }
                    }
                }
                
                // Try other single-form tenses
                if (tenseKey == "praeteritum_ich") {
                    // If testing praeteritum, try partizip_II
                    word.tenses?.partizip_II?.let {
                        val (verbPart, _) = Template.splitVerb(it)
                        if (verbPart.isNotEmpty() && verbPart != correctVerbPart) {
                            distractors.add(verbPart)
                        }
                    }
                } else {
                    // If testing partizip_II, try praeteritum_ich
                    word.tenses?.praeteritum_ich?.let {
                        val (verbPart, _) = Template.splitVerb(it)
                        if (verbPart.isNotEmpty() && verbPart != correctVerbPart) {
                            distractors.add(verbPart)
                        }
                    }
                }
            }
        }
        
        // Build options: correct answer + 2-3 distractors
        val options = mutableListOf(correctVerbPart)
        options.addAll(distractors.distinct().shuffled().take(3))
        return options.shuffled()
    }
}


