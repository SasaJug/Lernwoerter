package com.lernworter.app.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lernworter.app.domain.repetition.SessionRecord
import kotlinx.serialization.InternalSerializationApi
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(InternalSerializationApi::class)
@Composable
fun StatsScreen(
    viewModel: StatsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sessions by viewModel.sessions.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Statistiken",
                style = MaterialTheme.typography.headlineMedium
            )
            Button(onClick = onBack) {
                Text("Zurück")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (sessions.isEmpty()) {
            Text(
                text = "Noch keine Sitzungen — starte dein erstes Quiz!",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 48.dp)
            )
        } else {
            // Summary card
            val totalSessions = sessions.size
            val totalCorrect = sessions.sumOf { it.correctCount }
            val totalQuestions = sessions.sumOf { it.totalQuestions }
            val overallPct = if (totalQuestions > 0) (totalCorrect * 100) / totalQuestions else 0

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Gesamt", style = MaterialTheme.typography.titleMedium)
                    Text("Sitzungen: $totalSessions")
                    Text("Fragen beantwortet: $totalQuestions")
                    Text("Richtig: $totalCorrect ($overallPct%)")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sessions) { record ->
                    SessionCard(record)
                }
            }
        }
    }
}

@OptIn(InternalSerializationApi::class)
@Composable
private fun SessionCard(record: SessionRecord) {
    val dateStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.GERMAN)
        .format(Date(record.timestamp))
    val pct = if (record.totalQuestions > 0) (record.correctCount * 100) / record.totalQuestions else 0

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(dateStr, style = MaterialTheme.typography.labelLarge)
                Text(
                    "${record.correctCount}/${record.totalQuestions} — $pct%",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (pct >= 70) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                )
            }
            Divider()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                if (record.nomenTotal > 0)
                    Text("Nomen ${record.nomenCorrect}/${record.nomenTotal}", style = MaterialTheme.typography.bodySmall)
                if (record.verbenTotal > 0)
                    Text("Verben ${record.verbenCorrect}/${record.verbenTotal}", style = MaterialTheme.typography.bodySmall)
                if (record.sonstigesTotal > 0)
                    Text("Sonstiges ${record.sonstigesCorrect}/${record.sonstigesTotal}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
