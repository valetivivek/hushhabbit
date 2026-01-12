package com.hushhabbit.core.presentation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector

object IconRegistry {

    private val iconMap: Map<String, ImageVector> = mapOf(
        "star" to Icons.Default.Star,
        "check_circle" to Icons.Default.CheckCircle,
        "date_range" to Icons.Default.DateRange,
        "fitness_center" to Icons.Default.FitnessCenter,
        "directions_run" to Icons.AutoMirrored.Filled.DirectionsRun,
        "self_improvement" to Icons.Default.SelfImprovement,
        "water_drop" to Icons.Default.WaterDrop,
        "local_drink" to Icons.Default.LocalDrink,
        "bedtime" to Icons.Default.Bedtime,
        "book" to Icons.Default.Book,
        "work" to Icons.Default.Work,
        "restaurant" to Icons.Default.Restaurant,
        "medication" to Icons.Default.Medication,
        "spa" to Icons.Default.Spa,
        "pool" to Icons.Default.Pool,
        "notifications" to Icons.Default.Notifications
    )

    fun getIcon(key: String): ImageVector {
        return iconMap[key] ?: Icons.Default.Star
    }

    fun getAllIcons(): List<Pair<String, ImageVector>> {
        return iconMap.toList()
    }
    
    // Default icon key for new goals
    const val DEFAULT_ICON_KEY = "star"
}
