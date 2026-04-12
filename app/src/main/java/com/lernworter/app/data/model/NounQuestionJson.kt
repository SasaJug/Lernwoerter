package com.lernworter.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class NounQuestionJson(
    val word_id: String,
    val type: String, // "select", "fill_blank", "dictation"
    val sentence_display: String? = null,
    val correct_answer: String
)

@Serializable
data class NounQuestionList(
    val quiz: List<NounQuestionJson>
)


