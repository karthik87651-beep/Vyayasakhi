package com.example.data.local

import com.example.data.model.MonthYear
import com.example.data.model.TransactionType
import java.util.Calendar
import java.util.Locale

object SampleData {

    val defaultCategories: List<CategoryEntity> = listOf(
        CategoryEntity("food", "Food", "restaurant", "#D97757", isDefault = true),
        CategoryEntity("transport", "Transport", "transport", "#5B8FB9", isDefault = true),
        CategoryEntity("shopping", "Shopping", "shopping", "#B883C4", isDefault = true),
        CategoryEntity("bills", "Bills", "bills", "#C9963B", isDefault = true),
        CategoryEntity("health", "Health", "health", "#4EA68B", isDefault = true),
        CategoryEntity("entertainment", "Entertainment", "entertainment", "#D46A84", isDefault = true),
        CategoryEntity("education", "Education", "education", "#6B7FD7", isDefault = true),
        CategoryEntity("travel", "Travel", "travel", "#3F9AAE", isDefault = true),
        CategoryEntity("rent", "Rent", "rent", "#8D7B68", isDefault = true),
        CategoryEntity("salary", "Salary", "salary", "#1F6F5C", isDefault = true, isIncomeFriendly = true),
        CategoryEntity("other", "Other", "other", "#8492A6", isDefault = true, isIncomeFriendly = true)
    )

    val starterBudgets: List<BudgetEntity> = listOf(
        BudgetEntity("food", 14000.0),
        BudgetEntity("transport", 5000.0),
        BudgetEntity("shopping", 8000.0),
        BudgetEntity("bills", 6500.0),
        BudgetEntity("entertainment", 4000.0),
        BudgetEntity("health", 3500.0)
    )

    fun buildSampleTransactions(): List<TransactionEntity> {
        val current = MonthYear.current()
        val today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        val result = mutableListOf<TransactionEntity>()
        var seq = 1L

        fun add(
            monthOffset: Int,
            day: Int,
            amount: Double,
            type: TransactionType,
            categoryId: String,
            note: String
        ) {
            val ym = current.plusMonths(monthOffset)
            val maxDay = if (monthOffset == 0) today.coerceAtLeast(1) else ym.daysInMonth()
            val safeDay = day.coerceIn(1, maxDay)
            val iso = String.format(Locale.US, "%04d-%02d-%02d", ym.year, ym.month, safeDay)
            result.add(
                TransactionEntity(
                    amount = amount,
                    type = type.name,
                    categoryId = categoryId,
                    dateIso = iso,
                    note = note,
                    isSample = true,
                    createdAt = System.currentTimeMillis() - (seq++ * 60_000L)
                )
            )
        }

        // Current month — rich, realistic INR personal ledger
        add(0, 1, 95000.0, TransactionType.INCOME, "salary", "Monthly salary")
        add(0, 2, 24000.0, TransactionType.EXPENSE, "rent", "Apartment rent")
        add(0, 3, 2150.0, TransactionType.EXPENSE, "bills", "Electricity & fiber internet")
        add(0, 5, 1480.0, TransactionType.EXPENSE, "food", "Weekly organic groceries")
        add(0, 6, 890.0, TransactionType.EXPENSE, "transport", "Metro pass top-up")
        add(0, 8, 3600.0, TransactionType.EXPENSE, "shopping", "Linen shirt & desk lamp")
        add(0, 10, 1250.0, TransactionType.EXPENSE, "food", "Dinner at Indiranagar")
        add(0, 12, 18000.0, TransactionType.INCOME, "other", "Design advisory project")
        add(0, 13, 1950.0, TransactionType.EXPENSE, "health", "Dental checkup & vitamins")
        add(0, 15, 799.0, TransactionType.EXPENSE, "entertainment", "Streaming & music plans")
        add(0, 17, 2400.0, TransactionType.EXPENSE, "education", "System design book set")
        add(0, 18, 2240.0, TransactionType.EXPENSE, "food", "Farmer's market & coffee beans")
        add(0, 20, 3200.0, TransactionType.EXPENSE, "travel", "Weekend train booking")
        add(0, 22, 1420.0, TransactionType.EXPENSE, "transport", "Airport cab & fuel")
        add(0, 24, 3450.0, TransactionType.EXPENSE, "shopping", "Winter knitwear")
        add(0, 25, 2980.0, TransactionType.EXPENSE, "bills", "Mobile & home maintenance")
        add(0, 27, 2850.0, TransactionType.EXPENSE, "food", "Sunday brunch with family")
        add(0, 28, 1650.0, TransactionType.EXPENSE, "entertainment", "Concert tickets")
        add(0, 29, 3150.0, TransactionType.EXPENSE, "food", "Monthly pantry restock")
        add(0, 30, 1180.0, TransactionType.EXPENSE, "food", "Artisanal bakery & espresso")

        // Previous 5 months for the 6-month trend & month-over-month comparisons
        val monthlyTemplates = listOf(
            // offset, salary, freelance, rent, food, transport, shopping, bills, health, entertainment, travel
            listOf(-1, 95000, 12000, 24000, 10800, 3400, 6200, 5100, 2100, 2400, 4800),
            listOf(-2, 92000, 15000, 24000, 11400, 3900, 8900, 4800, 1400, 3100, 7500),
            listOf(-3, 92000, 8000, 24000, 9600, 3100, 4500, 5200, 2900, 1900, 0),
            listOf(-4, 90000, 19500, 23000, 10200, 4200, 7400, 4600, 1200, 2800, 11200),
            listOf(-5, 90000, 6000, 23000, 9100, 2900, 5100, 4900, 1800, 2200, 3400)
        )

        monthlyTemplates.forEach { row ->
            val offset = row[0]
            add(offset, 1, row[1].toDouble(), TransactionType.INCOME, "salary", "Monthly salary")
            add(offset, 14, row[2].toDouble(), TransactionType.INCOME, "other", "Consulting & dividend")
            add(offset, 2, row[3].toDouble(), TransactionType.EXPENSE, "rent", "Apartment rent")
            add(offset, 7, row[4] * 0.45, TransactionType.EXPENSE, "food", "Groceries & produce")
            add(offset, 19, row[4] * 0.55, TransactionType.EXPENSE, "food", "Dining & cafes")
            add(offset, 10, row[5].toDouble(), TransactionType.EXPENSE, "transport", "Commute & fuel")
            if (row[6] > 0) add(offset, 15, row[6].toDouble(), TransactionType.EXPENSE, "shopping", "Home & apparel")
            add(offset, 5, row[7].toDouble(), TransactionType.EXPENSE, "bills", "Utilities & broadband")
            if (row[8] > 0) add(offset, 12, row[8].toDouble(), TransactionType.EXPENSE, "health", "Pharmacy & wellness")
            if (row[9] > 0) add(offset, 22, row[9].toDouble(), TransactionType.EXPENSE, "entertainment", "Cinema & subscriptions")
            if (row[10] > 0) add(offset, 26, row[10].toDouble(), TransactionType.EXPENSE, "travel", "Short getaway")
        }

        return result
    }
}
