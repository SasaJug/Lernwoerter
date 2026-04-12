package com.lernworter.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lernworter.app.data.repository.NounQuestionRepository
import com.lernworter.app.data.repository.WordRepository
import com.lernworter.app.domain.generator.DistractorGenerator
import com.lernworter.app.domain.generator.QuestionGenerator
import com.lernworter.app.domain.repetition.SessionHistoryStore
import com.lernworter.app.domain.repetition.SpacedRepetitionTracker
import com.lernworter.app.ui.quiz.QuizScreen
import com.lernworter.app.ui.quiz.QuizViewModel
import com.lernworter.app.ui.stats.StatsScreen
import com.lernworter.app.ui.stats.StatsViewModel
import com.lernworter.app.ui.theme.LernworterTheme
import com.lernworter.app.ui.tts.TtsManager

class MainActivity : ComponentActivity() {

    private lateinit var ttsManager: TtsManager
    private lateinit var wordRepository: WordRepository
    private lateinit var nounQuestionRepository: NounQuestionRepository
    private lateinit var questionGenerator: QuestionGenerator
    private lateinit var repetitionTracker: SpacedRepetitionTracker
    private lateinit var sessionHistoryStore: SessionHistoryStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ttsManager = TtsManager(this)
        wordRepository = WordRepository(this)
        nounQuestionRepository = NounQuestionRepository(this)
        val distractorGenerator = DistractorGenerator(wordRepository)
        questionGenerator = QuestionGenerator(distractorGenerator, nounQuestionRepository)
        repetitionTracker = SpacedRepetitionTracker(this)
        sessionHistoryStore = SessionHistoryStore(this)

        ttsManager.initialize { }

        setContent {
            LernworterTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var showStats by remember { mutableStateOf(false) }

                    if (showStats) {
                        StatsScreen(
                            viewModel = viewModel(
                                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                                    @Suppress("UNCHECKED_CAST")
                                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                                        return StatsViewModel(sessionHistoryStore) as T
                                    }
                                }
                            ),
                            onBack = { showStats = false }
                        )
                    } else {
                        QuizScreen(
                            viewModel = viewModel(
                                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                                    @Suppress("UNCHECKED_CAST")
                                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                                        return QuizViewModel(
                                            wordRepository,
                                            questionGenerator,
                                            repetitionTracker,
                                            ttsManager,
                                            sessionHistoryStore
                                        ) as T
                                    }
                                }
                            ),
                            onViewStats = { showStats = true }
                        )
                    }
                }
            }
        }
    }
}
