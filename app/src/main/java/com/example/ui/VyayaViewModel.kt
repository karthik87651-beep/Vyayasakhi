package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BudgetEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.VyayaDatabase
import com.example.data.model.AppScreen
import com.example.data.model.CurrencyOption
import com.example.data.model.MonthYear
import com.example.data.model.SortOrder
import com.example.data.model.ThemeMode
import com.example.data.model.TransactionType
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.VyayaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CategorySpend(
    val category: CategoryEntity,
    val amount: Double,
    val percentage: Float,
    val transactionCount: Int
)

data class MonthlyTrendPoint(
    val monthYear: MonthYear,
    val income: Double,
    val expenses: Double
) {
    val savings: Double get() = income - expenses
}

data class BudgetStatus(
    val category: CategoryEntity,
    val limit: Double,
    val spent: Double
) {
    val progress: Float
        get() = if (limit <= 0.0) 0f else (spent / limit).toFloat().coerceAtLeast(0f)
    val isWarning: Boolean
        get() = limit > 0.0 && progress >= 0.8f && progress < 1.0f
    val isExceeded: Boolean
        get() = limit > 0.0 && progress >= 1.0f
    val remaining: Double
        get() = limit - spent
}

data class VyayaUiState(
    val isLoading: Boolean = true,
    val currentScreen: AppScreen = AppScreen.DASHBOARD,
    val selectedMonth: MonthYear = MonthYear.current(),
    val currency: CurrencyOption = CurrencyOption.INR,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val categories: List<CategoryEntity> = emptyList(),
    val allTransactions: List<TransactionEntity> = emptyList(),
    val budgets: List<BudgetEntity> = emptyList(),
    val hasSampleData: Boolean = false,
    val sampleBannerDismissed: Boolean = false,
    val snackbarMessage: String? = null,
    // Transaction modal state
    val isTransactionModalOpen: Boolean = false,
    val editingTransaction: TransactionEntity? = null,
    // Category modal state
    val isAddCategoryDialogOpen: Boolean = false,
    val editingCategory: CategoryEntity? = null,
    // Transactions filters
    val searchQuery: String = "",
    val filterCategoryId: String? = null,
    val filterType: TransactionType? = null,
    val filterStartDate: String? = null,
    val filterEndDate: String? = null,
    val sortOrder: SortOrder = SortOrder.NEWEST
) {
    val categoryMap: Map<String, CategoryEntity>
        get() = categories.associateBy { it.id }

    val monthTransactions: List<TransactionEntity>
        get() = allTransactions.filter { it.dateIso.startsWith(selectedMonth.prefix) }

    val prevMonth: MonthYear
        get() = selectedMonth.plusMonths(-1)

    val prevMonthTransactions: List<TransactionEntity>
        get() = allTransactions.filter { it.dateIso.startsWith(prevMonth.prefix) }

    val totalBalanceAllTime: Double
        get() = allTransactions.sumOf {
            if (it.type == TransactionType.INCOME.name) it.amount else -it.amount
        }

    val monthIncome: Double
        get() = monthTransactions
            .filter { it.type == TransactionType.INCOME.name }
            .sumOf { it.amount }

    val monthExpenses: Double
        get() = monthTransactions
            .filter { it.type == TransactionType.EXPENSE.name }
            .sumOf { it.amount }

    val monthSavings: Double
        get() = monthIncome - monthExpenses

    val prevMonthIncome: Double
        get() = prevMonthTransactions
            .filter { it.type == TransactionType.INCOME.name }
            .sumOf { it.amount }

    val prevMonthExpenses: Double
        get() = prevMonthTransactions
            .filter { it.type == TransactionType.EXPENSE.name }
            .sumOf { it.amount }

    val expenseByCategory: List<CategorySpend>
        get() {
            val expenseTx = monthTransactions.filter { it.type == TransactionType.EXPENSE.name }
            val total = expenseTx.sumOf { it.amount }
            if (total <= 0.0) return emptyList()
            val catMap = categoryMap
            return expenseTx
                .groupBy { it.categoryId }
                .mapNotNull { (catId, list) ->
                    val cat = catMap[catId] ?: return@mapNotNull null
                    val sum = list.sumOf { it.amount }
                    CategorySpend(
                        category = cat,
                        amount = sum,
                        percentage = (sum / total).toFloat(),
                        transactionCount = list.size
                    )
                }
                .sortedByDescending { it.amount }
        }

    val recentTransactions: List<TransactionEntity>
        get() = monthTransactions.take(5)

    val sixMonthTrend: List<MonthlyTrendPoint>
        get() {
            return (-5..0).map { offset ->
                val ym = selectedMonth.plusMonths(offset)
                val txs = allTransactions.filter { it.dateIso.startsWith(ym.prefix) }
                val inc = txs.filter { it.type == TransactionType.INCOME.name }.sumOf { it.amount }
                val exp = txs.filter { it.type == TransactionType.EXPENSE.name }.sumOf { it.amount }
                MonthlyTrendPoint(ym, inc, exp)
            }
        }

    val budgetStatuses: List<BudgetStatus>
        get() {
            val spentByCat = monthTransactions
                .filter { it.type == TransactionType.EXPENSE.name }
                .groupBy { it.categoryId }
                .mapValues { (_, list) -> list.sumOf { it.amount } }
            val catMap = categoryMap
            return budgets.mapNotNull { b ->
                val cat = catMap[b.categoryId] ?: return@mapNotNull null
                BudgetStatus(
                    category = cat,
                    limit = b.monthlyLimit,
                    spent = spentByCat[b.categoryId] ?: 0.0
                )
            }.sortedByDescending { it.progress }
        }

    val averageDailySpend: Double
        get() {
            if (monthExpenses <= 0.0) return 0.0
            val elapsed = selectedMonth.elapsedDaysInMonth()
            return monthExpenses / elapsed.coerceAtLeast(1)
        }

    val prevAverageDailySpend: Double
        get() {
            if (prevMonthExpenses <= 0.0) return 0.0
            val days = prevMonth.daysInMonth()
            return prevMonthExpenses / days.coerceAtLeast(1)
        }

    val filteredTransactions: List<TransactionEntity>
        get() {
            val catMap = categoryMap
            val q = searchQuery.trim().lowercase()
            val hasExplicitDateRange = filterStartDate != null || filterEndDate != null

            val base = if (hasExplicitDateRange) {
                allTransactions.filter { tx ->
                    val afterStart = filterStartDate == null || tx.dateIso >= filterStartDate
                    val beforeEnd = filterEndDate == null || tx.dateIso <= filterEndDate
                    afterStart && beforeEnd
                }
            } else {
                monthTransactions
            }

            val filtered = base.filter { tx ->
                val matchesCat = filterCategoryId == null || tx.categoryId == filterCategoryId
                val matchesType = filterType == null || tx.type == filterType.name
                val matchesQuery = if (q.isEmpty()) {
                    true
                } else {
                    val catName = catMap[tx.categoryId]?.name?.lowercase().orEmpty()
                    tx.note.lowercase().contains(q) ||
                        catName.contains(q) ||
                        tx.amount.toString().contains(q)
                }
                matchesCat && matchesType && matchesQuery
            }

            return when (sortOrder) {
                SortOrder.NEWEST -> filtered.sortedWith(
                    compareByDescending<TransactionEntity> { it.dateIso }
                        .thenByDescending { it.createdAt }
                        .thenByDescending { it.id }
                )
                SortOrder.OLDEST -> filtered.sortedWith(
                    compareBy<TransactionEntity> { it.dateIso }
                        .thenBy { it.createdAt }
                        .thenBy { it.id }
                )
                SortOrder.HIGHEST -> filtered.sortedByDescending { it.amount }
                SortOrder.LOWEST -> filtered.sortedBy { it.amount }
            }
        }
}

