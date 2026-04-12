package com.lernworter.app.domain.repetition

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@InternalSerializationApi @Serializable
data class WordProgress(
    val wordId: String,
    val lastSeen: Long = 0,
    val showCount: Int = 0,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0
)






