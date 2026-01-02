package com.nexgo.wayapos.presentation.cardtransaction.section.amounttextfield

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

class CurrencyVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val originalText = text.text
        val formatted = formatCurrency(originalText)

        return TransformedText(
            text = AnnotatedString(formatted),
            offsetMapping = CurrencyOffsetMapping(originalText, formatted)
        )
    }

    private fun formatCurrency(input: String): String {
        if (input.isEmpty()) return ""

        // If input is just a dot, return "0.00"
        if (input == ".") {
            return "0.00"
        }

        // Split into integer and decimal parts
        val parts = input.split(".")
        val integerPart = parts[0].ifEmpty { "0" }

        // Format integer part with commas
        val formattedInteger = integerPart.reversed()
            .chunked(3)
            .joinToString(",")
            .reversed()

        // Handle decimal part
        return if (parts.size > 1) {
            val decimalPart = parts[1].take(2).padEnd(2, '0')
            "$formattedInteger.$decimalPart"
        } else {
            formattedInteger
        }
    }
}

class CurrencyOffsetMapping(
    private val original: String,
    private val formatted: String
) : OffsetMapping {

    override fun originalToTransformed(offset: Int): Int {
        if (original.isEmpty() || offset == 0) return 0

        val clampedOffset = offset.coerceIn(0, original.length)

        var originalIndex = 0
        var transformedIndex = 0

        while (originalIndex < clampedOffset && transformedIndex < formatted.length) {
            if (formatted[transformedIndex] == ',') {
                transformedIndex++
            } else {
                originalIndex++
                transformedIndex++
            }
        }

        return transformedIndex.coerceIn(0, formatted.length)
    }

    override fun transformedToOriginal(offset: Int): Int {
        if (formatted.isEmpty() || offset == 0) return 0

        val clampedOffset = offset.coerceIn(0, formatted.length)

        var originalIndex = 0
        var transformedIndex = 0

        while (transformedIndex < clampedOffset && transformedIndex < formatted.length) {
            if (formatted[transformedIndex] == ',') {
                transformedIndex++
            } else {
                originalIndex++
                transformedIndex++
            }
        }

        return originalIndex.coerceIn(0, original.length)
    }
}

@Composable
fun rememberCurrencyVisualTransformation(currency: String): VisualTransformation {
    val inspectionMode = LocalInspectionMode.current
    return remember(currency) {
        if (inspectionMode) {
            VisualTransformation.None
        } else {
            CurrencyVisualTransformation()
        }
    }
}