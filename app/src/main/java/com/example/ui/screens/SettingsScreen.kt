package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.LayersClear
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CategoryEntity
import com.example.data.model.CategoryIcon
import com.example.data.model.CurrencyOption
import com.example.data.model.ThemeMode
import com.example.ui.VyayaUiState
import com.example.ui.components.VyayaCard
import com.example.ui.theme.VyayaThemeTokens
import com.example.ui.theme.parseHexColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: VyayaUiState,
    onCurrencyChange: (CurrencyOption) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAddCategory: () -> Unit,
    onDeleteCustomCategory: (CategoryEntity) -> Unit,
    onExportCsv: () -> Unit,
    onRemoveSampleData: () -> Unit,
    onClearAllData: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val vyaya = VyayaThemeTokens.colors
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_list"),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Preferences Card (Currency & Theme)
        item(key = "preferences_card") {
            VyayaCard(padding = 20.dp) {
                Text(
                    text = "Preferences",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(14.dp))

                // Currency row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showCurrencyDialog = true }
                        .padding(vertical = 10.dp)
                        .testTag("currency_selector_row"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(vyaya.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CurrencyExchange,
                            contentDescription = null,
                            tint = vyaya.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Currency",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${state.currency.displayName} (${state.currency.code} ${state.currency.symbol})",
                            style = MaterialTheme.typography.bodySmall,
                            color = vyaya.mutedText
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = vyaya.mutedText
                    )
                }

                HorizontalDivider(
                    color = vyaya.cardBorder,
                    thickness = 0.8.dp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                // Appearance selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(vyaya.subtleSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DarkMode,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Appearance",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = vyaya.subtleSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = state.themeMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.surface
                                        else Color.Transparent
                                    )
                                    .clickable { onThemeModeChange(mode) }
                                    .testTag("theme_mode_${mode.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) vyaya.accent else vyaya.mutedText
                                )
                            }
                        }
                    }
                }
            }
        }

        // Categories Card (default + custom)
        item(key = "categories_card") {
            VyayaCard(padding = 20.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Categories",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${state.categories.size} active",
                            style = MaterialTheme.typography.bodySmall,
                            color = vyaya.mutedText
                        )
                    }
                    OutlinedButton(
                        onClick = onAddCategory,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, vyaya.accent.copy(alpha = 0.4f)),
                        modifier = Modifier.testTag("settings_add_category_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = vyaya.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add", color = vyaya.accent)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.categories.forEach { cat ->
                        val color = parseHexColor(cat.colorHex)
                        val icon = CategoryIcon.fromKey(cat.iconKey).icon
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = color.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    start = 12.dp,
                                    end = if (cat.isDefault) 12.dp else 4.dp,
                                    top = 6.dp,
                                    bottom = 6.dp
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = color,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (!cat.isDefault) {
                                    IconButton(
                                        onClick = { onDeleteCustomCategory(cat) },
                                        modifier = Modifier.testTag("delete_category_${cat.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Delete ${cat.name}",
                                            tint = vyaya.mutedText,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Data & Export Card
        item(key = "data_card") {
            VyayaCard(padding = 20.dp) {
                Text(
                    text = "Your Data",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Stored privately on this device. No account or cloud required.",
                    style = MaterialTheme.typography.bodySmall,
                    color = vyaya.mutedText
                )
                Spacer(modifier = Modifier.height(14.dp))

                SettingsActionRow(
                    icon = Icons.Outlined.FileDownload,
                    title = "Export to CSV",
                    subtitle = "${state.allTransactions.size} total transactions",
                    tint = vyaya.accent,
                    bg = vyaya.accentSoft,
                    onClick = onExportCsv,
                    modifier = Modifier.testTag("export_csv_button")
                )

                if (state.hasSampleData) {
                    HorizontalDivider(
                        color = vyaya.cardBorder,
                        thickness = 0.8.dp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    SettingsActionRow(
                        icon = Icons.Outlined.LayersClear,
                        title = "Remove sample data",
                        subtitle = "Keep only your own entries",
                        tint = vyaya.warning,
                        bg = vyaya.warningContainer,
                        onClick = onRemoveSampleData,
                        modifier = Modifier.testTag("settings_remove_sample_button")
                    )
                }

                HorizontalDivider(
                    color = vyaya.cardBorder,
                    thickness = 0.8.dp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                SettingsActionRow(
                    icon = Icons.Outlined.DeleteForever,
                    title = "Clear all data",
                    subtitle = "Erase all entries, budgets & custom categories",
                    tint = vyaya.expense,
                    bg = vyaya.expenseContainer,
                    onClick = { showClearConfirm = true },
                    modifier = Modifier.testTag("clear_all_data_button")
                )
            }
        }
    }

    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Select Currency") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CurrencyOption.entries.forEach { option ->
                        val selected = option == state.currency
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) vyaya.accentSoft else Color.Transparent)
                                .clickable {
                                    onCurrencyChange(option)
                                    showCurrencyDialog = false
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                                .testTag("currency_option_${option.code}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option.symbol,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) vyaya.accent else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.width(34.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.displayName,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = option.code,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = vyaya.mutedText
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "Selected",
                                    tint = vyaya.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCurrencyDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Clear all data?") },
            text = {
                Text(
                    "This permanently removes all transactions, budgets, and custom categories from this device. Default categories will remain.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = vyaya.mutedText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllData()
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = vyaya.expense,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("confirm_clear_all_button")
                ) {
                    Text("Clear Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = VyayaThemeTokens.colors.mutedText
            )
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = VyayaThemeTokens.colors.mutedText
        )
    }
}
