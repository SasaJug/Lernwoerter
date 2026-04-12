package com.lernworter.app.domain.question

import com.lernworter.app.data.model.Word

object Template {
    
    // Noun templates
    fun articleSelectionPrompt(word: Word): String {
        return "Was ist der Artikel von \"${word.word}\"?"
    }
    
    fun articleTypingPrompt(word: Word): String {
        return "Was ist der Artikel von \"${word.word}\"?"
    }
    
    fun pluralSelectionPrompt(word: Word): String {
        val article = word.article ?: "?"
        return "Was ist der Plural von \"$article ${word.word}\"?"
    }
    
    fun pluralTypingPrompt(word: Word): String {
        val article = word.article ?: "?"
        return "Was ist der Plural von \"$article ${word.word}\"?"
    }
    
    fun articlePluralSelectionPrompt(word: Word): String {
        return "Was ist der Artikel und Plural von \"${word.word}\"?"
    }
    
    // Verb templates
    fun tenseSelectionPrompt(word: Word, tense: String): String {
        return "Was ist die Form von \"${word.word}\" im $tense?"
    }
    
    fun tenseTypingPrompt(word: Word, tense: String): String {
        return "Was ist die Form von \"${word.word}\" im $tense?"
    }
    
    fun futurIBuilderPrompt(word: Word): String {
        return "Bilde Futur I von \"${word.word}\""
    }
    
    fun futurITypingPrompt(word: Word): String {
        return "Bilde Futur I von \"${word.word}\""
    }
    
    fun praesensPersonTypingPrompt(word: Word, person: String): String {
        return "Was ist die $person Person von \"${word.word}\" im Präsens?"
    }
    
    // Sonstiges templates
    fun clozeSelectionPrompt(word: Word): String {
        val usage = word.usage ?: ""
        return usage.replace(word.word, "_____")
    }
    
    fun clozeTypingPrompt(word: Word): String {
        val usage = word.usage ?: ""
        return usage.replace(word.word, "_____")
    }
    
    // Helper to get tense name in German
    fun getTenseName(tenseKey: String): String {
        return when (tenseKey) {
            "praesens" -> "Präsens"
            "praeteritum" -> "Präteritum"
            "futurI" -> "Futur I"
            else -> tenseKey
        }
    }
    
    // Helper to get person name in German
    fun getPersonName(person: String): String {
        return when (person) {
            "ich" -> "1. Person Singular (ich)"
            "du" -> "2. Person Singular (du)"
            "er/sie/es" -> "3. Person Singular (er/sie/es)"
            "wir" -> "1. Person Plural (wir)"
            "ihr" -> "2. Person Plural (ihr)"
            "sie" -> "3. Person Plural (sie)"
            else -> person
        }
    }
    
    // Verb task utilities
    fun getTenseDisplayName(tenseKey: String): String {
        return when (tenseKey) {
            "praesens" -> "Gegenwart (Präsens)"
            "praeteritum_ich" -> "Vergangenheit (Präteritum)"
            "partizip_II" -> "Vergangenheit (Perfekt)"
            else -> tenseKey
        }
    }
    
    fun getPronounDisplay(pronoun: String): String {
        return when (pronoun) {
            "ich" -> "Ich"
            "du" -> "Du"
            "er_sie_es", "er/sie/es" -> "Er/Sie/Es"
            "wir" -> "Wir"
            "ihr" -> "Ihr"
            "sie_Sie", "sie" -> "Sie"
            else -> pronoun.capitalize()
        }
    }
    
    fun getVerbFormByPersonAndTense(word: Word, person: String, tenseKey: String): String? {
        return when (tenseKey) {
            "praesens" -> {
                when (person) {
                    "ich" -> word.tenses?.praesens?.ich
                    "du" -> word.tenses?.praesens?.du
                    "er_sie_es", "er/sie/es" -> word.tenses?.praesens?.er_sie_es
                    "wir" -> word.tenses?.praesens?.wir
                    "ihr" -> word.tenses?.praesens?.ihr
                    "sie_Sie", "sie" -> word.tenses?.praesens?.sie_Sie
                    else -> null
                }
            }
            "praeteritum_ich" -> {
                // For Präteritum, we only have ich form, but we can use it for all persons
                word.tenses?.praeteritum_ich
            }
            "partizip_II" -> {
                word.tenses?.partizip_II
            }
            else -> null
        }
    }
    
    fun splitVerb(verbForm: String): Pair<String, String> {
        return if (verbForm.contains(" ")) {
            val parts = verbForm.split(" ", limit = 2)
            Pair(parts[0], parts[1])
        } else {
            Pair(verbForm, "")
        }
    }
}


