package com.lernworter.app.ui.quiz

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lernworter.app.domain.question.Question
import com.lernworter.app.ui.components.BlankHighlightText

@Composable
fun QuestionCard(
    question: Question,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            when (question) {
                is Question.VerbSelect,
                is Question.VerbFillBlank,
                is Question.VerbDictation -> {
                    // Verb task format: Header (Infinitiv), Sub-header (Tense), Footer (Instruction)
                    val infinitiv = when (question) {
                        is Question.VerbSelect -> question.infinitiv
                        is Question.VerbFillBlank -> question.infinitiv
                        is Question.VerbDictation -> question.infinitiv
                        else -> ""
                    }
                    val tenseDisplay = when (question) {
                        is Question.VerbSelect -> question.tenseDisplay
                        is Question.VerbFillBlank -> question.tenseDisplay
                        is Question.VerbDictation -> question.tenseDisplay
                        else -> ""
                    }
                    val instruction = when (question) {
                        is Question.VerbSelect -> "Choose the correct form"
                        is Question.VerbFillBlank -> "Write only the missing word (marked above)"
                        is Question.VerbDictation -> "Listen, and then write"
                        else -> ""
                    }
                    
                    // Header: Infinitiv
                    Text(
                        text = infinitiv,
                        style = androidx.compose.material3.MaterialTheme.typography.headlineLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    // Sub-header: Tense
                    Text(
                        text = tenseDisplay,
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                    
                    // Footer: Instruction
                    Text(
                        text = instruction,
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                    )
                }
                is Question.ClozeTyping -> {
                    // Check if this is a dictation task
                    val isDictation = question.prompt.contains("Wie schreibt man", ignoreCase = true)
                    if (isDictation) {
                        // Dictation format: show instruction only
                        Text(
                            text = "Höre zu, dann schreibe",
                            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        // Regular format: show prompt with blank highlighted
                        BlankHighlightText(
                            text = question.prompt,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                is Question.NounSelect,
                is Question.NounFillBlank -> {
                    // Show the sentence with blank highlighted (only the missing word is to be filled)
                    val sentenceDisplay = when (question) {
                        is Question.NounSelect -> question.sentenceDisplay
                        is Question.NounFillBlank -> question.sentenceDisplay
                        else -> question.prompt
                    }
                    BlankHighlightText(
                        text = sentenceDisplay,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Nur das markierte Wort",
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }
                is Question.NounDictation -> {
                    // Dictation format: show instruction
                    Text(
                        text = question.prompt,
                        style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                else -> {
                    // Default format for other question types (with blank highlighted if present)
                    BlankHighlightText(
                        text = question.prompt,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}




