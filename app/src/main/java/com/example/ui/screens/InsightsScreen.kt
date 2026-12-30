package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.VyayaUiState
import com.example.ui.components.CategoryBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.VyayaCard
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.VyayaThemeTokens
import com.example.ui.theme.parseHexColor
import com.example.ui.util.Formatters
import kotlin.math.abs

@Composable
fun InsightsScreen(
    state: VyayaUiState,
    onAddTransaction: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val vyaya = VyayaThemeTokens.colors
    val hasData = state.monthTransactions.isNotEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("insights_list"),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!hasData) {
            item(key = "insights_empty") {
                EmptyStateCard(
                    icon = Icons.Outlined.Insights,
                    title = "Nothing to analyze yet",
                    message = "Record a few transactions in ${Formatters.formatMonthYear(state.selectedMonth)} to unlock monthly trends and comparisons.",
                    actionLabel = "Add Transaction",
                    onAction = onAddTransaction
                )
            }
            return@LazyColumn
        }

        // Average daily spend & savings rate row
        item(key = "key_metrics") {
            val dailyDeltaPct = percentChange(state.prevAverageDailySpend, state.averageDailySpend)
            val savingsRate = if (state.monthIncome > 0) {
                ((state.monthSavings / state.monthIncome) * 100).toInt()
            } else 0

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VyayaCard(modifier = Modifier.weight(1f), padding = 18.dp) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(vyaya.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            tint = vyaya.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Avg. Daily Spend",
                        style = MaterialTheme.typography.labelMedium,
                        color = vyaya.mutedText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = Formatters.formatCurrency(state.averageDailySpend, state.currency),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontSize = 24.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (dailyDeltaPct != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        DeltaBadge(
                            deltaPct = dailyDeltaPct,
                            positiveIsGood = false,
                            suffix = "vs ${Formatters.formatShortMonth(state.prevMonth)}"
                        )
                    }
                }

                VyayaCard(modifier = Modifier.weight(1f), padding = 18.dp) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (savingsRate >= 0) vyaya.incomeContainer else vyaya.expenseContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Savings,
                            contentDescription = null,
                            tint = if (savingsRate >= 0) vyaya.income else vyaya.expense,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Savings Rate",
                        style = MaterialTheme.typography.labelMedium,
                        color = vyaya.mutedText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$savingsRate%",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontSize = 24.sp
                        ),
                        color = if (savingsRate >= 0) MaterialTheme.colorScheme.onSurface else vyaya.expense
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = Formatters.formatCurrency(state.monthSavings, state.currency, signed = true),
                        style = MaterialTheme.typography.labelSmall,
                        color = vyaya.mutedText
                    )
                }
            }
        }

        // Month-over-Month Comparison Card
        item(key = "mom_comparison") {
            VyayaCard(padding = 20.dp) {
                Text(
                    text = "Compared to ${Formatters.formatMonthYear(state.prevMonth)}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "How your cash flow shifted month over month",
                    style = MaterialTheme.typography.bodySmall,
                    color = vyaya.mutedText
                )
                Spacer(modifier = Modifier.height(16.dp))

                ComparisonRow(
                    label = "Total Expenses",
                    current = state.monthExpenses,
                    previous = state.prevMonthExpenses,
                    currency = state.currency,
                    positiveIsGood = false
                )
                HorizontalDivider(
                    color = vyaya.cardBorder,
                    thickness = 0.8.dp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
                ComparisonRow(
                    label = "Total Income",
                    current = state.monthIncome,
                    previous = state.prevMonthIncome,
                    currency = state.currency,
                    positiveIsGood = true
                )
                HorizontalDivider(
                    color = vyaya.cardBorder,
                    thickness = 0.8.dp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
                ComparisonRow(
                    label = "Net Savings",
                    current = state.monthSavings,
                    previous = state.prevMonthIncome - state.prevMonthExpenses,
                    currency = state.currency,
                    positiveIsGood = true
                )
            }
        }

        // Top Spending Categories Card
        item(key = "top_categories") {
            VyayaCard(padding = 20.dp) {
                Text(
                    text = "Top Spending Categories",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Ranked by share of ${Formatters.formatShortMonth(state.selectedMonth)} expenses",
                    style = MaterialTheme.typography.bodySmall,
                    color = vyaya.mutedText
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (state.expenseByCategory.isEmpty()) {
                    Text(
                        text = "No expenses recorded in this month.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = vyaya.mutedText
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        state.expenseByCategory.forEach { spend ->
                            val color = parseHexColor(spend.category.colorHex)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CategoryBadge(category = spend.category, size = 38.dp, iconSize = 18.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = spend.category.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${spend.transactionCount} ${if (spend.transactionCount == 1) "entry" else "entries"} · ${(spend.percentage * 100).toInt()}%",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = vyaya.mutedText
                                        )
                                    }
                                    Text(
                                        text = Formatters.formatCurrency(spend.amount, state.currency),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(vyaya.subtleSurface)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(spend.percentage.coerceIn(0.02f, 1f))
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(color)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonRow(
    label: String,
    current: Double,
    previous: Double,
    currency: com.example.data.model.CurrencyOption,
    positiveIsGood: Boolean
) {
    val vyaya = VyayaThemeTokens.colors
    val deltaPct = percentChange(previous, current)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Previous: ${Formatters.formatCurrency(previous, currency)}",
                style = MaterialTheme.typography.bodySmall,
                color = vyaya.mutedText
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = Formatters.formatCurrency(current, currency),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (deltaPct != null) {
                Spacer(modifier = Modifier.height(3.dp))
                DeltaBadge(deltaPct = deltaPct, positiveIsGood = positiveIsGood)
            } else {
                Text(
                    text = "No prior baseline",
                    style = MaterialTheme.typography.labelSmall,
                    color = vyaya.mutedText
                )
            }
        }
    }
}

@Composable
private fun DeltaBadge(
    deltaPct: Int,
    positiveIsGood: Boolean,
    suffix: String? = null
) {
    val vyaya = VyayaThemeTokens.colors
    val isIncrease = deltaPct > 0
    val isGood = if (positiveIsGood) deltaPct >= 0 else deltaPct <= 0
    val color = if (deltaPct == 0) vyaya.mutedText else if (isGood) vyaya.income else vyaya.expense
    val bg = if (deltaPct == 0) vyaya.subtleSurface else if (isGood) vyaya.incomeContainer else vyaya.expenseContainer

    Surface(
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (deltaPct != 0) {
                Icon(
                    imageVector = if (isIncrease) Icons.AutoMirrored.Outlined.TrendingUp
                    else Icons.AutoMirrored.Outlined.TrendingDown,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(12.dp)
                )
            }
            val label = buildString {
                if (deltaPct > 0) append("+")
                append("$deltaPct%")
                if (suffix != null) {
                    append(" ")
                    append(suffix)
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = color
            )
        }
    }
}

private fun percentChange(previous: Double, current: Double): Int? {
    if (abs(previous) < 0.01) return null
    return (((current - previous) / abs(previous)) * 100.0).toInt()
}
