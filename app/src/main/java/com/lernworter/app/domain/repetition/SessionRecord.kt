package com.lernworter.app.domain.repetition

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@InternalSerializationApi @Serializable
data class SessionRecord(
    val sessionId: String,
    val timestamp: Long,
    val totalQuestions: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val nomenTotal: Int,
    val nomenCorrect: Int,
    val verbenTotal: Int,
    val verbenCorrect: Int,
    val sonstigesTotal: Int,
    val sonstigesCorrect: Int
)
