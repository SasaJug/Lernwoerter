package com.lernworter.app.domain.generator

import com.lernworter.app.data.model.Word
import com.lernworter.app.domain.question.Question
import com.lernworter.app.domain.question.Template

class VerbTaskGenerator(
    private val distractorGenerator: DistractorGenerator
) {
    
    private val persons = listOf("ich", "du", "er_sie_es", "wir", "ihr", "sie")
    
    fun generateVerbTask(word: Word, taskType: String): Question? {
        if (word.tenses == null) return null
        
        // Determine available tenses
        val availableTenses = mutableListOf<String>()
        if (word.tenses.praesens != null) availableTenses.add("praesens")
        if (!word.tenses.praeteritum_ich.isNullOrEmpty()) availableTenses.add("praeteritum_ich")
        if (!word.tenses.partizip_II.isNullOrEmpty()) availableTenses.add("partizip_II")
        
        if (availableTenses.isEmpty()) return null
        
        // Randomly select tense
        val selectedTense = availableTenses.random()
        val tenseDisplay = Template.getTenseDisplayName(selectedTense)
        
        // Select person
        val selectedPerson = when (selectedTense) {
            "praesens" -> persons.random()
            "praeteritum_ich" -> "ich" // Only ich form available
            "partizip_II" -> persons.random() // Can use any person for Perfekt
            else -> "ich"
        }
        
        return when (taskType) {
            "verb_select" -> generateVerbSelect(word, selectedTense, tenseDisplay, selectedPerson)
            "verb_fill_blank" -> generateVerbFillBlank(word, selectedTense, tenseDisplay, selectedPerson)
            "verb_dictation" -> generateVerbDictation(word, selectedTense, tenseDisplay, selectedPerson)
            else -> null
        }
    }
    
    private fun generateVerbSelect(
        word: Word,
        tenseKey: String,
        tenseDisplay: String,
        person: String
    ): Question.VerbSelect? {
        val verbForm = Template.getVerbFormByPersonAndTense(word, person, tenseKey) ?: return null
        val (verbPart, prefix) = Template.splitVerb(verbForm)
        
        // Get pronoun display
        val pronounDisplay = Template.getPronounDisplay(person)
        
        // Build prompt: "Du [ ___ ] zu"
        val prompt = if (prefix.isNotEmpty()) {
            "$pronounDisplay [ ___ ] $prefix"
        } else {
            "$pronounDisplay [ ___ ]"
        }
        
        // Generate distractors (only verb forms, no pronoun/prefix)
        val options = distractorGenerator.generateVerbSelectDistractors(
            correctVerbPart = verbPart,
            word = word,
            tenseKey = tenseKey,
            person = person
        )
        
        return Question.VerbSelect(
            wordId = word.id,
            prompt = prompt,
            correctAnswer = verbPart,
            options = options,
            infinitiv = word.word,
            tenseDisplay = tenseDisplay,
            pronoun = pronounDisplay,
            verbPart = verbPart,
            separablePrefix = if (prefix.isNotEmpty()) prefix else null
        )
    }
    
    private fun generateVerbFillBlank(
        word: Word,
        tenseKey: String,
        tenseDisplay: String,
        person: String
    ): Question.VerbFillBlank? {
        val verbForm = Template.getVerbFormByPersonAndTense(word, person, tenseKey) ?: return null
        val pronounDisplay = Template.getPronounDisplay(person)

        // For Perfekt: ask for the auxiliary verb, show participle as hint
        if (tenseKey == "partizip_II") {
            val auxiliaryBase = word.tenses?.auxiliaryVerb ?: "habe"
            val conjugatedAux = getConjugatedAuxiliary(auxiliaryBase, person)
            if (conjugatedAux.isEmpty()) return null
            val firstLetter = conjugatedAux.first().toString()
            return Question.VerbFillBlank(
                wordId = word.id,
                prompt = "$pronounDisplay ${firstLetter}___ ($verbForm)",
                correctAnswer = conjugatedAux,
                infinitiv = word.word,
                tenseDisplay = tenseDisplay,
                pronoun = pronounDisplay,
                firstLetter = firstLetter,
                separablePrefix = null
            )
        }

        val (verbPart, prefix) = Template.splitVerb(verbForm)
        if (verbPart.isEmpty()) return null

        val firstLetter = verbPart.first().toString()
        val prompt = if (prefix.isNotEmpty()) {
            "$pronounDisplay ${firstLetter}___ $prefix"
        } else {
            "$pronounDisplay ${firstLetter}___"
        }

        return Question.VerbFillBlank(
            wordId = word.id,
            prompt = prompt,
            correctAnswer = verbPart,
            infinitiv = word.word,
            tenseDisplay = tenseDisplay,
            pronoun = pronounDisplay,
            firstLetter = firstLetter,
            separablePrefix = if (prefix.isNotEmpty()) prefix else null
        )
    }
    
    private fun getConjugatedAuxiliary(auxiliaryBase: String, person: String): String {
        return when (auxiliaryBase) {
            "habe" -> {
                when (person) {
                    "ich" -> "habe"
                    "du" -> "hast"
                    "er_sie_es", "er/sie/es" -> "hat"
                    "wir" -> "haben"
                    "ihr" -> "habt"
                    "sie_Sie", "sie" -> "haben"
                    else -> "habe"
                }
            }
            "bin" -> {
                when (person) {
                    "ich" -> "bin"
                    "du" -> "bist"
                    "er_sie_es", "er/sie/es" -> "ist"
                    "wir" -> "sind"
                    "ihr" -> "seid"
                    "sie_Sie", "sie" -> "sind"
                    else -> "bin"
                }
            }
            else -> auxiliaryBase
        }
    }
    
    private fun generateVerbDictation(
        word: Word,
        tenseKey: String,
        tenseDisplay: String,
        person: String
    ): Question.VerbDictation? {
        val verbForm = Template.getVerbFormByPersonAndTense(word, person, tenseKey) ?: return null
        
        // Get pronoun display
        val pronounDisplay = Template.getPronounDisplay(person)
        
        // Build full sentence
        val fullSentence = when (tenseKey) {
            "partizip_II" -> {
                // For Perfekt: "Ich habe zugehört" or "Ich bin gegangen"
                val auxiliaryBase = word.tenses?.auxiliaryVerb ?: "habe"
                val conjugatedAuxiliary = getConjugatedAuxiliary(auxiliaryBase, person)
                "$pronounDisplay $conjugatedAuxiliary $verbForm"
            }
            else -> {
                // For other tenses: "Du hörst zu" or "Ich hielt ein"
                val (verbPart, prefix) = Template.splitVerb(verbForm)
                if (prefix.isNotEmpty()) {
                    "$pronounDisplay $verbPart $prefix"
                } else {
                    "$pronounDisplay $verbPart"
                }
            }
        }
        
        return Question.VerbDictation(
            wordId = word.id,
            prompt = "", // No text prompt for dictation
            correctAnswer = fullSentence,
            infinitiv = word.word,
            tenseDisplay = tenseDisplay,
            fullSentence = fullSentence
        )
    }
}

