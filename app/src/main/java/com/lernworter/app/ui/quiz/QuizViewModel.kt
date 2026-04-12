package com.lernworter.app.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lernworter.app.data.model.Category
import com.lernworter.app.data.repository.WordRepository
import com.lernworter.app.domain.generator.QuestionGenerator
import com.lernworter.app.domain.question.AnswerValidator
import com.lernworter.app.domain.repetition.SessionHistoryStore
import com.lernworter.app.domain.repetition.SessionRecord
import com.lernworter.app.domain.repetition.SpacedRepetitionTracker
import com.lernworter.app.ui.tts.TtsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.InternalSerializationApi

class QuizViewModel(
    private val wordRepository: WordRepository,
    private val questionGenerator: QuestionGenerator,
    private val repetitionTracker: SpacedRepetitionTracker,
    private val ttsManager: TtsManager,
    private val sessionHistoryStore: SessionHistoryStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var currentQuestionIndex: Int = 0
    private val sessionMistakes = mutableListOf<String>()

    init {
        loadNextQuestion()
    }

    fun loadNextQuestion(retryCount: Int = 0) {
        viewModelScope.launch {
            if (_uiState.value.isSessionComplete) return@launch
            if (retryCount > 10) {
                _uiState.value = _uiState.value.copy(isLoading = false, currentQuestion = null)
                return@launch
            }

            _uiState.value = _uiState.value.copy(isLoading = true)

            val allWords = wordRepository.getAllWords()
            if (allWords.isEmpty()) {
                _uiState.value = _uiState.value.copy(isLoading = false, currentQuestion = null)
                return@launch
            }

            val nextWord = repetitionTracker.getNextWord(allWords, currentQuestionIndex, sessionMistakes)
            if (nextWord == null) {
                _uiState.value = _uiState.value.copy(isLoading = false, currentQuestion = null)
                return@launch
            }

            val question = questionGenerator.generateQuestion(nextWord)
            if (question == null) {
                loadNextQuestion(retryCount + 1)
                return@launch
            }

            repetitionTracker.recordWordShown(nextWord.id)

            val currentState = _uiState.value
            val updatedState = when (nextWord.category) {
                Category.NOUN -> currentState.copy(nomenCount = currentState.nomenCount + 1)
                Category.VERB -> currentState.copy(verbenCount = currentState.verbenCount + 1)
                Category.SONSTIGES -> currentState.copy(sonstigesCount = currentState.sonstigesCount + 1)
            }

            currentQuestionIndex++

            _uiState.value = updatedState.copy(
                currentQuestion = question,
                userAnswer = "",
                isAnswered = false,
                isCorrect = null,
                isLoading = false,
                questionNumber = currentQuestionIndex
            )

            speakQuestion(question)
        }
    }

    @OptIn(InternalSerializationApi::class)
    fun submitAnswer(answer: String) {
        val question = _uiState.value.currentQuestion ?: return
        val isCorrect = AnswerValidator.validateAnswer(question, answer)

        val word = wordRepository.getWordById(question.wordId)
        val wordCategory = word?.category ?: Category.NOUN

        if (!isCorrect) sessionMistakes.add(question.wordId)

        val currentState = _uiState.value

        val newCorrect = if (isCorrect) currentState.sessionCorrectCount + 1 else currentState.sessionCorrectCount
        val newIncorrect = if (!isCorrect) currentState.sessionIncorrectCount + 1 else currentState.sessionIncorrectCount

        val (newNomenCorrect, newVerbenCorrect, newSonstigesCorrect) = when (wordCategory) {
            Category.NOUN -> Triple(
                if (isCorrect) currentState.nomenCorrectCount + 1 else currentState.nomenCorrectCount,
                currentState.verbenCorrectCount,
                currentState.sonstigesCorrectCount
            )
            Category.VERB -> Triple(
                currentState.nomenCorrectCount,
                if (isCorrect) currentState.verbenCorrectCount + 1 else currentState.verbenCorrectCount,
                currentState.sonstigesCorrectCount
            )
            Category.SONSTIGES -> Triple(
                currentState.nomenCorrectCount,
                currentState.verbenCorrectCount,
                if (isCorrect) currentState.sonstigesCorrectCount + 1 else currentState.sonstigesCorrectCount
            )
        }

        val isSessionComplete = currentQuestionIndex >= currentState.totalQuestions

        _uiState.value = currentState.copy(
            userAnswer = answer,
            isAnswered = true,
            isCorrect = isCorrect,
            sessionCorrectCount = newCorrect,
            sessionIncorrectCount = newIncorrect,
            nomenCorrectCount = newNomenCorrect,
            verbenCorrectCount = newVerbenCorrect,
            sonstigesCorrectCount = newSonstigesCorrect,
            isSessionComplete = isSessionComplete
        )

        repetitionTracker.updateProgress(question.wordId, isCorrect)

        if (isSessionComplete) {
            val s = _uiState.value
            sessionHistoryStore.saveSession(
                SessionRecord(
                    sessionId = System.currentTimeMillis().toString(),
                    timestamp = System.currentTimeMillis(),
                    totalQuestions = currentState.totalQuestions,
                    correctCount = newCorrect,
                    incorrectCount = newIncorrect,
                    nomenTotal = s.nomenCount,
                    nomenCorrect = newNomenCorrect,
                    verbenTotal = s.verbenCount,
                    verbenCorrect = newVerbenCorrect,
                    sonstigesTotal = s.sonstigesCount,
                    sonstigesCorrect = newSonstigesCorrect
                )
            )
        }
    }

    fun replayTTS() {
        val question = _uiState.value.currentQuestion ?: return
        speakQuestion(question)
    }

    fun startNewSession() {
        currentQuestionIndex = 0
        sessionMistakes.clear()

        _uiState.value = _uiState.value.copy(
            questionNumber = 0,
            nomenCount = 0,
            verbenCount = 0,
            sonstigesCount = 0,
            sessionCorrectCount = 0,
            sessionIncorrectCount = 0,
            nomenCorrectCount = 0,
            verbenCorrectCount = 0,
            sonstigesCorrectCount = 0,
            isSessionComplete = false
        )

        loadNextQuestion()
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }

    private fun speakQuestion(question: com.lernworter.app.domain.question.Question) {
        if (!ttsManager.isAvailable()) return
        when (question) {
            is com.lernworter.app.domain.question.Question.VerbDictation ->
                ttsManager.speak(question.correctAnswer)
            is com.lernworter.app.domain.question.Question.NounDictation ->
                ttsManager.speak(question.correctAnswer)
            is com.lernworter.app.domain.question.Question.VerbSelect,
            is com.lernworter.app.domain.question.Question.VerbFillBlank -> {
                val w = wordRepository.getWordById(question.wordId)
                w?.word?.let { ttsManager.speak(it) }
            }
            is com.lernworter.app.domain.question.Question.NounSelect ->
                ttsManager.speak(replaceBlanks(question.sentenceDisplay, question.correctAnswer))
            is com.lernworter.app.domain.question.Question.NounFillBlank ->
                ttsManager.speak(replaceBlanks(question.sentenceDisplay, question.correctAnswer))
            is com.lernworter.app.domain.question.Question.ClozeSelection ->
                ttsManager.speak(replaceBlanks(question.prompt, question.correctAnswer))
            is com.lernworter.app.domain.question.Question.ClozeTyping -> {
                if (question.prompt.contains("Wie schreibt man", ignoreCase = true)) {
                    ttsManager.speak(question.correctAnswer)
                } else {
                    ttsManager.speak(replaceBlanks(question.prompt, question.correctAnswer))
                }
            }
            else -> ttsManager.speak(question.prompt)
        }
    }

    private fun replaceBlanks(sentence: String, correctAnswer: String): String {
        if (sentence.isBlank()) return correctAnswer
        var result = sentence.replace(Regex("[A-Za-zÄÖÜäöüß]*_+[A-Za-zÄÖÜäöüß]*"), correctAnswer)
        result = result.replace(Regex("_+"), correctAnswer)
        return result.trim()
    }
}
