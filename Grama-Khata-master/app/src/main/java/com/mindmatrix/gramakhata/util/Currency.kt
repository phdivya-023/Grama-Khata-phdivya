package com.mindmatrix.gramakhata.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

fun Long.formatRupees(): String {
    val rupees = BigDecimal(this).movePointLeft(2)
    val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    return formatter.format(rupees)
}

fun String.toPaiseOrNull(): Long? {
    val normalized = trim().replace(",", "")
    if (normalized.isBlank()) return null
    val amount = normalized.toBigDecimalOrNull() ?: return null
    if (amount <= BigDecimal.ZERO) return null
    return amount.movePointRight(2)
        .setScale(0, RoundingMode.HALF_UP)
        .longValueExact()
}
