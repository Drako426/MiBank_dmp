package com.example.mibank.core.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Convierte un valor de pesos colombianos (Long) en un texto formateado con puntos.
 * Ejemplo: 1250000 -> "$ 1.250.000"
 */
fun Long.toCOP(): String {
    val symbols = DecimalFormatSymbols(Locale("es", "CO")).apply {
        groupingSeparator = '.'
    }
    val formatter = DecimalFormat("#,###", symbols)
    return "$ ${formatter.format(this)}"
}

/**
 * Formatea un texto numérico agregando separadores de miles con puntos mientras se escribe.
 * Ejemplo: "10000" -> "10.000", "1000000" -> "1.000.000"
 */
fun formatNumberWithDots(rawInput: String): String {
    val clean = rawInput.filter { it.isDigit() }.take(12)
    if (clean.isEmpty()) return ""
    val number = clean.toLongOrNull() ?: return ""
    val symbols = DecimalFormatSymbols(Locale("es", "CO")).apply {
        groupingSeparator = '.'
    }
    val formatter = DecimalFormat("#,###", symbols)
    return formatter.format(number)
}

/**
 * VisualTransformation para mostrar separadores de miles con puntos en Compose
 * sin alterar la posición del cursor mientras el usuario escribe.
 */
class ThousandsSeparatorVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val originalText = text.text
        if (originalText.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val formattedText = formatNumberWithDots(originalText)

        val origToTrans = IntArray(originalText.length + 1)
        val transToOrig = IntArray(formattedText.length + 1)

        var currentOrig = 0
        for (fIndex in 0 until formattedText.length) {
            transToOrig[fIndex] = currentOrig
            if (formattedText[fIndex].isDigit()) {
                origToTrans[currentOrig] = fIndex
                currentOrig++
            }
        }
        transToOrig[formattedText.length] = originalText.length
        origToTrans[originalText.length] = formattedText.length

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, originalText.length)
                return origToTrans[clamped]
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, formattedText.length)
                return transToOrig[clamped]
            }
        }

        return TransformedText(AnnotatedString(formattedText), offsetMapping)
    }
}

/**
 * Valida si un número telefónico en Colombia es válido (10 dígitos arrancando por 3).
 */
fun validarCelular(phone: String): Boolean {
    return phone.length == 10 && phone.startsWith("3") && phone.all { it.isDigit() }
}

/**
 * Convierte milisegundos en un formato de fecha legible.
 */
fun formatDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM, yyyy - hh:mm a", Locale("es", "CO"))
    return sdf.format(Date(millis))
}
