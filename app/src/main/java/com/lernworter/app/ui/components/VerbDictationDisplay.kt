package com.lernworter.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun VerbDictationDisplay(
    instruction: String,
    value: String,
    onValueChange: (String) -> Unit,
    onEnterPressed: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Display instruction (no text preview of the sentence)
        Text(
            text = "Höre zu und schreibe dann",
            style = TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            ),
            modifier = Modifier.padding(vertical = 16.dp)
        )
        
        // Display text input for user to type what they hear
        AnswerInput(
            value = value,
            onValueChange = onValueChange,
            onEnterPressed = onEnterPressed,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

