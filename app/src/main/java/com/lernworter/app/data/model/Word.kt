package com.lernworter.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Word(
    val id: String,
    val word: String,
    val category: Category,
    val article: String? = null, // "der", "die", "das" for nouns
    val plural: String? = null, // for nouns
    val tenses: VerbTenses? = null, // for verbs
    val usage: String? = null // for sonstiges
)






