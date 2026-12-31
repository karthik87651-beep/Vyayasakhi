package com.example.data.repository

import com.example.data.local.BudgetDao
import com.example.data.local.BudgetEntity
import com.example.data.local.CategoryDao
import com.example.data.local.CategoryEntity
import com.example.data.local.SampleData
import com.example.data.local.TransactionDao
import com.example.data.local.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.preferences.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class VyayaRepository(
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val preferences: PreferencesRepository
) {
    val categories: Flow<List<CategoryEntity>> = categoryDao.observeAll()
    val transactions: Flow<List<TransactionEntity>> = transactionDao.observeAll()
    val budgets: Flow<List<BudgetEntity>> = budgetDao.observeAll()
    val hasSampleData: Flow<Boolean> = transactionDao.observeHasSampleData()

    val currency = preferences.currencyFlow
    val themeMode = preferences.themeModeFlow
    val sampleBannerDismissed = preferences.sampleBannerDismissedFlow

    suspend fun ensureInitialized() {
        if (categoryDao.count() == 0) {
            categoryDao.insertAll(SampleData.defaultCategories)
        }
        if (!preferences.isSeededOnce()) {
            transactionDao.insertAll(SampleData.buildSampleTransactions())
            budgetDao.insertAll(SampleData.starterBudgets)
            preferences.markSeededOnce()
        }
    }

    suspend fun addTransaction(
        amount: Double,
        type: TransactionType,
        categoryId: String,
        dateIso: String,
        note: String
    ) {
        transactionDao.insert(
            TransactionEntity(
                amount = amount,
                type = type.name,
                categoryId = categoryId,
                dateIso = dateIso,
                note = note.trim(),
                isSample = false,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateTransaction(existing: TransactionEntity) {
        transactionDao.update(existing.copy(isSample = false, note = existing.note.trim()))
    }

    suspend fun deleteTransaction(id: Long) {
        transactionDao.deleteById(id)
    }

    suspend fun addCustomCategory(
        name: String,
        iconKey: String,
        colorHex: String,
        isIncomeFriendly: Boolean = false
    ): CategoryEntity {
        val entity = CategoryEntity(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            iconKey = iconKey,
            colorHex = colorHex,
            isDefault = false,
            isIncomeFriendly = isIncomeFriendly
        )
        categoryDao.insert(entity)
        return entity
    }

    suspend fun updateCategory(category: CategoryEntity) {
        categoryDao.insert(category)
    }

    suspend fun deleteCustomCategory(id: String) {
        categoryDao.deleteCustom(id)
        budgetDao.deleteByCategoryId(id)
    }

    suspend fun setBudget(categoryId: String, monthlyLimit: Double) {
        if (monthlyLimit <= 0.0) {
            budgetDao.deleteByCategoryId(categoryId)
        } else {
            budgetDao.upsert(BudgetEntity(categoryId, monthlyLimit))
        }
    }

    suspend fun removeBudget(categoryId: String) {
        budgetDao.deleteByCategoryId(categoryId)
    }

    suspend fun removeSampleData() {
        transactionDao.deleteSampleData()
        preferences.setSampleBannerDismissed(true)
    }

    suspend fun dismissSampleBanner() {
        preferences.setSampleBannerDismissed(true)
    }

    suspend fun clearAllData() {
        transactionDao.deleteAll()
        budgetDao.deleteAll()
        categoryDao.deleteAllCustom()
        categoryDao.insertAll(SampleData.defaultCategories)
        preferences.setSampleBannerDismissed(true)
    }

    suspend fun setCurrency(option: com.example.data.model.CurrencyOption) {
        preferences.setCurrency(option)
    }

    suspend fun setThemeMode(mode: com.example.data.model.ThemeMode) {
        preferences.setThemeMode(mode)
    }

    fun buildCsv(
        transactions: List<TransactionEntity>,
        categoryMap: Map<String, CategoryEntity>,
        currencyCode: String
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Date,Type,Category,Amount,Currency,Note")
        for (tx in transactions) {
            val catName = categoryMap[tx.categoryId]?.name ?: tx.categoryId
            val escapedNote = "\"${tx.note.replace("\"", "\"\"")}\""
            val escapedCat = "\"${catName.replace("\"", "\"\"")}\""
            val amountStr = String.format(java.util.Locale.US, "%.2f", tx.amount)
            sb.appendLine("${tx.dateIso},${tx.type},$escapedCat,$amountStr,$currencyCode,$escapedNote")
        }
        return sb.toString()
    }
}
