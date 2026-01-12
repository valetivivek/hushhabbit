package com.hushhabbit.ui.screens.creategoal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hushhabbit.core.haptics.rememberHaptics
import com.hushhabbit.core.presentation.IconRegistry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGoalScreen(
    onNavigateBack: () -> Unit,
    padding: PaddingValues,
    viewModel: CreateGoalViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val scrollState = rememberScrollState()
    var showTimePicker by remember { mutableStateOf(false) }
    var editingTimeIndex by remember { mutableIntStateOf(-1) }
    val primaryColor = MaterialTheme.colorScheme.primary
    val haptics = rememberHaptics()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onNavigateBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        
        // Header with title and save button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (state.isEditMode) "Edit Goal" else "Create Goal",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            
            IconButton(onClick = { 
                haptics.success()
                viewModel.onSave() 
            }) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Save",
                    tint = primaryColor
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        state.error?.let { error ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(error, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.weight(1f))
                    IconButton(onClick = viewModel::clearError) {
                        Icon(Icons.Default.Close, "Dismiss")
                    }
                }
            }
        }

        // Icon + Name Row (like the wireframe)
        var showIconPicker by remember { mutableStateOf(false) }
        
        Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Selected Icon (tappable to change)
                val currentIcon = IconRegistry.getIcon(state.iconKey)
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(primaryColor)
                        .clickable { 
                            haptics.tick()
                            showIconPicker = true 
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = currentIcon,
                        contentDescription = "Selected icon",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                
                // Goal name field
                OutlinedTextField(
                    value = state.name,
                    onValueChange = viewModel::onNameChange,
                    label = { Text("Goal Name") },
                    placeholder = { Text("e.g., Drink water...") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
            }
            
            // Icon Picker Dialog
            if (showIconPicker) {
                AlertDialog(
                    onDismissRequest = { showIconPicker = false },
                    confirmButton = {},
                    title = { Text("Choose Icon", fontWeight = FontWeight.Bold) },
                    text = {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(IconRegistry.getAllIcons()) { (key, icon) ->
                                val isSelected = state.iconKey == key
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) primaryColor else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { 
                                            haptics.tick()
                                            viewModel.onIconChange(key)
                                            showIconPicker = false
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = key,
                                        tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))

            SectionCard(title = "Schedule") {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Notifications toggle (now at top)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NotificationsActive, null, tint = primaryColor, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text("Reminders", fontWeight = FontWeight.Medium)
                        }
                        Switch(
                            checked = state.notificationsEnabled,
                            onCheckedChange = { enabled ->
                                haptics.toggle(enabled)
                                viewModel.onNotificationsToggle(enabled)
                            }
                        )
                    }
                    
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                    
                    // Days selector (now at bottom)
                    Column {
                        Text(
                            "Repeat on",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            state.daysOfWeek.forEach { uiDay ->
                                DayChip(
                                    day = uiDay.displayName.first().toString(),
                                    isSelected = uiDay.isSelected,
                                    primaryColor = primaryColor,
                                    onClick = { 
                                        haptics.tick()
                                        viewModel.onDayToggle(uiDay.dayOfWeek) 
                                    }
                                )
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))

            SectionCard(title = "Reminder Times") {
                Column {
                    state.times.forEachIndexed { index, time ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptics.tick()
                                    editingTimeIndex = index
                                    showTimePicker = true
                                }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = time.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    Icons.Default.Edit,
                                    "Edit",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(onClick = { 
                                haptics.tick()
                                viewModel.onTimeRemove(index) 
                            }) {
                                Icon(Icons.Default.Close, "Remove", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        if (index < state.times.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        }
                    }
                    
                    if (state.times.size < 5) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                haptics.tick()
                                editingTimeIndex = -1
                                showTimePicker = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("+ Add Time")
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = state.notes,
                onValueChange = viewModel::onNotesChange,
                label = { Text("Notes (Optional)") },
                placeholder = { Text("Any additional notes...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(16.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { 
                    haptics.success()
                    viewModel.onSave() 
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    if (state.isEditMode) "Save Changes" else "Create Goal", 
                    style = MaterialTheme.typography.titleMedium, 
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))

        if (showTimePicker) {
            val currentTime = if (editingTimeIndex >= 0 && editingTimeIndex < state.times.size) {
                state.times[editingTimeIndex]
            } else null
            
            val timePickerState = rememberTimePickerState(
                initialHour = currentTime?.hour ?: 9,
                initialMinute = currentTime?.minute ?: 0
            )
            
            AlertDialog(
                onDismissRequest = { showTimePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        haptics.click()
                        if (editingTimeIndex >= 0) {
                            viewModel.onTimeUpdate(editingTimeIndex, timePickerState.hour, timePickerState.minute)
                        } else {
                            viewModel.onTimeAdd(timePickerState.hour, timePickerState.minute)
                        }
                        showTimePicker = false
                        editingTimeIndex = -1
                    }) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { 
                        showTimePicker = false
                        editingTimeIndex = -1
                    }) {
                        Text("Cancel")
                    }
                },
                text = {
                    TimePicker(state = timePickerState)
                }
            )
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Box(modifier = Modifier.padding(16.dp)) { content() }
        }
    }
}

@Composable
private fun DayChip(day: String, isSelected: Boolean, primaryColor: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (isSelected) primaryColor else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outline,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day,
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
