package com.self.moneybook

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

fun parseMoneyToCents(text: String): Long {
    val normalized = text.trim().replace(",", "")
    if (normalized.isBlank()) return 0
    return runCatching {
        BigDecimal(normalized)
            .multiply(BigDecimal(100))
            .setScale(0, RoundingMode.HALF_UP)
            .toLong()
    }.getOrDefault(0)
}

fun formatMoney(cents: Long): String {
    val sign = if (cents < 0) "-" else ""
    val value = abs(cents)
    return "$sign¥${value / 100}.${(value % 100).toString().padStart(2, '0')}"
}

fun formatCompactMoney(cents: Long): String {
    val yuan = cents / 100.0
    return when {
        yuan >= 10_000 -> "¥${"%.1f".format(yuan / 10_000)}万"
        cents % 100 == 0L -> "¥${cents / 100}"
        else -> formatMoney(cents)
    }
}

fun formatInputMoney(cents: Long): String {
    if (cents == 0L) return ""
    val value = abs(cents)
    return "${value / 100}.${(value % 100).toString().padStart(2, '0')}"
}
