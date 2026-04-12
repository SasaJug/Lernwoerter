package com.lernworter.app.ui.stats

import androidx.lifecycle.ViewModel
import com.lernworter.app.domain.repetition.SessionRecord
import com.lernworter.app.domain.repetition.SessionHistoryStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.InternalSerializationApi

@OptIn(InternalSerializationApi::class)
class StatsViewModel(
    private val sessionHistoryStore: SessionHistoryStore
) : ViewModel() {

    private val _sessions = MutableStateFlow<List<SessionRecord>>(emptyList())
    val sessions: StateFlow<List<SessionRecord>> = _sessions.asStateFlow()

    init {
        _sessions.value = sessionHistoryStore.loadSessions()
    }
}