private data class LocalUiState(
    val currentScreen: AppScreen = AppScreen.DASHBOARD,
    val selectedMonth: MonthYear = MonthYear.current(),
    val isTransactionModalOpen: Boolean = false,
    val editingTransaction: TransactionEntity? = null,
    val isAddCategoryDialogOpen: Boolean = false,
    val editingCategory: CategoryEntity? = null,
    val searchQuery: String = "",
    val filterCategoryId: String? = null,
    val filterType: TransactionType? = null,
    val filterStartDate: String? = null,
    val filterEndDate: String? = null,
    val sortOrder: SortOrder = SortOrder.NEWEST,
    val snackbarMessage: String? = null
)

class VyayaViewModel(application: Application) : AndroidViewModel(application) {

    private val database = VyayaDatabase.getInstance(application)
    private val preferences = PreferencesRepository(application)
    private val repository = VyayaRepository(
        categoryDao = database.categoryDao(),
        transactionDao = database.transactionDao(),
        budgetDao = database.budgetDao(),
        preferences = preferences
    )

    private val localState = MutableStateFlow(LocalUiState())

    val uiState: StateFlow<VyayaUiState> = combine(
        repository.categories,
        repository.transactions,
        repository.budgets,
        combine(
            repository.currency,
            repository.themeMode,
            repository.hasSampleData,
            repository.sampleBannerDismissed
        ) { currency, themeMode, hasSample, dismissed ->
            PrefSnapshot(currency, themeMode, hasSample, dismissed)
        },
        localState
    ) { categories, transactions, budgets, prefs, local ->
        VyayaUiState(
            isLoading = false,
            currentScreen = local.currentScreen,
            selectedMonth = local.selectedMonth,
            currency = prefs.currency,
            themeMode = prefs.themeMode,
            categories = categories,
            allTransactions = transactions,
            budgets = budgets,
            hasSampleData = prefs.hasSample,
            sampleBannerDismissed = prefs.dismissed,
            snackbarMessage = local.snackbarMessage,
            isTransactionModalOpen = local.isTransactionModalOpen,
            editingTransaction = local.editingTransaction,
            isAddCategoryDialogOpen = local.isAddCategoryDialogOpen,
            editingCategory = local.editingCategory,
            searchQuery = local.searchQuery,
            filterCategoryId = local.filterCategoryId,
            filterType = local.filterType,
            filterStartDate = local.filterStartDate,
            filterEndDate = local.filterEndDate,
            sortOrder = local.sortOrder
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VyayaUiState()
    )

    private data class PrefSnapshot(
        val currency: CurrencyOption,
        val themeMode: ThemeMode,
        val hasSample: Boolean,
        val dismissed: Boolean
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    fun navigateTo(screen: AppScreen) {
        localState.value = localState.value.copy(currentScreen = screen)
    }

    fun previousMonth() {
        localState.value = localState.value.copy(
            selectedMonth = localState.value.selectedMonth.plusMonths(-1)
        )
    }

    fun nextMonth() {
        localState.value = localState.value.copy(
            selectedMonth = localState.value.selectedMonth.plusMonths(1)
        )
    }

    fun jumpToCurrentMonth() {
        localState.value = localState.value.copy(selectedMonth = MonthYear.current())
    }

    fun openAddTransactionModal() {
        localState.value = localState.value.copy(
            isTransactionModalOpen = true,
            editingTransaction = null
        )
    }

    fun openEditTransactionModal(tx: TransactionEntity) {
        localState.value = localState.value.copy(
            isTransactionModalOpen = true,
            editingTransaction = tx
        )
    }

    fun closeTransactionModal() {
        localState.value = localState.value.copy(
            isTransactionModalOpen = false,
            editingTransaction = null
        )
    }

    fun saveTransaction(
        amount: Double,
        type: TransactionType,
        categoryId: String,
        dateIso: String,
        note: String
    ) {
        val editing = localState.value.editingTransaction
        viewModelScope.launch {
            if (editing == null) {
                repository.addTransaction(amount, type, categoryId, dateIso, note)
                showMessage("Transaction saved")
            } else {
                repository.updateTransaction(
                    editing.copy(
                        amount = amount,
                        type = type.name,
                        categoryId = categoryId,
                        dateIso = dateIso,
                        note = note
                    )
                )
                showMessage("Transaction updated")
            }
            val savedMonth = MonthYear.fromDateIso(dateIso)
            localState.value = localState.value.copy(
                isTransactionModalOpen = false,
                editingTransaction = null,
                selectedMonth = savedMonth
            )
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
            showMessage("Transaction deleted")
        }
    }

    fun openAddCategoryDialog() {
        localState.value = localState.value.copy(
            isAddCategoryDialogOpen = true,
            editingCategory = null
        )
    }

    fun openEditCategoryDialog(category: CategoryEntity) {
        localState.value = localState.value.copy(
            isAddCategoryDialogOpen = true,
            editingCategory = category
        )
    }

    fun closeAddCategoryDialog() {
        localState.value = localState.value.copy(
            isAddCategoryDialogOpen = false,
            editingCategory = null
        )
    }

    fun saveCategory(name: String, iconKey: String, colorHex: String, isIncomeFriendly: Boolean) {
        val editing = localState.value.editingCategory
        viewModelScope.launch {
            if (editing == null) {
                repository.addCustomCategory(name, iconKey, colorHex, isIncomeFriendly)
                showMessage("Category \"$name\" added")
            } else {
                repository.updateCategory(
                    editing.copy(
                        name = name,
                        iconKey = iconKey,
                        colorHex = colorHex,
                        isIncomeFriendly = isIncomeFriendly
                    )
                )
                showMessage("Updated \"$name\" style")
            }
            localState.value = localState.value.copy(
                isAddCategoryDialogOpen = false,
                editingCategory = null
            )
        }
    }

    fun deleteCustomCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.deleteCustomCategory(category.id)
            if (localState.value.filterCategoryId == category.id) {
                localState.value = localState.value.copy(filterCategoryId = null)
            }
            showMessage("Category removed")
        }
    }

