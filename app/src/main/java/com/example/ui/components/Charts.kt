package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CurrencyOption
import com.example.ui.CategorySpend
import com.example.ui.MonthlyTrendPoint
import com.example.ui.theme.VyayaThemeTokens
import com.example.ui.theme.parseHexColor
import com.example.ui.util.Formatters

@Composable
fun CategoryDonutChart(
    items: List<CategorySpend>,
    totalExpense: Double,
    currency: CurrencyOption,
    modifier: Modifier = Modifier
) {
    val vyaya = VyayaThemeTokens.colors
    var animationTarget by remember { mutableFloatStateOf(0f) }
    var selectedIndex by remember(items) { mutableIntStateOf(-1) }

    LaunchedEffect(items) {
        animationTarget = 0f
        animationTarget = 1f
    }

    val sweepProgress by animateFloatAsState(
        targetValue = animationTarget,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "donut_sweep"
    )

    val activeItem = items.getOrNull(selectedIndex)
    val trackColor = vyaya.subtleSurface

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(190.dp)) {
                val strokeWidth = 26.dp.toPx()
                val diameter = size.minDimension - strokeWidth
                val topLeft = Offset(
                    (size.width - diameter) / 2f,
                    (size.height - diameter) / 2f
                )
                val arcSize = Size(diameter, diameter)

                // Soft track ring
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )

                var startAngle = -90f
                val gap = if (items.size > 1) 2.2f else 0f
                items.forEachIndexed { idx, spend ->
                    val rawSweep = (spend.percentage * 360f) * sweepProgress
                    val drawSweep = (rawSweep - gap).coerceAtLeast(0.5f)
                    val isSelected = idx == selectedIndex
                    val color = parseHexColor(spend.category.colorHex)
                    val alpha = if (selectedIndex == -1 || isSelected) 1f else 0.35f

                    drawArc(
                        color = color.copy(alpha = alpha),
                        startAngle = startAngle + gap / 2f,
                        sweepAngle = drawSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(
                            width = if (isSelected) strokeWidth + 6.dp.toPx() else strokeWidth,
                            cap = StrokeCap.Butt
                        )
                    )
                    startAngle += rawSweep
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = activeItem?.category?.name ?: "Total spent",
                    style = MaterialTheme.typography.labelMedium,
                    color = vyaya.mutedText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = Formatters.formatCurrency(
                        activeItem?.amount ?: totalExpense,
                        currency
                    ),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (activeItem != null) {
                    Text(
                        text = "${(activeItem.percentage * 100).toInt()}% of month",
                        style = MaterialTheme.typography.labelSmall,
                        color = parseHexColor(activeItem.category.colorHex)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Clean two-column legend with tap-to-highlight
        val visibleItems = items.take(6)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            visibleItems.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { spend ->
                        val idx = items.indexOf(spend)
                        val isSelected = idx == selectedIndex
                        val color = parseHexColor(spend.category.colorHex)
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) color.copy(alpha = 0.12f)
                                    else Color.Transparent
                                )
                                .clickable {
                                    selectedIndex = if (selectedIndex == idx) -1 else idx
                                }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = spend.category.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${(spend.percentage * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = vyaya.mutedText
                            )
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun SixMonthBarChart(
    points: List<MonthlyTrendPoint>,
    currency: CurrencyOption,
    modifier: Modifier = Modifier
) {
    val vyaya = VyayaThemeTokens.colors
    var animateTrigger by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(points) {
        animateTrigger = 0f
        animateTrigger = 1f
    }
    val progress by animateFloatAsState(
        targetValue = animateTrigger,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "bar_growth"
    )

    val maxValue = remember(points) {
        points.maxOfOrNull { maxOf(it.income, it.expenses) }?.takeIf { it > 0.0 } ?: 1.0
    }
    val incomeColor = vyaya.income
    val expenseColor = vyaya.expense
    val gridColor = vyaya.cardBorder

    Column(modifier = modifier.fillMaxWidth()) {
        // Minimal legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(color = incomeColor, label = "Income")
            LegendDot(color = expenseColor, label = "Expenses")
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Peak ${Formatters.formatCompactCurrency(maxValue, currency)}",
                style = MaterialTheme.typography.labelSmall,
                color = vyaya.mutedText
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(168.dp)
        ) {
            val topPad = 8.dp.toPx()
            val chartHeight = size.height - topPad - 4.dp.toPx()

            // Subtle horizontal guide lines
            listOf(0f, 0.5f, 1f).forEach { frac ->
                val y = topPad + chartHeight * frac
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            if (points.isEmpty()) return@Canvas
            val groupWidth = size.width / points.size
            val barWidth = (groupWidth * 0.24f).coerceIn(8.dp.toPx(), 18.dp.toPx())
            val barGap = 4.dp.toPx()

            points.forEachIndexed { index, point ->
                val centerX = groupWidth * index + groupWidth / 2f
                val incHeight = ((point.income / maxValue) * chartHeight * progress)
                    .toFloat()
                    .coerceAtLeast(if (point.income > 0) 3.dp.toPx() else 0f)
                val expHeight = ((point.expenses / maxValue) * chartHeight * progress)
                    .toFloat()
                    .coerceAtLeast(if (point.expenses > 0) 3.dp.toPx() else 0f)

                val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                if (incHeight > 0f) {
                    drawRoundRect(
                        color = incomeColor,
                        topLeft = Offset(centerX - barWidth - barGap / 2f, topPad + chartHeight - incHeight),
                        size = Size(barWidth, incHeight),
                        cornerRadius = radius
                    )
                }
                if (expHeight > 0f) {
                    drawRoundRect(
                        color = expenseColor,
                        topLeft = Offset(centerX + barGap / 2f, topPad + chartHeight - expHeight),
                        size = Size(barWidth, expHeight),
                        cornerRadius = radius
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEachIndexed { idx, point ->
                val isCurrent = idx == points.lastIndex
                Text(
                    text = Formatters.formatShortMonth(point.monthYear),
                    style = if (isCurrent) MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                    else MaterialTheme.typography.labelSmall,
                    color = if (isCurrent) MaterialTheme.colorScheme.onSurface else vyaya.mutedText,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = VyayaThemeTokens.colors.mutedText
        )
    }
}
