package com.lernworter.app.ui.quiz

import com.lernworter.app.domain.question.Question

data class QuizUiState(
    val currentQuestion: Question? = null,
    val userAnswer: String = "",
    val isAnswered: Boolean = false,
    val isCorrect: Boolean? = null,
    val isLoading: Boolean = false,
    val questionNumber: Int = 0,
    val totalQuestions: Int = 20,
    val nomenCount: Int = 0,
    val verbenCount: Int = 0,
    val sonstigesCount: Int = 0,
    val sessionCorrectCount: Int = 0,
    val sessionIncorrectCount: Int = 0,
    val nomenCorrectCount: Int = 0,
    val verbenCorrectCount: Int = 0,
    val sonstigesCorrectCount: Int = 0,
    val isSessionComplete: Boolean = false
)


