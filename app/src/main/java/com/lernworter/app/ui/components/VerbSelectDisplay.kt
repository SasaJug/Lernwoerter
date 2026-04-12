package com.lernworter.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme
import com.lernworter.app.ui.components.BlankHighlightText

@Composable
fun VerbSelectDisplay(
    prompt: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    isAnswered: Boolean = false,
    correctAnswer: String = "",
    selectedAnswer: String = ""
) {
    // Display the prompt with the blank (e.g. "Du [ ___ ] zu") highlighted
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BlankHighlightText(
            text = prompt,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
    
    // Display MCQ buttons
    McqButtons(
        options = options,
        onOptionSelected = onOptionSelected,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        isAnswered = isAnswered,
        correctAnswer = correctAnswer,
        selectedAnswer = selectedAnswer
    )
}



