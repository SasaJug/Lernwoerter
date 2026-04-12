package com.lernworter.app.domain.generator

import com.lernworter.app.data.model.Category
import com.lernworter.app.data.model.Word
import com.lernworter.app.data.repository.NounQuestionRepository
import com.lernworter.app.domain.question.Question
import com.lernworter.app.domain.question.Template

class QuestionGenerator(
    private val distractorGenerator: DistractorGenerator,
    private val nounQuestionRepository: NounQuestionRepository? = null
) {
    private val verbTaskGenerator = VerbTaskGenerator(distractorGenerator)
    
    fun generateQuestion(word: Word): Question? {
        return when (word.category) {
            Category.NOUN -> generateNounQuestion(word)
            Category.VERB -> generateVerbQuestion(word)
            Category.SONSTIGES -> generateSonstigesQuestion(word)
        }
    }
    
    private fun generateNounQuestion(word: Word): Question? {
        if (word.article == null || word.plural == null) return null
        
        // Check if JSON questions exist for this word
        val hasJsonQuestions = nounQuestionRepository?.hasQuestionsForWord(word.id) == true
        
        // Randomly choose between JSON questions and generated questions (50/50 split)
        val useJsonQuestion = hasJsonQuestions && kotlin.random.Random.nextBoolean()
        
        if (useJsonQuestion) {
            val jsonQuestion = nounQuestionRepository?.getRandomQuestionForWord(word.id)
            if (jsonQuestion != null) {
                return convertJsonQuestionToQuestion(jsonQuestion, word)
            }
        }
        
        // Fall back to generated questions
        val questionTypes = listOf(
            { generateArticleSelection(word) },
            { generateArticleTyping(word) },
            { generatePluralTyping(word) }
        )
        
        return questionTypes.random()()
    }
    
    private fun convertJsonQuestionToQuestion(jsonQuestion: com.lernworter.app.data.model.NounQuestionJson, word: Word): Question {
        return when (jsonQuestion.type) {
            "select" -> {
                // Generate distractors for select type
                val options = distractorGenerator.generateNounSelectDistractors(
                    jsonQuestion.correct_answer,
                    word
                )
                Question.NounSelect(
                    wordId = jsonQuestion.word_id,
                    prompt = jsonQuestion.sentence_display ?: "",
                    correctAnswer = jsonQuestion.correct_answer,
                    options = options,
                    sentenceDisplay = jsonQuestion.sentence_display ?: ""
                )
            }
            "fill_blank" -> {
                Question.NounFillBlank(
                    wordId = jsonQuestion.word_id,
                    prompt = jsonQuestion.sentence_display ?: "",
                    correctAnswer = jsonQuestion.correct_answer,
                    sentenceDisplay = jsonQuestion.sentence_display ?: ""
                )
            }
            "dictation" -> {
                Question.NounDictation(
                    wordId = jsonQuestion.word_id,
                    prompt = "Höre zu, dann schreibe",
                    correctAnswer = jsonQuestion.correct_answer
                )
            }
            else -> {
                // Fallback to generated question if type is unknown
                generateArticleSelection(word)
            }
        }
    }
    
    private fun generateArticleSelection(word: Word): Question {
        val prompt = Template.articleSelectionPrompt(word)
        val options = distractorGenerator.generateArticleDistractors(word.article!!)
        return Question.ArticleSelection(
            wordId = word.id,
            prompt = prompt,
            correctAnswer = word.article!!,
            options = options
        )
    }
    
    private fun generateArticleTyping(word: Word): Question {
        val prompt = Template.articleTypingPrompt(word)
        return Question.ArticleTyping(
            wordId = word.id,
            prompt = prompt,
            correctAnswer = word.article!!
        )
    }
    
    private fun generatePluralSelection(word: Word): Question {
        val prompt = Template.pluralSelectionPrompt(word)
        val options = distractorGenerator.generatePluralDistractors(word.plural!!, word)
        return Question.PluralSelection(
            wordId = word.id,
            prompt = prompt,
            correctAnswer = word.plural!!,
            options = options
        )
    }
    
    private fun generatePluralTyping(word: Word): Question {
        val prompt = Template.pluralTypingPrompt(word)
        return Question.PluralTyping(
            wordId = word.id,
            prompt = prompt,
            correctAnswer = "die ${word.plural!!}"
        )
    }
    
    private fun generateArticlePluralSelection(word: Word): Question {
        val prompt = Template.articlePluralSelectionPrompt(word)
        val options = distractorGenerator.generateArticlePluralDistractors(
            "die",
            word.plural!!,
            word
        )
        return Question.ArticlePluralSelection(
            wordId = word.id,
            prompt = prompt,
            correctAnswer = "die ${word.plural}",
            options = options
        )
    }
    
    private fun generateVerbQuestion(word: Word): Question? {
        if (word.tenses == null) return null
        
        // Only new verb task types
        val questionTypes = listOf(
            { verbTaskGenerator.generateVerbTask(word, "verb_select") },
            { verbTaskGenerator.generateVerbTask(word, "verb_fill_blank") },
            { verbTaskGenerator.generateVerbTask(word, "verb_dictation") }
        )
        
        // Try generating a question, filtering out nulls
        val attempts = questionTypes.shuffled()
        for (questionType in attempts) {
            val question = questionType()
            if (question != null) {
                return question
            }
        }
        
        return null
    }
    
    private fun getPraesensForm(word: Word, person: String = "ich"): String {
        return when (person) {
            "ich" -> word.tenses?.praesens?.ich ?: ""
            "du" -> word.tenses?.praesens?.du ?: ""
            "er/sie/es" -> word.tenses?.praesens?.er_sie_es ?: ""
            "wir" -> word.tenses?.praesens?.wir ?: ""
            "ihr" -> word.tenses?.praesens?.ihr ?: ""
            "sie" -> word.tenses?.praesens?.sie_Sie ?: ""
            else -> word.tenses?.praesens?.ich ?: ""
        }
    }
    
    private fun getPraeteritumForm(word: Word): String {
        return word.tenses?.praeteritum_ich ?: ""
    }
    
    private fun getFuturIForm(word: Word): String {
        return word.tenses?.futur_I_ich ?: ""
    }
    
    private fun generateTenseSelection(word: Word): Question {
        // Try all tenses and find one that has data
        val availableTenses = mutableListOf<String>()
        if (getPraesensForm(word).isNotEmpty()) availableTenses.add("praesens")
        if (getPraeteritumForm(word).isNotEmpty()) availableTenses.add("praeteritum")
        if (getFuturIForm(word).isNotEmpty()) availableTenses.add("futurI")
        
        if (availableTenses.isEmpty()) {
            // Fallback: use praesens even if empty (shouldn't happen if word has tenses)
            return Question.TenseSelection(
                wordId = word.id,
                prompt = Template.tenseSelectionPrompt(word, "Präsens"),
                correctAnswer = getPraesensForm(word),
                options = listOf(getPraesensForm(word))
            )
        }
        
        val tenses = availableTenses.random()
        val tenseName = Template.getTenseName(tenses)
        val prompt = Template.tenseSelectionPrompt(word, tenseName)
        val correctAnswer = when (tenses) {
            "praesens" -> getPraesensForm(word)
            "praeteritum" -> getPraeteritumForm(word)
            "futurI" -> getFuturIForm(word)
            else -> ""
        }
        val options = distractorGenerator.generateTenseDistractors(correctAnswer, word)
        return Question.TenseSelection(
            wordId = word.id,
            prompt = prompt,
            correctAnswer = correctAnswer,
            options = options
        )
    }
    
    private fun generateTenseTyping(word: Word): Question {
        // Try all tenses and find one that has data
        val availableTenses = mutableListOf<String>()
        if (getPraesensForm(word).isNotEmpty()) availableTenses.add("praesens")
        if (getPraeteritumForm(word).isNotEmpty()) availableTenses.add("praeteritum")
        if (getFuturIForm(word).isNotEmpty()) availableTenses.add("futurI")
        
        if (availableTenses.isEmpty()) {
            // Fallback: use praesens even if empty (shouldn't happen if word has tenses)
            return Question.TenseTyping(
                wordId = word.id,
                prompt = Template.tenseTypingPrompt(word, "Präsens"),
                correctAnswer = getPraesensForm(word)
            )
        }
        
        val tenses = availableTenses.random()
        val tenseName = Template.getTenseName(tenses)
        val prompt = Template.tenseTypingPrompt(word, tenseName)
        val correctAnswer = when (tenses) {
            "praesens" -> getPraesensForm(word)
            "praeteritum" -> getPraeteritumForm(word)
            "futurI" -> getFuturIForm(word)
            else -> ""
        }
        return Question.TenseTyping(
            wordId = word.id,
            prompt = prompt,
            correctAnswer = correctAnswer
        )
    }
    
    private fun generateFuturIBuilder(word: Word): Question {
        val prompt = Template.futurIBuilderPrompt(word)
        val futurI = getFuturIForm(word)
        if (futurI.isEmpty()) {
            // Fallback to tense typing if futurI is not available
            return generateTenseTyping(word)
        }
        val options = distractorGenerator.generateFuturIDistractors(futurI, word)
        return Question.FuturIBuilder(
            wordId = word.id,
            prompt = prompt,
            correctAnswer = futurI,
            options = options
        )
    }
    
    private fun generateFuturITyping(word: Word): Question {
        val prompt = Template.futurITypingPrompt(word)
        val futurI = getFuturIForm(word)
        if (futurI.isEmpty()) {
            // Fallback to tense typing if futurI is not available
            return generateTenseTyping(word)
        }
        return Question.FuturITyping(
            wordId = word.id,
            prompt = prompt,
            correctAnswer = futurI
        )
    }
    
    private fun generatePraesensPersonTyping(word: Word): Question {
        val persons = listOf("ich", "du", "er/sie/es", "wir", "ihr", "sie")
        val person = persons.random()
        val personName = Template.getPersonName(person)
        val prompt = Template.praesensPersonTypingPrompt(word, personName)
        val correctAnswer = getPraesensForm(word, person)
        if (correctAnswer.isEmpty()) {
            // Fallback to ich if the selected person form is empty
            return Question.PraesensPersonTyping(
                wordId = word.id,
                prompt = Template.praesensPersonTypingPrompt(word, Template.getPersonName("ich")),
                correctAnswer = getPraesensForm(word, "ich")
            )
        }
        return Question.PraesensPersonTyping(
            wordId = word.id,
            prompt = prompt,
            correctAnswer = correctAnswer
        )
    }
    
    private fun generateSonstigesQuestion(word: Word): Question? {
        // For sonstiges, we can create simple word questions
        // If usage exists, use cloze questions, otherwise use simple word typing
        if (word.usage != null) {
            val questionTypes = listOf(
                { generateClozeSelection(word) },
                { generateClozeTyping(word) }
            )
            return questionTypes.random()()
        } else {
            // Simple word typing question when no usage field
            return generateWordTyping(word)
        }
    }
    
    private fun generateWordTyping(word: Word): Question {
        val prompt = "Wie schreibt man \"${word.word}\"?"
        return Question.ClozeTyping(
            wordId = word.id,
            prompt = prompt,
            correctAnswer = word.word
        )
    }
    
    private fun generateClozeSelection(word: Word): Question {
        val prompt = Template.clozeSelectionPrompt(word)
        val options = distractorGenerator.generateClozeDistractors(word.word, word)
        return Question.ClozeSelection(
            wordId = word.id,
            prompt = prompt,
            correctAnswer = word.word,
            options = options
        )
    }
    
    private fun generateClozeTyping(word: Word): Question {
        val prompt = Template.clozeTypingPrompt(word)
        return Question.ClozeTyping(
            wordId = word.id,
            prompt = prompt,
            correctAnswer = word.word
        )
    }
}


