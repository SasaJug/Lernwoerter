package com.lernworter.app.domain.repetition

import android.content.Context
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import androidx.core.content.edit

class SessionHistoryStore(context: Context) {

    private val prefs = context.getSharedPreferences("session_history", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    @OptIn(InternalSerializationApi::class)
    fun saveSession(record: SessionRecord) {
        val sessions = loadSessions().toMutableList()
        sessions.add(0, record)
        if (sessions.size > 100) sessions.subList(100, sessions.size).clear()
        prefs.edit { putString("sessions", json.encodeToString(sessions)) }
    }

    @OptIn(InternalSerializationApi::class)
    fun loadSessions(): List<SessionRecord> {
        val jsonString = prefs.getString("sessions", null) ?: return emptyList()
        return try {
            json.decodeFromString<List<SessionRecord>>(jsonString)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
