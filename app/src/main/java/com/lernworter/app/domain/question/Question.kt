package com.lernworter.app.domain.question

sealed class Question {
    abstract val wordId: String
    abstract val prompt: String
    abstract val correctAnswer: String
    
    // Noun questions
    data class ArticleSelection(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String,
        val options: List<String>
    ) : Question()
    
    data class ArticleTyping(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String
    ) : Question()
    
    data class PluralSelection(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String,
        val options: List<String>
    ) : Question()
    
    data class PluralTyping(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String
    ) : Question()
    
    data class ArticlePluralSelection(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String,
        val options: List<String>
    ) : Question()
    
    // Noun questions from JSON (nomen_fragen.json)
    data class NounSelect(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String,
        val options: List<String>,
        val sentenceDisplay: String // The sentence with blank
    ) : Question()
    
    data class NounFillBlank(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String,
        val sentenceDisplay: String // The sentence with blank
    ) : Question()
    
    data class NounDictation(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String
    ) : Question()
    
    // Verb questions
    data class TenseSelection(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String,
        val options: List<String>
    ) : Question()
    
    data class TenseTyping(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String
    ) : Question()
    
    data class FuturIBuilder(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String,
        val options: List<String>
    ) : Question()
    
    data class FuturITyping(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String
    ) : Question()
    
    data class PraesensPersonTyping(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String
    ) : Question()
    
    // New verb task types
    data class VerbSelect(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String,
        val options: List<String>,
        val infinitiv: String,
        val tenseDisplay: String,
        val pronoun: String,
        val verbPart: String, // The part that goes in the blank
        val separablePrefix: String? = null // The prefix for separable verbs
    ) : Question()
    
    data class VerbFillBlank(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String,
        val infinitiv: String,
        val tenseDisplay: String,
        val pronoun: String,
        val firstLetter: String, // First letter hint
        val separablePrefix: String? = null
    ) : Question()
    
    data class VerbDictation(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String,
        val infinitiv: String,
        val tenseDisplay: String,
        val fullSentence: String // Full sentence for TTS
    ) : Question()
    
    // Sonstiges questions
    data class ClozeSelection(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String,
        val options: List<String>
    ) : Question()
    
    data class ClozeTyping(
        override val wordId: String,
        override val prompt: String,
        override val correctAnswer: String
    ) : Question()
}




