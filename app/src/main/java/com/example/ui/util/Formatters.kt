package com.example.ui.util

import com.example.data.model.CurrencyOption
import com.example.data.model.MonthYear
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {

    fun formatCurrency(
        amount: Double,
        currency: CurrencyOption,
        showDecimalsIfNeeded: Boolean = false,
        signed: Boolean = false
    ): String {
        val locale = Locale.forLanguageTag(currency.languageTag)
        val nf = NumberFormat.getCurrencyInstance(locale)
        nf.currency = try {
            java.util.Currency.getInstance(currency.code)
        } catch (_: Exception) {
            java.util.Currency.getInstance("INR")
        }
        val absAmount = abs(amount)
        val hasFraction = abs(absAmount - absAmount.toLong()) > 0.005
        val digits = when {
            currency.maxFractionDigits == 0 -> 0
            showDecimalsIfNeeded && hasFraction -> currency.maxFractionDigits
            hasFraction -> currency.maxFractionDigits
            else -> 0
        }
        nf.maximumFractionDigits = digits
        nf.minimumFractionDigits = if (digits > 0 && hasFraction) 2 else 0

        val formatted = nf.format(absAmount)
        return when {
            amount < -0.001 -> "-$formatted"
            signed && amount > 0.001 -> "+$formatted"
            else -> formatted
        }
    }

    fun formatCompactCurrency(amount: Double, currency: CurrencyOption): String {
        val absVal = abs(amount)
        val sign = if (amount < 0) "-" else ""
        return if (currency == CurrencyOption.INR) {
            when {
                absVal >= 100_000 -> String.format(Locale.US, "%s%s%.1fL", sign, currency.symbol, absVal / 100_000.0)
                absVal >= 1_000 -> String.format(Locale.US, "%s%s%.0fk", sign, currency.symbol, absVal / 1_000.0)
                else -> formatCurrency(amount, currency)
            }
        } else {
            when {
                absVal >= 1_000_000 -> String.format(Locale.US, "%s%s%.1fM", sign, currency.symbol, absVal / 1_000_000.0)
                absVal >= 1_000 -> String.format(Locale.US, "%s%s%.0fk", sign, currency.symbol, absVal / 1_000.0)
                else -> formatCurrency(amount, currency)
            }
        }
    }

    fun todayIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun formatMonthYear(monthYear: MonthYear): String {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.YEAR, monthYear.year)
        cal.set(Calendar.MONTH, monthYear.month - 1)
        return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
    }

    fun formatShortMonth(monthYear: MonthYear): String {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.YEAR, monthYear.year)
        cal.set(Calendar.MONTH, monthYear.month - 1)
        return SimpleDateFormat("MMM", Locale.getDefault()).format(cal.time)
    }

    fun formatDateLabel(dateIso: String): String {
        val sdfIso = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsed = try {
            sdfIso.parse(dateIso)
        } catch (_: Exception) {
            null
        } ?: return dateIso

        val todayCal = Calendar.getInstance()
        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val targetCal = Calendar.getInstance().apply { time = parsed }

        val sameDay: (Calendar, Calendar) -> Boolean = { a, b ->
            a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
                a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
        }

        return when {
            sameDay(targetCal, todayCal) -> "Today"
            sameDay(targetCal, yesterdayCal) -> "Yesterday"
            else -> SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(parsed)
        }
    }

    fun formatShortDate(dateIso: String): String {
        val sdfIso = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsed = try {
            sdfIso.parse(dateIso)
        } catch (_: Exception) {
            null
        } ?: return dateIso
        return SimpleDateFormat("d MMM", Locale.getDefault()).format(parsed)
    }

    fun isoToMillis(dateIso: String): Long {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return try {
            val date = sdf.parse(dateIso)
            date?.time ?: System.currentTimeMillis()
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
    }

    fun millisToIso(millis: Long): String {
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        cal.timeInMillis = millis
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun isoToUtcMillis(dateIso: String): Long {
        val parts = dateIso.split("-")
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        cal.clear()
        if (parts.size == 3) {
            cal.set(
                parts[0].toIntOrNull() ?: 2026,
                (parts[1].toIntOrNull() ?: 1) - 1,
                parts[2].toIntOrNull() ?: 1
            )
        } else {
            cal.timeInMillis = System.currentTimeMillis()
        }
        return cal.timeInMillis
    }
}
