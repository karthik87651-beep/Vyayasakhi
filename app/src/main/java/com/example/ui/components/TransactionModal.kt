package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CategoryEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.CategoryIcon
import com.example.data.model.CurrencyOption
import com.example.data.model.TransactionType
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.VyayaThemeTokens
import com.example.ui.theme.parseHexColor
import com.example.ui.util.Formatters

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionModalSheet(
    editing: TransactionEntity?,
    categories: List<CategoryEntity>,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (amount: Double, type: TransactionType, categoryId: String, dateIso: String, note: String) -> Unit,
    onAddNewCategory: () -> Unit,
    onEditCategoryStyle: (CategoryEntity) -> Unit
) {
    val vyaya = VyayaThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var type by remember(editing) {
        mutableStateOf(
            if (editing?.type == TransactionType.INCOME.name) TransactionType.INCOME
            else TransactionType.EXPENSE
        )
    }
    var amountText by remember(editing) {
        mutableStateOf(
            if (editing != null) {
                if (editing.amount % 1.0 == 0.0) editing.amount.toLong().toString()
                else String.format(java.util.Locale.US, "%.2f", editing.amount)
            } else ""
        )
    }
    var selectedCategoryId by remember(editing, categories) {
        mutableStateOf(
            editing?.categoryId ?: categories.firstOrNull {
                if (type == TransactionType.INCOME) it.isIncomeFriendly else !it.isIncomeFriendly
            }?.id ?: categories.firstOrNull()?.id ?: "food"
        )
    }
    var dateIso by remember(editing) {
        mutableStateOf(editing?.dateIso ?: Formatters.todayIso())
    }
    var note by remember(editing) {
        mutableStateOf(editing?.note.orEmpty())
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editing == null) "New Entry" else "Edit Entry",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = PlayfairDisplayFontFamily
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("modal_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = vyaya.mutedText
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Type segmented toggle
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = vyaya.subtleSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                ) {
                    listOf(TransactionType.EXPENSE to "Expense", TransactionType.INCOME to "Income")
                        .forEach { (itemType, label) ->
                            val selected = type == itemType
                            val activeColor = if (itemType == TransactionType.EXPENSE) vyaya.expense else vyaya.income
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.surface
                                        else Color.Transparent
                                    )
                                    .clickable {
                                        type = itemType
                                        if (editing == null) {
                                            if (itemType == TransactionType.INCOME &&
                                                categories.any { it.id == "salary" }
                                            ) {
                                                selectedCategoryId = "salary"
                                            } else if (itemType == TransactionType.EXPENSE &&
                                                selectedCategoryId == "salary"
                                            ) {
                                                selectedCategoryId = categories.firstOrNull { it.id == "food" }?.id
                                                    ?: categories.firstOrNull()?.id ?: "food"
                                            }
                                        }
                                    }
                                    .testTag("type_toggle_${itemType.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) activeColor else vyaya.mutedText
                                )
                            }
                        }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Large calm amount input
            Text(
                text = "Amount",
                style = MaterialTheme.typography.labelMedium,
                color = vyaya.mutedText
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = amountText,
                onValueChange = { raw ->
                    val cleaned = raw.filter { it.isDigit() || it == '.' }
                    if (cleaned.count { it == '.' } <= 1) {
                        amountText = cleaned
                        errorMessage = null
                    }
                },
                leadingIcon = {
                    Text(
                        text = currency.symbol,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = if (type == TransactionType.EXPENSE) vyaya.expense else vyaya.income
                    )
                },
                placeholder = {
                    Text(
                        text = "0",
                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 30.sp),
                        color = vyaya.mutedText.copy(alpha = 0.45f)
                    )
                },
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 30.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = vyaya.cardBorder,
                    focusedContainerColor = vyaya.subtleSurface.copy(alpha = 0.5f),
                    unfocusedContainerColor = vyaya.subtleSurface.copy(alpha = 0.4f)
                ),
                isError = errorMessage != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("amount_input")
            )
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = vyaya.expense
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Category picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelMedium,
                    color = vyaya.mutedText
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val selectedCat = categories.firstOrNull { it.id == selectedCategoryId }
                    if (selectedCat != null) {
                        TextButton(
                            onClick = { onEditCategoryStyle(selectedCat) },
                            modifier = Modifier.testTag("modal_edit_category_style_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = "Customize category color and icon",
                                tint = parseHexColor(selectedCat.colorHex),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Style",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    TextButton(
                        onClick = onAddNewCategory,
                        modifier = Modifier.testTag("modal_add_category_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Custom", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = cat.id == selectedCategoryId
                    val color = parseHexColor(cat.colorHex)
                    val icon = CategoryIcon.fromKey(cat.iconKey).icon
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) color.copy(alpha = 0.22f) else color.copy(alpha = 0.08f),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) color else color.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                selectedCategoryId = cat.id
                                errorMessage = null
                            }
                            .testTag("category_chip_${cat.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 8.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) color else color.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else color,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Date selector
            Text(
                text = "Date",
                style = MaterialTheme.typography.labelMedium,
                color = vyaya.mutedText
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = { showDatePicker = true },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, vyaya.cardBorder),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("date_picker_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${Formatters.formatDateLabel(dateIso)} ($dateIso)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = stringResource(R.string.cd_pick_date),
                        tint = vyaya.mutedText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Note input
            Text(
                text = "Note (optional)",
                style = MaterialTheme.typography.labelMedium,
                color = vyaya.mutedText
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 120) note = it },
                placeholder = {
                    Text(
                        text = "What was this for?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = vyaya.mutedText.copy(alpha = 0.7f)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = vyaya.cardBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_input")
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val parsed = amountText.toDoubleOrNull()
                    when {
                        parsed == null || parsed <= 0.0 -> {
                            errorMessage = "Please enter an amount greater than 0."
                        }
                        parsed > 1_000_000_000.0 -> {
                            errorMessage = "Please enter a realistic amount."
                        }
                        selectedCategoryId.isBlank() -> {
                            errorMessage = "Please choose a category."
                        }
                        else -> {
                            onSave(parsed, type, selectedCategoryId, dateIso, note)
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_transaction_button")
            ) {
                Text(
                    text = if (editing == null) "Save Transaction" else "Update Transaction",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.isoToUtcMillis(dateIso)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        dateIso = Formatters.millisToIso(millis)
                    }
                    showDatePicker = false
                }) {
                    Text("Done")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
