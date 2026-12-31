package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.data.model.IconGroup
import com.example.ui.theme.CategoryColorPalette
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.VyayaThemeTokens
import com.example.ui.theme.parseHexColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCategoryDialog(
    editingCategory: CategoryEntity? = null,
    onDismiss: () -> Unit,
    onCreate: (name: String, iconKey: String, colorHex: String, isIncomeFriendly: Boolean) -> Unit
) {
    val vyaya = VyayaThemeTokens.colors
    val isEditing = editingCategory != null

    var name by remember(editingCategory) { mutableStateOf(editingCategory?.name.orEmpty()) }
    var selectedColor by remember(editingCategory) {
        mutableStateOf(editingCategory?.colorHex ?: CategoryColorPalette.first())
    }
    var selectedIconKey by remember(editingCategory) {
        mutableStateOf(editingCategory?.iconKey ?: CategoryIcon.COFFEE.key)
    }
    var isIncomeFriendly by remember(editingCategory) {
        mutableStateOf(editingCategory?.isIncomeFriendly ?: false)
    }
    var selectedGroup by remember { mutableStateOf(IconGroup.ALL) }
    var error by remember { mutableStateOf<String?>(null) }

    val previewColor = parseHexColor(selectedColor)
    val previewIcon = CategoryIcon.fromKey(selectedIconKey).icon
    val filteredIcons = remember(selectedGroup) {
        if (selectedGroup == IconGroup.ALL) CategoryIcon.entries
        else CategoryIcon.entries.filter { it.group == selectedGroup }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEditing) "Customize Style" else "New Category",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = PlayfairDisplayFontFamily
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live preview chip
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = previewColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, previewColor.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(previewColor.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = previewIcon,
                                contentDescription = null,
                                tint = previewColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = name.trim().ifEmpty { "Category preview" },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = CategoryIcon.fromKey(selectedIconKey).label,
                                style = MaterialTheme.typography.labelSmall,
                                color = vyaya.mutedText
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(previewColor)
                        )
                    }
                }

                // Category name input (read-only notice for default categories? Actually keep editable for custom, allow renaming default safely too)
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        if (it.length <= 24) {
                            name = it
                            error = null
                        }
                    },
                    label = { Text("Category name") },
                    placeholder = { Text("e.g. Coffee, Fitness, Pets") },
                    singleLine = true,
                    isError = error != null,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = previewColor,
                        unfocusedBorderColor = vyaya.cardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_category_name_input")
                )
                if (error != null) {
                    Text(
                        text = error.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = vyaya.expense
                    )
                }

                // 24-color palette
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Color",
                            style = MaterialTheme.typography.labelMedium,
                            color = vyaya.mutedText
                        )
                        Text(
                            text = "${CategoryColorPalette.size} shades",
                            style = MaterialTheme.typography.labelSmall,
                            color = vyaya.mutedText
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CategoryColorPalette.forEach { hex ->
                            val color = parseHexColor(hex)
                            val isSelected = hex.equals(selectedColor, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { selectedColor = hex }
                                    .testTag("color_swatch_${hex.removePrefix("#")}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (isSelected) 36.dp else 30.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(
                                            width = if (isSelected) 2.5.dp else 0.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = "Selected color",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Categorized icon library (61 icons)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Icon",
                            style = MaterialTheme.typography.labelMedium,
                            color = vyaya.mutedText
                        )
                        Text(
                            text = "${filteredIcons.size} icons",
                            style = MaterialTheme.typography.labelSmall,
                            color = vyaya.mutedText
                        )
                    }

                    // Group filter chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconGroup.entries.forEach { group ->
                            val active = group == selectedGroup
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (active) previewColor.copy(alpha = 0.18f) else vyaya.subtleSurface,
                                border = BorderStroke(
                                    width = if (active) 1.dp else 0.dp,
                                    color = if (active) previewColor else Color.Transparent
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { selectedGroup = group }
                                    .testTag("icon_group_${group.name.lowercase()}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = group.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                        ),
                                        color = if (active) previewColor else vyaya.mutedText
                                    )
                                }
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filteredIcons.forEach { catIcon ->
                            val isSelected = catIcon.key == selectedIconKey
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) previewColor.copy(alpha = 0.2f) else vyaya.subtleSurface,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 0.dp,
                                    color = if (isSelected) previewColor else Color.Transparent
                                ),
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedIconKey = catIcon.key }
                                    .testTag("icon_option_${catIcon.key}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = catIcon.icon,
                                        contentDescription = catIcon.label,
                                        tint = if (isSelected) previewColor else vyaya.mutedText,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Income-friendly",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Prioritize for income entries",
                            style = MaterialTheme.typography.bodySmall,
                            color = vyaya.mutedText
                        )
                    }
                    Switch(
                        checked = isIncomeFriendly,
                        onCheckedChange = { isIncomeFriendly = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.length < 2) {
                        error = "Enter at least 2 characters."
                    } else {
                        onCreate(trimmed, selectedIconKey, selectedColor, isIncomeFriendly)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("create_category_confirm_button")
            ) {
                Text(if (isEditing) "Save" else "Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
