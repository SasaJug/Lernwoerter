package com.lernworter.app.data.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

@Serializable(with = CategorySerializer::class)
enum class Category {
    NOUN,
    VERB,
    SONSTIGES;
    
    companion object {
        fun fromString(value: String): Category {
            return when (value.uppercase()) {
                "NOUN", "NOMEN" -> NOUN
                "VERB", "VERBEN" -> VERB
                else -> SONSTIGES // Map ADVERB, ADJEKTIV, PRÄPOSITION, KONJUNKTION, etc. to SONSTIGES
            }
        }
    }
}

object CategorySerializer : KSerializer<Category> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("Category", PrimitiveKind.STRING)
    
    override fun serialize(encoder: Encoder, value: Category) {
        encoder.encodeString(value.name)
    }
    
    override fun deserialize(decoder: Decoder): Category {
        val value = decoder.decodeString()
        return Category.fromString(value)
    }
}

