package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LaptopMac
import androidx.compose.material.icons.outlined.LocalGroceryStore
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.ui.graphics.vector.ImageVector
import java.util.Calendar
import java.util.Locale

enum class TransactionType {
    EXPENSE, INCOME
}

enum class AppScreen(val label: String) {
    DASHBOARD("Dashboard"),
    TRANSACTIONS("Transactions"),
    BUDGETS("Budgets"),
    INSIGHTS("Insights"),
    SETTINGS("Settings")
}

enum class ThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System")
}

enum class SortOrder(val label: String) {
    NEWEST("Newest first"),
    OLDEST("Oldest first"),
    HIGHEST("Highest amount"),
    LOWEST("Lowest amount")
}

enum class CurrencyOption(
    val code: String,
    val symbol: String,
    val displayName: String,
    val languageTag: String,
    val maxFractionDigits: Int
) {
    INR("INR", "₹", "Indian Rupee", "en-IN", 0),
    USD("USD", "$", "US Dollar", "en-US", 2),
    EUR("EUR", "€", "Euro", "de-DE", 2),
    GBP("GBP", "£", "British Pound", "en-GB", 2),
    JPY("JPY", "¥", "Japanese Yen", "ja-JP", 0),
    AED("AED", "د.إ", "UAE Dirham", "en-AE", 2),
    SGD("SGD", "S$", "Singapore Dollar", "en-SG", 2),
    AUD("AUD", "A$", "Australian Dollar", "en-AU", 2),
    CAD("CAD", "C$", "Canadian Dollar", "en-CA", 2);

    companion object {
        fun fromCode(code: String): CurrencyOption =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: INR
    }
}

enum class CategoryIcon(val key: String, val label: String, val icon: ImageVector) {
    RESTAURANT("restaurant", "Food", Icons.Outlined.Restaurant),
    TRANSPORT("transport", "Transport", Icons.Outlined.DirectionsBus),
    SHOPPING("shopping", "Shopping", Icons.Outlined.ShoppingBag),
    BILLS("bills", "Bills", Icons.Outlined.ReceiptLong),
    HEALTH("health", "Health", Icons.Outlined.LocalHospital),
    ENTERTAINMENT("entertainment", "Media", Icons.Outlined.Movie),
    EDUCATION("education", "Education", Icons.Outlined.School),
    TRAVEL("travel", "Travel", Icons.Outlined.Flight),
    RENT("rent", "Home", Icons.Outlined.Home),
    SALARY("salary", "Wallet", Icons.Outlined.AccountBalanceWallet),
    OTHER("other", "Other", Icons.Outlined.Category),
    COFFEE("coffee", "Coffee", Icons.Outlined.Coffee),
    GROCERIES("groceries", "Groceries", Icons.Outlined.LocalGroceryStore),
    WELLNESS("wellness", "Wellness", Icons.Outlined.Spa),
    BOOKS("books", "Books", Icons.Outlined.AutoStories),
    TECH("tech", "Tech", Icons.Outlined.LaptopMac),
    GAMING("gaming", "Gaming", Icons.Outlined.SportsEsports),
    PETS("pets", "Pets", Icons.Outlined.Pets),
    GIFT("gift", "Gift", Icons.Outlined.CardGiftcard),
    WORK("work", "Work", Icons.Outlined.WorkOutline),
    SAVINGS("savings", "Savings", Icons.Outlined.Savings);

    companion object {
        fun fromKey(key: String): CategoryIcon =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: OTHER
    }
}

data class MonthYear(val year: Int, val month: Int) : Comparable<MonthYear> {
    // month is 1..12
    val prefix: String
        get() = String.format(Locale.US, "%04d-%02d", year, month)

    fun plusMonths(delta: Int): MonthYear {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month - 1)
        cal.add(Calendar.MONTH, delta)
        return MonthYear(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    fun daysInMonth(): Int {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month - 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun elapsedDaysInMonth(): Int {
        val now = current()
        return when {
            this < now -> daysInMonth()
            this == now -> Calendar.getInstance().get(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
            else -> 1
        }
    }

    override fun compareTo(other: MonthYear): Int {
        return if (year != other.year) year.compareTo(other.year) else month.compareTo(other.month)
    }

    companion object {
        fun current(): MonthYear {
            val cal = Calendar.getInstance()
            return MonthYear(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        }

        fun fromDateIso(dateIso: String): MonthYear {
            val parts = dateIso.split("-")
            return if (parts.size >= 2) {
                val y = parts[0].toIntOrNull() ?: current().year
                val m = (parts[1].toIntOrNull() ?: current().month).coerceIn(1, 12)
                MonthYear(y, m)
            } else {
                current()
            }
        }
    }
}
