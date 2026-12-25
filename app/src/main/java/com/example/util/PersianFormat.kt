package com.example.util

import java.util.Locale
import kotlin.math.roundToInt

fun String.toPersianDigits(): String {
    val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    val builder = StringBuilder(length)
    for (ch in this) {
        if (ch in '0'..'9') {
            builder.append(persianDigits[ch - '0'])
        } else {
            builder.append(ch)
        }
    }
    return builder.toString()
}

fun Int.toFa(): String = this.toString().toPersianDigits()

fun Float.toFa(decimals: Int = 1): String {
    val pattern = "%.${decimals}f"
    return String.format(Locale.US, pattern, this).toPersianDigits()
}

fun Double.toFa(decimals: Int = 2): String {
    val pattern = "%.${decimals}f"
    return String.format(Locale.US, pattern, this).toPersianDigits()
}

fun formatPercentFa(value: Float): String {
    val clamped = (value * 100f).roundToInt().coerceIn(0, 100)
    return "${clamped.toFa()}٪"
}
