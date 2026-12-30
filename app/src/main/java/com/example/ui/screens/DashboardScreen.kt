package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TransactionEntity
import com.example.ui.VyayaUiState
import com.example.ui.components.AnimatedCurrencyText
import com.example.ui.components.CategoryDonutChart
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SixMonthBarChart
import com.example.ui.components.VyayaCard
import com.example.ui.components.TransactionRow
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.VyayaThemeTokens
import com.example.ui.util.Formatters

@Composable
fun DashboardScreen(
    state: VyayaUiState,
    onAddTransaction: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onViewAllTransactions: () -> Unit,
    onRemoveSampleData: () -> Unit,
    onDismissSampleBanner: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val vyaya = VyayaThemeTokens.colors
    val showSampleBanner = state.hasSampleData && !state.sampleBannerDismissed

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 760.dp
        val horizontalPad = if (isWide) 28.dp else 18.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("dashboard_list"),
            contentPadding = PaddingValues(
                start = horizontalPad,
                end = horizontalPad,
                top = 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Sample data banner (one-click remove)
            if (showSampleBanner) {
                item(key = "sample_banner") {
                    AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = vyaya.accentSoft,
                            border = BorderStroke(1.dp, vyaya.accent.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = vyaya.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Previewing sample entries.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = onRemoveSampleData,
                                    modifier = Modifier.testTag("remove_sample_banner_button")
                                ) {
                                    Text(
                                        text = "Remove",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = vyaya.accent
                                    )
                                }
                                IconButton(
                                    onClick = onDismissSampleBanner,
                                    modifier = Modifier.testTag("dismiss_sample_banner_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Dismiss",
                                        tint = vyaya.mutedText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Hero Total Balance Card
            item(key = "hero_balance") {
                val savingsRate = if (state.monthIncome > 0.0) {
                    ((state.monthSavings / state.monthIncome) * 100).toInt().coerceIn(-999, 100)
                } else null

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.86f)
                                    )
                                )
                            )
                            .padding(horizontal = 24.dp, vertical = 22.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total Balance",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f)
                                )
                                if (savingsRate != null) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = if (savingsRate >= 0) "$savingsRate% saved" else "${-savingsRate}% over",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            AnimatedCurrencyText(
                                targetAmount = state.totalBalanceAllTime,
                                currency = state.currency,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "${Formatters.formatMonthYear(state.selectedMonth)} · ${state.monthTransactions.size} entries",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                            )
                        }
                    }
                }
            }

            // Summary metric cards: Income, Expenses, Savings
            item(key = "summary_metrics") {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SummaryStatCard(
                            label = "Income",
                            amount = state.monthIncome,
                            currency = state.currency,
                            accent = vyaya.income,
                            accentBg = vyaya.incomeContainer,
                            icon = Icons.AutoMirrored.Outlined.TrendingUp,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatCard(
                            label = "Expenses",
                            amount = state.monthExpenses,
                            currency = state.currency,
                            accent = vyaya.expense,
                            accentBg = vyaya.expenseContainer,
                            icon = Icons.AutoMirrored.Outlined.TrendingDown,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatCard(
                            label = "Savings",
                            amount = state.monthSavings,
                            currency = state.currency,
                            accent = if (state.monthSavings >= 0) vyaya.accent else vyaya.expense,
                            accentBg = if (state.monthSavings >= 0) vyaya.accentSoft else vyaya.expenseContainer,
                            icon = Icons.Outlined.Savings,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SummaryStatCard(
                                label = "Income",
                                amount = state.monthIncome,
                                currency = state.currency,
                                accent = vyaya.income,
                                accentBg = vyaya.incomeContainer,
                                icon = Icons.AutoMirrored.Outlined.TrendingUp,
                                modifier = Modifier.weight(1f)
                            )
                            SummaryStatCard(
                                label = "Expenses",
                                amount = state.monthExpenses,
                                currency = state.currency,
                                accent = vyaya.expense,
                                accentBg = vyaya.expenseContainer,
                                icon = Icons.AutoMirrored.Outlined.TrendingDown,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        SummaryStatCard(
                            label = "Monthly Savings",
                            amount = state.monthSavings,
                            currency = state.currency,
                            accent = if (state.monthSavings >= 0) vyaya.accent else vyaya.expense,
                            accentBg = if (state.monthSavings >= 0) vyaya.accentSoft else vyaya.expenseContainer,
                            icon = Icons.Outlined.Savings,
                            compactHorizontal = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Charts section (side-by-side on wide screens)
            if (isWide) {
                item(key = "charts_wide") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        DonutSectionCard(
                            state = state,
                            onAddTransaction = onAddTransaction,
                            modifier = Modifier.weight(1f)
                        )
                        TrendSectionCard(
                            state = state,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                item(key = "donut_chart") {
                    DonutSectionCard(state = state, onAddTransaction = onAddTransaction)
                }
                item(key = "trend_chart") {
                    TrendSectionCard(state = state)
                }
            }

            // Recent transactions (5 most recent)
            item(key = "recent_transactions") {
                VyayaCard(padding = 20.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Recent Activity",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = Formatters.formatMonthYear(state.selectedMonth),
                                style = MaterialTheme.typography.bodySmall,
                                color = vyaya.mutedText
                            )
                        }
                        TextButton(
                            onClick = onViewAllTransactions,
                            modifier = Modifier.testTag("view_all_transactions_button")
                        ) {
                            Text("See all", style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (state.recentTransactions.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ReceiptLong,
                                contentDescription = null,
                                tint = vyaya.mutedText,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No entries recorded for this month yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = vyaya.mutedText
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            TextButton(onClick = onAddTransaction) {
                                Text("Add your first entry")
                            }
                        }
                    } else {
                        val catMap = state.categoryMap
                        state.recentTransactions.forEachIndexed { idx, tx ->
                            TransactionRow(
                                transaction = tx,
                                category = catMap[tx.categoryId],
                                currency = state.currency,
                                onClick = { onEditTransaction(tx) },
                                modifier = Modifier.testTag("recent_tx_${tx.id}")
                            )
                            if (idx < state.recentTransactions.lastIndex) {
                                HorizontalDivider(
                                    color = vyaya.cardBorder,
                                    thickness = 0.8.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    amount: Double,
    currency: com.example.data.model.CurrencyOption,
    accent: Color,
    accentBg: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    compactHorizontal: Boolean = false
) {
    val vyaya = VyayaThemeTokens.colors
    VyayaCard(modifier = modifier, padding = 16.dp) {
        if (compactHorizontal) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(accentBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium,
                        color = vyaya.mutedText
                    )
                }
                AnimatedCurrencyText(
                    targetAmount = amount,
                    currency = currency,
                    style = MaterialTheme.typography.headlineMedium,
                    color = accent,
                    signed = amount < 0
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = vyaya.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            AnimatedCurrencyText(
                targetAmount = amount,
                currency = currency,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 19.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DonutSectionCard(
    state: VyayaUiState,
    onAddTransaction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val vyaya = VyayaThemeTokens.colors
    if (state.expenseByCategory.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Outlined.AccountBalanceWallet,
            title = "Quiet month so far",
            message = "Add an expense to see your category breakdown appear here.",
            actionLabel = "Add Expense",
            onAction = onAddTransaction,
            modifier = modifier
        )
    } else {
        VyayaCard(modifier = modifier, padding = 20.dp) {
            Text(
                text = "Spending by Category",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Tap any category to highlight its share",
                style = MaterialTheme.typography.bodySmall,
                color = vyaya.mutedText
            )
            Spacer(modifier = Modifier.height(14.dp))
            CategoryDonutChart(
                items = state.expenseByCategory,
                totalExpense = state.monthExpenses,
                currency = state.currency
            )
        }
    }
}

@Composable
private fun TrendSectionCard(
    state: VyayaUiState,
    modifier: Modifier = Modifier
) {
    val vyaya = VyayaThemeTokens.colors
    VyayaCard(modifier = modifier, padding = 20.dp) {
        Text(
            text = "6-Month Overview",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Income vs expenses leading up to ${Formatters.formatShortMonth(state.selectedMonth)}",
            style = MaterialTheme.typography.bodySmall,
            color = vyaya.mutedText
        )
        Spacer(modifier = Modifier.height(16.dp))
        SixMonthBarChart(
            points = state.sixMonthTrend,
            currency = state.currency
        )
    }
}
