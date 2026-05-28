package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.Habit
import com.example.data.HabitType

import android.app.TimePickerDialog
import androidx.compose.ui.platform.LocalContext
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHabitBottomSheet(
    categories: List<com.example.data.HabitCategory>,
    onAddCategory: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: (Habit) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    var name by remember { mutableStateOf("") }
    var emoji by remember { mutableStateOf("💧") }
    var colorHex by remember { mutableStateOf("00D4FF") }
    var type by remember { mutableStateOf(HabitType.CHECKBOX) }
    var targetValue by remember { mutableStateOf("") }
    var xpReward by remember { mutableStateOf(10f) }
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }
    var expandedCategory by remember { mutableStateOf(false) }
    var showNewCategoryDialog by remember { mutableStateOf(false) }
    var reminderEnabled by remember { mutableStateOf(false) }
    var reminderHour by remember { mutableStateOf(8) }
    var reminderMinute by remember { mutableStateOf(0) }
    val context = LocalContext.current

    if (showNewCategoryDialog) {
        var newCatName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewCategoryDialog = false },
            title = { Text("New Category") },
            text = {
                OutlinedTextField(
                    value = newCatName,
                    onValueChange = { newCatName = it },
                    label = { Text("Category Name") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newCatName.isNotBlank()) {
                        onAddCategory(newCatName)
                    }
                    showNewCategoryDialog = false
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showNewCategoryDialog = false }) { Text("Cancel") }
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Create New Habit", style = MaterialTheme.typography.titleLarge)
            
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Habit Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Category: ")
                Spacer(modifier = Modifier.width(8.dp))
                ExposedDropdownMenuBox(expanded = expandedCategory, onExpandedChange = { expandedCategory = !expandedCategory }) {
                    OutlinedTextField(
                        value = categories.find { it.id == selectedCategoryId }?.name ?: "None",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                        modifier = Modifier.menuAnchor().weight(1f)
                    )
                    ExposedDropdownMenu(expanded = expandedCategory, onDismissRequest = { expandedCategory = false }) {
                        DropdownMenuItem(
                            text = { Text("None") },
                            onClick = {
                                selectedCategoryId = null
                                expandedCategory = false
                            }
                        )
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name) },
                                onClick = {
                                    selectedCategoryId = cat.id
                                    expandedCategory = false
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("+ Add New Category") },
                            onClick = {
                                expandedCategory = false
                                showNewCategoryDialog = true
                            }
                        )
                    }
                }
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Emoji: ")
                OutlinedTextField(
                    value = emoji,
                    onValueChange = { if (it.length <= 2) emoji = it },
                    modifier = Modifier.width(80.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text("Type: ")
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = type.name,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        HabitType.values().forEach { habitType ->
                            DropdownMenuItem(
                                text = { Text(habitType.name) },
                                onClick = {
                                    type = habitType
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
            
            if (type != HabitType.CHECKBOX) {
                OutlinedTextField(
                    value = targetValue,
                    onValueChange = { targetValue = it },
                    label = { Text("Target Value") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            Column {
                Text("XP Reward: ${xpReward.toInt()}")
                Slider(
                    value = xpReward,
                    onValueChange = { xpReward = it },
                    valueRange = 5f..50f,
                    steps = 9
                )
            }
            
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(androidx.compose.material.icons.Icons.Default.Notifications, contentDescription = null, tint = com.example.ui.theme.AccentPink)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enable Reminder")
                }
                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { reminderEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = com.example.ui.theme.AccentPink, checkedTrackColor = com.example.ui.theme.AccentPink.copy(alpha = 0.5f))
                )
            }

            if (reminderEnabled) {
                val timeText = String.format("%02d:%02d", reminderHour, reminderMinute)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable {
                    TimePickerDialog(context, { _, hourOfDay, minute ->
                        reminderHour = hourOfDay
                        reminderMinute = minute
                    }, reminderHour, reminderMinute, false).show()
                }.padding(vertical = 8.dp)) {
                    Text("Reminder Time: ")
                    Text(timeText, color = com.example.ui.theme.AccentCyan, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            }
            
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            Habit(
                                name = name,
                                emoji = emoji,
                                colorHex = colorHex,
                                type = type,
                                targetValue = targetValue.toFloatOrNull(),
                                xpReward = xpReward.toInt(),
                                frequency = "Daily",
                                scheduledDays = 127, // all days
                                categoryId = selectedCategoryId,
                                reminderEnabled = reminderEnabled,
                                reminderHour = if (reminderEnabled) reminderHour else null,
                                reminderMinute = if (reminderEnabled) reminderMinute else null
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.AccentPink),
                enabled = name.isNotBlank()
            ) {
                Text("Save Habit", color = Color.White)
            }
        }
    }
}
