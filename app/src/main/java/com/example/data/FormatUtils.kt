package com.example.data

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.round

data class YearMonthKey(val year: Int, val monthZeroBased: Int) {
    fun next(): YearMonthKey {
        return if (monthZeroBased == 11) YearMonthKey(year + 1, 0)
        else YearMonthKey(year, monthZeroBased + 1)
    }

    fun previous(): YearMonthKey {
        return if (monthZeroBased == 0) YearMonthKey(year - 1, 11)
        else YearMonthKey(year, monthZeroBased - 1)
    }

    fun startMillis(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun endMillis(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
    }

    fun toArabicLabel(): String {
        val monthNames = listOf(
            "يناير",
            "فبراير",
            "مارس",
            "أبريل",
            "مايو",
            "يونيو",
            "يوليو",
            "أغسطس",
            "سبتمبر",
            "أكتوبر",
            "نوفمبر",
            "ديسمبر",
        )
        val name = monthNames.getOrElse(monthZeroBased) { "" }
        return "$name $year"
    }

    companion object {
        fun current(): YearMonthKey {
            val cal = Calendar.getInstance()
            return YearMonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
        }

        fun fromMillis(millis: Long): YearMonthKey {
            val cal = Calendar.getInstance().apply { timeInMillis = millis }
            return YearMonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
        }
    }
}

object FormatUtils {
    private val decimalSymbols = DecimalFormatSymbols(Locale.US)
    private val amountFormatter = DecimalFormat("#,##0.##", decimalSymbols)
    private val wholeAmountFormatter = DecimalFormat("#,##0", decimalSymbols)
    private val qtyFormatter = DecimalFormat("#,##0.##", decimalSymbols)

    fun formatMoney(value: Double): String = amountFormatter.format(value)

    fun formatWholeMoney(value: Double): String {
        val rounded = round(value).toLong()
        return wholeAmountFormatter.format(if (rounded == 0L) 0L else rounded)
    }

    fun formatKg(value: Double): String = "${qtyFormatter.format(value)} كغ"

    fun formatQuantity(value: Double): String = qtyFormatter.format(value)

    fun formatDate(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.US)
        return sdf.format(Date(millis))
    }

    fun normalizeInputNumber(raw: String): String {
        // Convert Arabic-Indic digits to ASCII and normalize decimal separator
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            when (ch) {
                '٠' -> sb.append('0')
                '١' -> sb.append('1')
                '٢' -> sb.append('2')
                '٣' -> sb.append('3')
                '٤' -> sb.append('4')
                '٥' -> sb.append('5')
                '٦' -> sb.append('6')
                '٧' -> sb.append('7')
                '٨' -> sb.append('8')
                '٩' -> sb.append('9')
                '٫', ',' -> sb.append('.')
                else -> sb.append(ch)
            }
        }
        return sb.toString().trim()
    }

    fun parsePositiveDouble(raw: String): Double? {
        val normalized = normalizeInputNumber(raw)
        val parsed = normalized.toDoubleOrNull() ?: return null
        return if (parsed > 0.0 && parsed.isFinite()) parsed else null
    }

    fun parseNonNegativeDouble(raw: String): Double? {
        val normalized = normalizeInputNumber(raw)
        if (normalized.isEmpty()) return 0.0
        val parsed = normalized.toDoubleOrNull() ?: return null
        return if (parsed >= 0.0 && parsed.isFinite()) parsed else null
    }

    fun formatEditableNumber(value: Double): String {
        return if (value % 1.0 == 0.0) value.toLong().toString()
        else DecimalFormat("0.##", decimalSymbols).format(value)
    }

    fun todayStartMillis(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}
