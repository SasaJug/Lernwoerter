package com.lernworter.app.domain.question

object AnswerValidator {
    
    fun validateAnswer(question: Question, userAnswer: String): Boolean {
        // For PluralTyping questions (noun plural forms), check capital letter requirement
        if (question is Question.PluralTyping) {
            val trimmedAnswer = userAnswer.trim()
            // Check if answer starts with a capital letter
            val firstChar = trimmedAnswer.firstOrNull()
            if (firstChar == null || !firstChar.isUpperCase()) {
                return false
            }
        }
        
        // For VerbFillBlank: Accept partial input (just the missing part) or full word
        if (question is Question.VerbFillBlank) {
            val trimmedAnswer = userAnswer.trim()
            val normalizedUser = normalizeAnswer(trimmedAnswer)
            val normalizedCorrect = normalizeAnswer(question.correctAnswer)
            // Accept if user typed just the missing part or the full word
            return normalizedUser == normalizedCorrect
        }
        
        // For VerbDictation: Validate full sentence including pronoun
        if (question is Question.VerbDictation) {
            val trimmedAnswer = userAnswer.trim()
            val normalizedUser = normalizeAnswer(trimmedAnswer)
            val normalizedCorrect = normalizeAnswer(question.correctAnswer)
            return normalizedUser == normalizedCorrect
        }
        
        // For NounFillBlank: Validate the word (case-insensitive, normalized)
        if (question is Question.NounFillBlank) {
            val trimmedAnswer = userAnswer.trim()
            val normalizedUser = normalizeAnswer(trimmedAnswer)
            val normalizedCorrect = normalizeAnswer(question.correctAnswer)
            return normalizedUser == normalizedCorrect
        }
        
        // For NounDictation: Validate full answer including article (e.g., "der Bleistift")
        if (question is Question.NounDictation) {
            val trimmedAnswer = userAnswer.trim()
            val normalizedUser = normalizeAnswer(trimmedAnswer)
            val normalizedCorrect = normalizeAnswer(question.correctAnswer)
            return normalizedUser == normalizedCorrect
        }
        
        // For NounSelect: Multiple choice, already handled by general case below
        // Normalize and compare content
        val normalizedUser = normalizeAnswer(userAnswer)
        val normalizedCorrect = normalizeAnswer(question.correctAnswer)
        return normalizedUser == normalizedCorrect
    }
    
    private fun normalizeAnswer(answer: String): String {
        return answer
            .trim()
            .lowercase()
            .replace("ä", "ae")
            .replace("ö", "oe")
            .replace("ü", "ue")
            .replace("ß", "ss")
    }
}


