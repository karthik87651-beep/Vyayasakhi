package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.data.model.SortOrder
import com.example.data.model.TransactionType
import com.example.ui.VyayaUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TransactionRow
import com.example.ui.components.VyayaCard
import com.example.ui.theme.VyayaThemeTokens
import com.example.ui.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    state: VyayaUiState,
    onSearchChange: (String) -> Unit,
    onFilterType: (TransactionType?) -> Unit,
    onFilterCategory: (String?) -> Unit,
    onFilterDateRange: (String?, String?) -> Unit,
    onClearFilters: () -> Unit,
    onSortChange: (SortOrder) -> Unit,
    onAddTransaction: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val vyaya = VyayaThemeTokens.colors
    var showFilters by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showDateRangePicker by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<TransactionEntity?>(null) }

    val activeFilterCount = listOfNotNull(
        state.filterType,
        state.filterCategoryId,
        if (state.filterStartDate != null || state.filterEndDate != null) "range" else null
    ).size

    val transactions = state.filteredTransactions
    val grouped = remember(transactions, state.sortOrder) {
        if (state.sortOrder == SortOrder.NEWEST || state.sortOrder == SortOrder.OLDEST) {
            transactions.groupBy { it.dateIso }
        } else {
            mapOf("Sorted Results" to transactions)
        }
    }
    val catMap = state.categoryMap

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("transactions_list"),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Search + Filter + Sort bar
        item(key = "controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                "Search note, category...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = vyaya.mutedText
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = stringResource(R.string.cd_search),
                                tint = vyaya.mutedText,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Clear search",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = vyaya.cardBorder,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("transactions_search_input")
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (showFilters || activeFilterCount > 0) vyaya.accentSoft
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (showFilters || activeFilterCount > 0) vyaya.accent else vyaya.cardBorder
                        )
                    ) {
                        IconButton(
                            onClick = { showFilters = !showFilters },
                            modifier = Modifier.testTag("toggle_filters_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FilterList,
                                contentDescription = stringResource(R.string.cd_filter),
                                tint = if (showFilters || activeFilterCount > 0) vyaya.accent
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, vyaya.cardBorder)
                    ) {
                        IconButton(
                            onClick = { showSortMenu = true },
                            modifier = Modifier.testTag("sort_transactions_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SwapVert,
                                contentDescription = stringResource(R.string.cd_sort),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            SortOrder.entries.forEach { order ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = order.label,
                                            fontWeight = if (state.sortOrder == order) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (state.sortOrder == order) vyaya.accent else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        onSortChange(order)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Expandable filter chips
                AnimatedVisibility(visible = showFilters) {
                    VyayaCard(padding = 14.dp) {
                        Text(
                            text = "Type",
                            style = MaterialTheme.typography.labelMedium,
                            color = vyaya.mutedText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            FilterChip(
                                selected = state.filterType == null,
                                onClick = { onFilterType(null) },
                                label = { Text("All") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = vyaya.accentSoft,
                                    selectedLabelColor = vyaya.accent
                                )
                            )
                            FilterChip(
                                selected = state.filterType == TransactionType.EXPENSE,
                                onClick = { onFilterType(TransactionType.EXPENSE) },
                                label = { Text("Expenses") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = vyaya.expenseContainer,
                                    selectedLabelColor = vyaya.expense
                                )
                            )
                            FilterChip(
                                selected = state.filterType == TransactionType.INCOME,
                                onClick = { onFilterType(TransactionType.INCOME) },
                                label = { Text("Income") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = vyaya.incomeContainer,
                                    selectedLabelColor = vyaya.income
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Category",
                            style = MaterialTheme.typography.labelMedium,
                            color = vyaya.mutedText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            FilterChip(
                                selected = state.filterCategoryId == null,
                                onClick = { onFilterCategory(null) },
                                label = { Text("All") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = vyaya.accentSoft,
                                    selectedLabelColor = vyaya.accent
                                )
                            )
                            state.categories.forEach { cat ->
                                FilterChip(
                                    selected = state.filterCategoryId == cat.id,
                                    onClick = {
                                        onFilterCategory(if (state.filterCategoryId == cat.id) null else cat.id)
                                    },
                                    label = { Text(cat.name) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = vyaya.accentSoft,
                                        selectedLabelColor = vyaya.accent
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { showDateRangePicker = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, vyaya.cardBorder),
                                modifier = Modifier.testTag("date_range_filter_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                val rangeText = if (state.filterStartDate != null && state.filterEndDate != null) {
                                    "${Formatters.formatShortDate(state.filterStartDate)} – ${Formatters.formatShortDate(state.filterEndDate)}"
                                } else {
                                    "Date range"
                                }
                                Text(rangeText, style = MaterialTheme.typography.labelMedium)
                            }

                            if (activeFilterCount > 0 || state.searchQuery.isNotEmpty()) {
                                TextButton(onClick = onClearFilters) {
                                    Text("Reset", color = vyaya.expense)
                                }
                            }
                        }
                    }
                }

                // Compact summary strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${transactions.size} ${if (transactions.size == 1) "entry" else "entries"} · ${state.sortOrder.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = vyaya.mutedText
                    )
                    if (state.filterStartDate != null && state.filterEndDate != null) {
                        Text(
                            text = "Custom range",
                            style = MaterialTheme.typography.labelMedium,
                            color = vyaya.accent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onFilterDateRange(null, null) }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        if (transactions.isEmpty()) {
            item(key = "empty_tx") {
                EmptyStateCard(
                    icon = Icons.Outlined.ReceiptLong,
                    title = if (activeFilterCount > 0 || state.searchQuery.isNotEmpty()) {
                        "No matching entries"
                    } else {
                        "No transactions yet"
                    },
                    message = if (activeFilterCount > 0 || state.searchQuery.isNotEmpty()) {
                        "Try adjusting your search or clearing the active filters."
                    } else {
                        "Tap the + button whenever you spend or receive money."
                    },
                    actionLabel = if (activeFilterCount > 0 || state.searchQuery.isNotEmpty()) "Clear Filters" else "Add Transaction",
                    onAction = {
                        if (activeFilterCount > 0 || state.searchQuery.isNotEmpty()) onClearFilters()
                        else onAddTransaction()
                    }
                )
            }
        } else {
            grouped.forEach { (groupKey, items) ->
                item(key = "group_$groupKey") {
                    VyayaCard(padding = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (groupKey == "Sorted Results") groupKey
                                else Formatters.formatDateLabel(groupKey),
                                style = MaterialTheme.typography.labelLarge,
                                color = vyaya.mutedText
                            )
                            val dayNet = items.sumOf {
                                if (it.type == TransactionType.INCOME.name) it.amount else -it.amount
                            }
                            Text(
                                text = Formatters.formatCurrency(dayNet, state.currency, signed = true),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (dayNet >= 0) vyaya.income else vyaya.mutedText
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        items.forEachIndexed { idx, tx ->
                            TransactionRow(
                                transaction = tx,
                                category = catMap[tx.categoryId],
                                currency = state.currency,
                                onClick = { onEditTransaction(tx) },
                                showDate = groupKey == "Sorted Results",
                                trailing = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onEditTransaction(tx) },
                                            modifier = Modifier.testTag("edit_tx_${tx.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Edit,
                                                contentDescription = stringResource(R.string.action_edit),
                                                tint = vyaya.mutedText,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { pendingDelete = tx },
                                            modifier = Modifier.testTag("delete_tx_${tx.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = stringResource(R.string.action_delete),
                                                tint = vyaya.expense.copy(alpha = 0.85f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            )
                            if (idx < items.lastIndex) {
                                HorizontalDivider(color = vyaya.cardBorder, thickness = 0.7.dp)
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { tx ->
        val catName = catMap[tx.categoryId]?.name ?: "entry"
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Delete transaction?") },
            text = {
                Text(
                    "Remove \"${tx.note.ifBlank { catName }}\" (${Formatters.formatCurrency(tx.amount, state.currency)}) permanently?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = vyaya.mutedText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTransaction(tx.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = vyaya.expense,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("confirm_delete_tx_button")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showDateRangePicker) {
        val rangeState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = state.filterStartDate?.let { Formatters.isoToUtcMillis(it) },
            initialSelectedEndDateMillis = state.filterEndDate?.let { Formatters.isoToUtcMillis(it) }
        )
        DatePickerDialog(
            onDismissRequest = { showDateRangePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val s = rangeState.selectedStartDateMillis?.let { Formatters.millisToIso(it) }
                    val e = rangeState.selectedEndDateMillis?.let { Formatters.millisToIso(it) } ?: s
                    onFilterDateRange(s, e)
                    showDateRangePicker = false
                }) {
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDateRangePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DateRangePicker(state = rangeState, modifier = Modifier.weight(1f))
        }
    }
}
