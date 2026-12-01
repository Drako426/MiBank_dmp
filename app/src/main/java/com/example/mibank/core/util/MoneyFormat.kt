package com.example.mibank.core.util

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
