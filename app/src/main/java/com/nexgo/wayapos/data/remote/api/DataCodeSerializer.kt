package com.nexgo.wayapos.data.remote.api

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonPrimitive

object FlexibleDatacodeSerializer : KSerializer<String> {

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleDatacode", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): String {
        // 1. Get the JsonElement ONCE by casting the Decoder
        val jsonElement = (decoder as JsonDecoder).decodeJsonElement()

        // 2. Check if it is a primitive type (String or Number)
        if (jsonElement !is JsonPrimitive) {
            throw IllegalStateException("Datacode expected to be a String or Number, but found a composite type (Object/Array).")
        }

        val jsonPrimitive = jsonElement.jsonPrimitive

        return when {
            // Case 1: Value is a JSON String (e.g., "100_9")
            jsonPrimitive.isString -> {
                jsonPrimitive.content // Returns the unquoted string content
            }
            // Case 2: Value is a JSON Number (e.g., 1999.91)
            jsonPrimitive.doubleOrNull != null -> {
                // Returns the string representation of the number (e.g., "1999.91")
                jsonPrimitive.content
            }
            // Fallback for null or boolean primitive (which shouldn't happen for a datacode)
            else -> throw IllegalStateException("Datacode was a primitive but not a valid String or Number.")
        }
    }

    override fun serialize(encoder: Encoder, value: String) {
        encoder.encodeString(value)
    }
}