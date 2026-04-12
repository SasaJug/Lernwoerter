package com.lernworter.app.ui.quiz

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lernworter.app.domain.question.Question
import com.lernworter.app.ui.components.AnswerInput
import com.lernworter.app.ui.components.McqButtons
import com.lernworter.app.ui.components.VerbSelectDisplay
import com.lernworter.app.ui.components.VerbFillBlankDisplay
import com.lernworter.app.ui.components.VerbDictationDisplay
import kotlin.math.roundToInt

@Composable
fun SessionCompleteScreen(
    uiState: QuizUiState,
    onStartNewSession: () -> Unit,
    onViewStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalQuestions = uiState.totalQuestions
    val correctCount = uiState.sessionCorrectCount
    val incorrectCount = uiState.sessionIncorrectCount
    val successRate = if (totalQuestions > 0) {
        (correctCount * 100) / totalQuestions
    } else {
        0
    }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Title
        Text(
            text = "Sitzung abgeschlossen",
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Total stats
        Text(
            text = "Richtig: $correctCount / Falsch: $incorrectCount von $totalQuestions Fragen",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Success rate
        Text(
            text = "Erfolgsrate: $successRate%",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.secondary
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Category breakdown
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.nomenCount > 0) {
                Text(
                    text = "Nomen: ${uiState.nomenCorrectCount} richtig von ${uiState.nomenCount} Fragen",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
            
            if (uiState.verbenCount > 0) {
                Text(
                    text = "Verben: ${uiState.verbenCorrectCount} richtig von ${uiState.verbenCount} Fragen",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
            
            if (uiState.sonstigesCount > 0) {
                Text(
                    text = "Sonstiges: ${uiState.sonstigesCorrectCount} richtig von ${uiState.sonstigesCount} Fragen",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Start new session button
        Button(
            onClick = onStartNewSession,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Text(
                text = "Neue Sitzung starten",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Button(
            onClick = onViewStats,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Text(
                text = "Statistiken anzeigen",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    onViewStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var answerText by remember { mutableStateOf("") }

    LaunchedEffect(uiState.questionNumber) {
        answerText = if (uiState.currentQuestion is Question.PluralTyping) "die " else ""
    }

    // Shake animation for wrong answers
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(uiState.sessionIncorrectCount) {
        if (uiState.sessionIncorrectCount > 0) {
            repeat(4) { i ->
                shakeOffset.animateTo(if (i % 2 == 0) 40f else -40f, tween(80))
            }
            shakeOffset.animateTo(0f, tween(80))
        }
    }

    // Progress bar animation
    val progress by animateFloatAsState(
        targetValue = uiState.questionNumber / uiState.totalQuestions.toFloat(),
        animationSpec = tween(500),
        label = "progress"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when {
            uiState.isSessionComplete -> {
                SessionCompleteScreen(
                    uiState = uiState,
                    onStartNewSession = { viewModel.startNewSession() },
                    onViewStats = onViewStats,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            uiState.isLoading -> {
                CircularProgressIndicator()
            }
            uiState.currentQuestion == null -> {
                Text(
                    text = "Keine Fragen verfügbar",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Progress bar
                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )

                    // Top bar: Stats icon + TTS replay
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = onViewStats) {
                            Icon(Icons.Default.BarChart, contentDescription = "Statistiken")
                        }
                        IconButton(onClick = { viewModel.replayTTS() }) {
                            Icon(Icons.Default.VolumeUp, contentDescription = "Wiederholen")
                        }
                    }

                    // Question Card with shake on wrong answer
                    QuestionCard(
                        question = uiState.currentQuestion!!,
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                    )

                    // Answer Section
                    when (val question = uiState.currentQuestion) {
                        is Question.VerbSelect -> {
                            VerbSelectDisplay(
                                prompt = question.prompt,
                                options = question.options,
                                onOptionSelected = { answer ->
                                    if (!uiState.isAnswered) viewModel.submitAnswer(answer)
                                },
                                enabled = !uiState.isAnswered,
                                modifier = Modifier.fillMaxWidth(),
                                isAnswered = uiState.isAnswered,
                                correctAnswer = question.correctAnswer,
                                selectedAnswer = uiState.userAnswer
                            )
                        }
                        is Question.VerbFillBlank -> {
                            VerbFillBlankDisplay(
                                prompt = question.prompt,
                                value = answerText,
                                onValueChange = { answerText = it },
                                onEnterPressed = {
                                    if (!uiState.isAnswered && answerText.isNotBlank()) viewModel.submitAnswer(answerText)
                                },
                                enabled = !uiState.isAnswered,
                                modifier = Modifier.fillMaxWidth()
                            )
                            SubmitButton(enabled = !uiState.isAnswered && answerText.isNotBlank()) {
                                viewModel.submitAnswer(answerText)
                            }
                        }
                        is Question.VerbDictation -> {
                            VerbDictationDisplay(
                                instruction = "Höre zu und schreibe dann",
                                value = answerText,
                                onValueChange = { answerText = it },
                                onEnterPressed = {
                                    if (!uiState.isAnswered && answerText.isNotBlank()) viewModel.submitAnswer(answerText)
                                },
                                enabled = !uiState.isAnswered,
                                modifier = Modifier.fillMaxWidth()
                            )
                            SubmitButton(enabled = !uiState.isAnswered && answerText.isNotBlank()) {
                                viewModel.submitAnswer(answerText)
                            }
                        }
                        is Question.ArticleSelection,
                        is Question.PluralSelection,
                        is Question.ArticlePluralSelection,
                        is Question.TenseSelection,
                        is Question.FuturIBuilder,
                        is Question.ClozeSelection,
                        is Question.NounSelect -> {
                            val options = when (question) {
                                is Question.ArticleSelection -> question.options
                                is Question.PluralSelection -> question.options
                                is Question.ArticlePluralSelection -> question.options
                                is Question.TenseSelection -> question.options
                                is Question.FuturIBuilder -> question.options
                                is Question.ClozeSelection -> question.options
                                is Question.NounSelect -> question.options
                                else -> emptyList()
                            }
                            McqButtons(
                                options = options,
                                onOptionSelected = { answer ->
                                    if (!uiState.isAnswered) viewModel.submitAnswer(answer)
                                },
                                enabled = !uiState.isAnswered,
                                modifier = Modifier.fillMaxWidth(),
                                isAnswered = uiState.isAnswered,
                                correctAnswer = question.correctAnswer,
                                selectedAnswer = uiState.userAnswer
                            )
                        }
                        is Question.NounFillBlank -> {
                            VerbFillBlankDisplay(
                                prompt = question.sentenceDisplay,
                                value = answerText,
                                onValueChange = { answerText = it },
                                onEnterPressed = {
                                    if (!uiState.isAnswered && answerText.isNotBlank()) viewModel.submitAnswer(answerText)
                                },
                                enabled = !uiState.isAnswered,
                                modifier = Modifier.fillMaxWidth()
                            )
                            SubmitButton(enabled = !uiState.isAnswered && answerText.isNotBlank()) {
                                viewModel.submitAnswer(answerText)
                            }
                        }
                        is Question.NounDictation -> {
                            VerbDictationDisplay(
                                instruction = "Höre zu und schreibe dann",
                                value = answerText,
                                onValueChange = { answerText = it },
                                onEnterPressed = {
                                    if (!uiState.isAnswered && answerText.isNotBlank()) viewModel.submitAnswer(answerText)
                                },
                                enabled = !uiState.isAnswered,
                                modifier = Modifier.fillMaxWidth()
                            )
                            SubmitButton(enabled = !uiState.isAnswered && answerText.isNotBlank()) {
                                viewModel.submitAnswer(answerText)
                            }
                        }
                        is Question.ClozeTyping -> {
                            val isDictation = question.prompt.contains("Wie schreibt man", ignoreCase = true)
                            if (isDictation) {
                                VerbDictationDisplay(
                                    instruction = "Höre zu, dann schreibe",
                                    value = answerText,
                                    onValueChange = { answerText = it },
                                    onEnterPressed = {
                                        if (!uiState.isAnswered && answerText.isNotBlank()) viewModel.submitAnswer(answerText)
                                    },
                                    enabled = !uiState.isAnswered,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                AnswerInput(
                                    value = answerText,
                                    onValueChange = { answerText = it },
                                    onEnterPressed = {
                                        if (!uiState.isAnswered && answerText.isNotBlank()) viewModel.submitAnswer(answerText)
                                    },
                                    enabled = !uiState.isAnswered,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            SubmitButton(enabled = !uiState.isAnswered && answerText.isNotBlank()) {
                                viewModel.submitAnswer(answerText)
                            }
                        }
                        else -> {
                            AnswerInput(
                                value = answerText,
                                onValueChange = { answerText = it },
                                onEnterPressed = {
                                    if (!uiState.isAnswered && answerText.isNotBlank()) viewModel.submitAnswer(answerText)
                                },
                                enabled = !uiState.isAnswered,
                                modifier = Modifier.fillMaxWidth()
                            )
                            SubmitButton(enabled = !uiState.isAnswered && answerText.isNotBlank()) {
                                viewModel.submitAnswer(answerText)
                            }
                        }
                    }

                    // Feedback text with entrance animation
                    AnimatedVisibility(
                        visible = uiState.isAnswered,
                        enter = fadeIn(tween(200)) + scaleIn(tween(200), initialScale = 0.7f),
                        exit = fadeOut(tween(100))
                    ) {
                        val feedbackText = when (uiState.isCorrect) {
                            true -> "Richtig! ✓"
                            false -> "Falsch. Die richtige Antwort ist: ${uiState.currentQuestion!!.correctAnswer}"
                            null -> ""
                        }
                        val feedbackColor = when (uiState.isCorrect) {
                            true -> MaterialTheme.colorScheme.secondary
                            false -> MaterialTheme.colorScheme.error
                            null -> MaterialTheme.colorScheme.onSurface
                        }
                        Text(
                            text = feedbackText,
                            style = MaterialTheme.typography.headlineSmall,
                            color = feedbackColor,
                            textAlign = TextAlign.Center
                        )
                    }

                    // "Nächste Frage" button
                    if (uiState.isAnswered) {
                        Button(
                            onClick = {
                                if (!uiState.isSessionComplete) {
                                    answerText = ""
                                    viewModel.loadNextQuestion()
                                }
                            },
                            enabled = !uiState.isSessionComplete,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                        ) {
                            Text(
                                text = "Nächste Frage",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubmitButton(enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        Text(text = "Antwort senden", style = MaterialTheme.typography.labelLarge)
    }
}

