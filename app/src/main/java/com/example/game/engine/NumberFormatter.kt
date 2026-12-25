package com.example.game.engine

import java.util.Locale
import kotlin.math.abs

object NumberFormatter {
    private val suffixes = listOf("", "K", "M", "B", "T", "Qa", "Qi", "Sx", "Sp", "Oc")

    fun formatMoney(value: Double, includeSymbol: Boolean = true): String {
        val prefix = if (includeSymbol) "$" else ""
        if (!value.isFinite()) return "${prefix}0"
        val neg = if (value < 0) "-" else ""
        var num = abs(value)
        if (num < 1000.0) {
            return if (num >= 100.0 || num == 0.0 || num == num.toLong().toDouble()) {
                "$neg$prefix${num.toLong()}"
            } else {
                "$neg$prefix${String.format(Locale.US, "%.1f", num)}"
            }
        }
        var tier = 0
        while (num >= 1000.0 && tier < suffixes.lastIndex) {
            num /= 1000.0
            tier++
        }
        val formatted = when {
            num >= 100.0 -> String.format(Locale.US, "%.0f", num)
            num >= 10.0 -> String.format(Locale.US, "%.1f", num).let { if ('.' in it) it.trimEnd('0').trimEnd('.') else it }
            else -> String.format(Locale.US, "%.2f", num).let { if ('.' in it) it.trimEnd('0').trimEnd('.') else it }
        }
        return "$neg$prefix$formatted${suffixes[tier]}"
    }

    fun formatCompactCount(value: Double): String = formatMoney(value, includeSymbol = false)

    fun formatDuration(totalSeconds: Long): String {
        val s = totalSeconds.coerceAtLeast(0L)
        val hours = s / 3600L
        val mins = (s % 3600L) / 60L
        val secs = s % 60L
        return when {
            hours > 0L -> String.format(Locale.US, "%dh %02dm", hours, mins)
            else -> String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }
}
