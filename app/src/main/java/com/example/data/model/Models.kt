package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.BakeryDining
import androidx.compose.material.icons.outlined.BeachAccess
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Chair
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.ChildFriendly
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material.icons.outlined.LaptopMac
import androidx.compose.material.icons.outlined.LocalBar
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.LocalGroceryStore
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.LocalPharmacy
import androidx.compose.material.icons.outlined.LocalPizza
import androidx.compose.material.icons.outlined.LocalTaxi
import androidx.compose.material.icons.outlined.Luggage
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Train
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Wifi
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

enum class IconGroup(val label: String) {
    ALL("All"),
    FOOD("Food"),
    TRAVEL("Travel"),
    HOME("Home"),
    LIFE("Life"),
    FINANCE("Finance"),
    FUN("Fun")
}

enum class CategoryIcon(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val group: IconGroup
) {
    // Food & Dining
    RESTAURANT("restaurant", "Dining", Icons.Outlined.Restaurant, IconGroup.FOOD),
    COFFEE("coffee", "Coffee", Icons.Outlined.Coffee, IconGroup.FOOD),
    GROCERIES("groceries", "Groceries", Icons.Outlined.LocalGroceryStore, IconGroup.FOOD),
    CART("cart", "Market", Icons.Outlined.ShoppingCart, IconGroup.FOOD),
    FASTFOOD("fastfood", "Snacks", Icons.Outlined.Fastfood, IconGroup.FOOD),
    PIZZA("pizza", "Pizza", Icons.Outlined.LocalPizza, IconGroup.FOOD),
    BAKERY("bakery", "Bakery", Icons.Outlined.BakeryDining, IconGroup.FOOD),
    DRINKS("drinks", "Drinks", Icons.Outlined.LocalBar, IconGroup.FOOD),

    // Transport & Travel
    TRANSPORT("transport", "Transit", Icons.Outlined.DirectionsBus, IconGroup.TRAVEL),
    CAR("car", "Car", Icons.Outlined.DirectionsCar, IconGroup.TRAVEL),
    FUEL("fuel", "Fuel", Icons.Outlined.LocalGasStation, IconGroup.TRAVEL),
    BIKE("bike", "Bike", Icons.Outlined.TwoWheeler, IconGroup.TRAVEL),
    TAXI("taxi", "Cab", Icons.Outlined.LocalTaxi, IconGroup.TRAVEL),
    TRAIN("train", "Train", Icons.Outlined.Train, IconGroup.TRAVEL),
    TRAVEL("travel", "Flight", Icons.Outlined.Flight, IconGroup.TRAVEL),
    HOTEL("hotel", "Stay", Icons.Outlined.Hotel, IconGroup.TRAVEL),
    LUGGAGE("luggage", "Trip", Icons.Outlined.Luggage, IconGroup.TRAVEL),
    BEACH("beach", "Holiday", Icons.Outlined.BeachAccess, IconGroup.TRAVEL),

    // Home, Bills & Utilities
    RENT("rent", "Home", Icons.Outlined.Home, IconGroup.HOME),
    BILLS("bills", "Bills", Icons.Outlined.ReceiptLong, IconGroup.HOME),
    ELECTRICITY("electricity", "Power", Icons.Outlined.Bolt, IconGroup.HOME),
    WATER("water", "Water", Icons.Outlined.WaterDrop, IconGroup.HOME),
    WIFI("wifi", "Internet", Icons.Outlined.Wifi, IconGroup.HOME),
    PHONE("phone", "Phone", Icons.Outlined.Smartphone, IconGroup.HOME),
    FURNITURE("furniture", "Decor", Icons.Outlined.Chair, IconGroup.HOME),
    REPAIR("repair", "Repair", Icons.Outlined.Build, IconGroup.HOME),
    CLEANING("cleaning", "Home care", Icons.Outlined.CleaningServices, IconGroup.HOME),
    SUBSCRIPTIONS("subscriptions", "Recurring", Icons.Outlined.Autorenew, IconGroup.HOME),

    // Lifestyle, Shopping & Health
    SHOPPING("shopping", "Shopping", Icons.Outlined.ShoppingBag, IconGroup.LIFE),
    CLOTHING("clothing", "Apparel", Icons.Outlined.Checkroom, IconGroup.LIFE),
    HEALTH("health", "Health", Icons.Outlined.LocalHospital, IconGroup.LIFE),
    PHARMACY("pharmacy", "Medicine", Icons.Outlined.LocalPharmacy, IconGroup.LIFE),
    FITNESS("fitness", "Fitness", Icons.Outlined.FitnessCenter, IconGroup.LIFE),
    WELLNESS("wellness", "Spa", Icons.Outlined.Spa, IconGroup.LIFE),
    YOGA("yoga", "Mindful", Icons.Outlined.SelfImprovement, IconGroup.LIFE),
    GROOMING("grooming", "Style", Icons.Outlined.ContentCut, IconGroup.LIFE),
    EDUCATION("education", "Education", Icons.Outlined.School, IconGroup.LIFE),
    BOOKS("books", "Books", Icons.Outlined.AutoStories, IconGroup.LIFE),
    FAMILY("family", "Family", Icons.Outlined.ChildFriendly, IconGroup.LIFE),
    PETS("pets", "Pets", Icons.Outlined.Pets, IconGroup.LIFE),
    CHARITY("charity", "Charity", Icons.Outlined.VolunteerActivism, IconGroup.LIFE),

    // Work & Finance
    SALARY("salary", "Wallet", Icons.Outlined.AccountBalanceWallet, IconGroup.FINANCE),
    WORK("work", "Work", Icons.Outlined.WorkOutline, IconGroup.FINANCE),
    BANK("bank", "Bank", Icons.Outlined.AccountBalance, IconGroup.FINANCE),
    CARD("card", "Card", Icons.Outlined.CreditCard, IconGroup.FINANCE),
    CASH("cash", "Cash", Icons.Outlined.Payments, IconGroup.FINANCE),
    INVEST("invest", "Invest", Icons.AutoMirrored.Outlined.TrendingUp, IconGroup.FINANCE),
    SAVINGS("savings", "Savings", Icons.Outlined.Savings, IconGroup.FINANCE),
    TECH("tech", "Tech", Icons.Outlined.LaptopMac, IconGroup.FINANCE),
    DEVICES("devices", "Gadgets", Icons.Outlined.Devices, IconGroup.FINANCE),

    // Fun, Media & Hobbies
    ENTERTAINMENT("entertainment", "Cinema", Icons.Outlined.Movie, IconGroup.FUN),
    TV("tv", "Streaming", Icons.Outlined.Tv, IconGroup.FUN),
    MUSIC("music", "Music", Icons.Outlined.MusicNote, IconGroup.FUN),
    GAMING("gaming", "Gaming", Icons.Outlined.SportsEsports, IconGroup.FUN),
    CAMERA("camera", "Photo", Icons.Outlined.CameraAlt, IconGroup.FUN),
    ART("art", "Art", Icons.Outlined.Palette, IconGroup.FUN),
    NATURE("nature", "Outdoors", Icons.Outlined.Park, IconGroup.FUN),
    CELEBRATION("celebration", "Party", Icons.Outlined.Celebration, IconGroup.FUN),
    GIFT("gift", "Gift", Icons.Outlined.CardGiftcard, IconGroup.FUN),
    STAR("star", "Favorite", Icons.Outlined.StarOutline, IconGroup.FUN),
    OTHER("other", "Other", Icons.Outlined.Category, IconGroup.FUN);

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
