package com.hushhabbit.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hushhabbit.ui.theme.AppTheme
import com.hushhabbit.ui.theme.getThemeDisplayName

@Composable
fun SettingsScreen(
    padding: PaddingValues,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val currentTheme by viewModel.currentTheme.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(Modifier.height(32.dp))
        
        // Appearance Section
        SectionHeader(icon = Icons.Default.Palette, title = "Theme")
        
        Spacer(Modifier.height(12.dp))
        
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                // Light Themes
                Text(
                    "Light Themes",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
                
                ThemeItem(
                    name = getThemeDisplayName(AppTheme.ZEN),
                    description = "Warm minimal",
                    icon = Icons.Default.LightMode,
                    isSelected = currentTheme == AppTheme.ZEN,
                    onClick = { viewModel.setTheme(AppTheme.ZEN) }
                )
                
                ThemeItem(
                    name = getThemeDisplayName(AppTheme.SAGE_STONE),
                    description = "Natural green",
                    icon = Icons.Default.LightMode,
                    isSelected = currentTheme == AppTheme.SAGE_STONE,
                    onClick = { viewModel.setTheme(AppTheme.SAGE_STONE) }
                )
                
                ThemeItem(
                    name = getThemeDisplayName(AppTheme.DUSTY_ROSE),
                    description = "Soft pink",
                    icon = Icons.Default.LightMode,
                    isSelected = currentTheme == AppTheme.DUSTY_ROSE,
                    onClick = { viewModel.setTheme(AppTheme.DUSTY_ROSE) }
                )
                
                ThemeItem(
                    name = getThemeDisplayName(AppTheme.OCEAN_MIST),
                    description = "Cool blue-green",
                    icon = Icons.Default.LightMode,
                    isSelected = currentTheme == AppTheme.OCEAN_MIST,
                    onClick = { viewModel.setTheme(AppTheme.OCEAN_MIST) }
                )
                
                ThemeItem(
                    name = getThemeDisplayName(AppTheme.TERRACOTTA_DUSK),
                    description = "Warm earth",
                    icon = Icons.Default.LightMode,
                    isSelected = currentTheme == AppTheme.TERRACOTTA_DUSK,
                    onClick = { viewModel.setTheme(AppTheme.TERRACOTTA_DUSK) }
                )
                
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                )
                
                // Dark Theme
                Text(
                    "Dark Theme",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
                
                ThemeItem(
                    name = getThemeDisplayName(AppTheme.MIDNIGHT_INK),
                    description = "Deep dark with gold",
                    icon = Icons.Default.DarkMode,
                    isSelected = currentTheme == AppTheme.MIDNIGHT_INK,
                    onClick = { viewModel.setTheme(AppTheme.MIDNIGHT_INK) }
                )
            }
        }
        
        Spacer(Modifier.height(32.dp))
        
        // Streak Freeze Section
        SectionHeader(icon = Icons.Default.AcUnit, title = "Streak Protection")
        
        Spacer(Modifier.height(12.dp))
        
        val streakFreezeStatus by viewModel.streakFreezeStatus.collectAsState()
        
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Streak Freeze",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Protect your streak once per month",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = streakFreezeStatus.enabled,
                        onCheckedChange = { viewModel.setStreakFreezeEnabled(it) }
                    )
                }
                
                if (streakFreezeStatus.enabled) {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                    Spacer(Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Status this month",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            if (streakFreezeStatus.usedThisMonth) "Used ✓" else "Available",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = if (streakFreezeStatus.usedThisMonth) 
                                MaterialTheme.colorScheme.onSurfaceVariant 
                            else 
                                MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        
        Spacer(Modifier.height(32.dp))
        
        // About Section
        SectionHeader(icon = Icons.Default.Info, title = "About")
        
        Spacer(Modifier.height(12.dp))
        
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("App Version", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("1.0.0", fontWeight = FontWeight.Medium)
                }
                
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                Spacer(Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Developer", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("HushHabbit Team", fontWeight = FontWeight.Medium)
                }
            }
        }
        
        Spacer(Modifier.height(100.dp))
    }
}

@Composable
private fun SectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icon,
            null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ThemeItem(
    name: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            null,
            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(name, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (isSelected) {
            Icon(
                Icons.Default.Check,
                null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
