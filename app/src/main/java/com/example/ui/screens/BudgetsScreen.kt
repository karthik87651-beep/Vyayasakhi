package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PieChartOutline
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.CategoryEntity
import com.example.ui.BudgetStatus
import com.example.ui.VyayaUiState
import com.example.ui.components.CategoryBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.VyayaCard
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.VyayaThemeTokens
import com.example.ui.util.Formatters

@Composable
fun BudgetsScreen(
    state: VyayaUiState,
    onSetBudget: (categoryId: String, limit: Double) -> Unit,
    onRemoveBudget: (categoryId: String) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val vyaya = VyayaThemeTokens.colors
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }

    val activeBudgets = state.budgetStatuses
    val budgetedIds = remember(activeBudgets) { activeBudgets.map { it.category.id }.toSet() }
    val unbudgetedCategories = remember(state.categories, budgetedIds) {
        state.categories.filter { !it.isIncomeFriendly && it.id !in budgetedIds }
    }

    val totalLimit = activeBudgets.sumOf { it.limit }
    val totalSpent = activeBudgets.sumOf { it.spent }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("budgets_list"),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Overview summary card
        if (activeBudgets.isNotEmpty()) {
            item(key = "budget_overview") {
                val overallProgress = if (totalLimit > 0) (totalSpent / totalLimit).toFloat() else 0f
                VyayaCard(padding = 20.dp) {
                    Text(
                        text = "Monthly Plan",
                        style = MaterialTheme.typography.labelLarge,
                        color = vyaya.mutedText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = Formatters.formatCurrency(totalSpent, state.currency),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "of ${Formatters.formatCurrency(totalLimit, state.currency)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = vyaya.mutedText
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    AnimatedProgressBar(
                        progress = overallProgress,
                        barColor = when {
                            overallProgress >= 1f -> vyaya.expense
                            overallProgress >= 0.8f -> vyaya.warning
                            else -> vyaya.accent
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val remaining = totalLimit - totalSpent
                    Text(
                        text = if (remaining >= 0) {
                            "${Formatters.formatCurrency(remaining, state.currency)} remaining across ${activeBudgets.size} categories"
                        } else {
                            "${Formatters.formatCurrency(-remaining, state.currency)} over your planned budgets"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (remaining >= 0) vyaya.mutedText else vyaya.expense
                    )
                }
            }
        }

        if (activeBudgets.isEmpty()) {
            item(key = "budgets_empty") {
                EmptyStateCard(
                    icon = Icons.Outlined.PieChartOutline,
                    title = "No budgets set yet",
                    message = "Give each spending category a gentle monthly ceiling to stay effortlessly on track.",
                    actionLabel = unbudgetedCategories.firstOrNull()?.let { "Set ${it.name} Budget" },
                    onAction = unbudgetedCategories.firstOrNull()?.let { { editingCategory = it } }
                )
            }
        } else {
            items(activeBudgets, key = { it.category.id }) { status ->
                BudgetCard(
                    status = status,
                    currency = state.currency,
                    onEdit = { editingCategory = status.category },
                    onRemove = { onRemoveBudget(status.category.id) }
                )
            }
        }

        // Unbudgeted categories section
        if (unbudgetedCategories.isNotEmpty()) {
            item(key = "add_more_header") {
                Text(
                    text = "Add a budget",
                    style = MaterialTheme.typography.titleMedium,
                    color = vyaya.mutedText,
                    modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                )
            }
            item(key = "unbudgeted_list") {
                VyayaCard(padding = 12.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        unbudgetedCategories.forEach { cat ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CategoryBadge(category = cat, size = 38.dp, iconSize = 18.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = { editingCategory = cat },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("set_budget_${cat.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Set limit")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingCategory?.let { category ->
        val existing = state.budgets.firstOrNull { it.categoryId == category.id }?.monthlyLimit
        BudgetLimitDialog(
            category = category,
            currentLimit = existing,
            currencySymbol = state.currency.symbol,
            onDismiss = { editingCategory = null },
            onSave = { limit ->
                onSetBudget(category.id, limit)
                editingCategory = null
            }
        )
    }
}

@Composable
private fun BudgetCard(
    status: BudgetStatus,
    currency: com.example.data.model.CurrencyOption,
    onEdit: () -> Unit,
    onRemove: () -> Unit
) {
    val vyaya = VyayaThemeTokens.colors
    val barColor = when {
        status.isExceeded -> vyaya.expense
        status.isWarning -> vyaya.warning
        else -> vyaya.accent
    }
    val pct = (status.progress * 100).toInt()

    VyayaCard(padding = 18.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryBadge(category = status.category)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = status.category.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${Formatters.formatCurrency(status.spent, currency)} of ${Formatters.formatCurrency(status.limit, currency)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = vyaya.mutedText
                )
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier.testTag("edit_budget_${status.category.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit budget",
                    tint = vyaya.mutedText,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.testTag("remove_budget_${status.category.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Remove budget",
                    tint = vyaya.mutedText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        AnimatedProgressBar(progress = status.progress, barColor = barColor)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (status.isExceeded || status.isWarning) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (status.isExceeded) vyaya.expenseContainer else vyaya.warningContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = barColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (status.isExceeded) "Limit reached" else "Nearing limit ($pct%)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = barColor
                        )
                    }
                }
            } else {
                Text(
                    text = "$pct% used",
                    style = MaterialTheme.typography.labelMedium,
                    color = vyaya.mutedText
                )
            }

            Text(
                text = if (status.remaining >= 0) {
                    "${Formatters.formatCurrency(status.remaining, currency)} left"
                } else {
                    "${Formatters.formatCurrency(-status.remaining, currency)} over"
                },
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (status.remaining >= 0) MaterialTheme.colorScheme.onSurface else vyaya.expense
            )
        }
    }
}

@Composable
private fun AnimatedProgressBar(
    progress: Float,
    barColor: androidx.compose.ui.graphics.Color
) {
    val vyaya = VyayaThemeTokens.colors
    var target by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(progress) {
        target = progress.coerceIn(0f, 1f)
    }
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "budget_bar"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(9.dp)
            .clip(RoundedCornerShape(50))
            .background(vyaya.subtleSurface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animated)
                .height(9.dp)
                .clip(RoundedCornerShape(50))
                .background(barColor)
        )
    }
}

@Composable
private fun BudgetLimitDialog(
    category: CategoryEntity,
    currentLimit: Double?,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    val vyaya = VyayaThemeTokens.colors
    var text by remember(category, currentLimit) {
        mutableStateOf(
            if (currentLimit != null && currentLimit > 0) {
                if (currentLimit % 1.0 == 0.0) currentLimit.toLong().toString()
                else currentLimit.toString()
            } else ""
        )
    }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        title = { Text("${category.name} Budget") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Set your monthly spending ceiling for ${category.name}. You'll get a gentle heads-up at 80%.",
                    style = MaterialTheme.typography.bodySmall,
                    color = vyaya.mutedText
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() || it == '.' }
                        if (cleaned.count { it == '.' } <= 1) {
                            text = cleaned
                            error = null
                        }
                    },
                    leadingIcon = { Text(currencySymbol, style = MaterialTheme.typography.titleLarge) },
                    label = { Text("Monthly limit") },
                    singleLine = true,
                    isError = error != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = vyaya.cardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_limit_input")
                )
                if (error != null) {
                    Text(
                        text = error.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = vyaya.expense
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = text.toDoubleOrNull()
                    if (value == null || value <= 0.0) {
                        error = "Enter a valid amount greater than 0."
                    } else {
                        onSave(value)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("save_budget_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
