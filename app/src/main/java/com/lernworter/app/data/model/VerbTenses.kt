package com.lernworter.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PraesensForms(
    val ich: String,
    val du: String,
    @SerialName("er_sie_es")
    val er_sie_es: String,
    val wir: String,
    val ihr: String,
    @SerialName("sie_Sie")
    val sie_Sie: String
)

@Serializable
data class VerbTenses(
    val praesens: PraesensForms? = null,
    @SerialName("praeteritum_ich")
    val praeteritum_ich: String? = null,
    @SerialName("futur_I_ich")
    val futur_I_ich: String? = null,
    @SerialName("partizip_II")
    val partizip_II: String? = null,
    @SerialName("auxiliaryVerb")
    val auxiliaryVerb: String? = null // "habe" or "bin" for Perfekt tense, defaults to "habe"
)