    fun setBudget(categoryId: String, limit: Double) {
        viewModelScope.launch {
            repository.setBudget(categoryId, limit)
            showMessage(if (limit > 0) "Budget updated" else "Budget removed")
        }
    }

    fun removeBudget(categoryId: String) {
        viewModelScope.launch {
            repository.removeBudget(categoryId)
            showMessage("Budget removed")
        }
    }

    fun updateSearchQuery(query: String) {
        localState.value = localState.value.copy(searchQuery = query)
    }

    fun setFilterCategory(categoryId: String?) {
        localState.value = localState.value.copy(filterCategoryId = categoryId)
    }

    fun setFilterType(type: TransactionType?) {
        localState.value = localState.value.copy(filterType = type)
    }

    fun setFilterDateRange(startIso: String?, endIso: String?) {
        localState.value = localState.value.copy(
            filterStartDate = startIso,
            filterEndDate = endIso
        )
    }

    fun clearTransactionFilters() {
        localState.value = localState.value.copy(
            searchQuery = "",
            filterCategoryId = null,
            filterType = null,
            filterStartDate = null,
            filterEndDate = null,
            sortOrder = SortOrder.NEWEST
        )
    }

    fun setSortOrder(order: SortOrder) {
        localState.value = localState.value.copy(sortOrder = order)
    }

    fun setCurrency(option: CurrencyOption) {
        viewModelScope.launch {
            repository.setCurrency(option)
            showMessage("Currency set to ${option.code} (${option.symbol})")
        }
    }

    fun toggleDarkMode(currentlyDark: Boolean) {
        viewModelScope.launch {
            repository.setThemeMode(if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun removeSampleData() {
        viewModelScope.launch {
            repository.removeSampleData()
            showMessage("Sample transactions removed")
        }
    }

    fun dismissSampleBanner() {
        viewModelScope.launch {
            repository.dismissSampleBanner()
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            showMessage("All data cleared")
        }
    }

    fun buildCsvContent(): String {
        val state = uiState.value
        return repository.buildCsv(
            transactions = state.allTransactions,
            categoryMap = state.categoryMap,
            currencyCode = state.currency.code
        )
    }

    fun showMessage(message: String) {
        localState.value = localState.value.copy(snackbarMessage = message)
    }

    fun clearSnackbarMessage() {
        localState.value = localState.value.copy(snackbarMessage = null)
    }
}
