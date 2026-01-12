package com.hushhabbit.ui.screens.goaldetail.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hushhabbit.core.presentation.DayStatus
import com.hushhabbit.ui.theme.NeutralColor
import com.hushhabbit.ui.theme.SuccessColor
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

/**
 * Modern weekly progress view showing current week with clear day states
 */
@Composable
fun WeeklyProgressChart(
    history: Map<LocalDate, DayStatus>,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    
    // Get days of current week
    val weekDays = (0..6).map { offset ->
        val date = weekStart.plusDays(offset.toLong())
        val status = history[date]
        val isToday = date == today
        val isFuture = date.isAfter(today)
        DayData(
            date = date,
            dayName = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(1),
            status = status,
            isToday = isToday,
            isFuture = isFuture
        )
    }
    
    // Calculate week stats
    val completedThisWeek = weekDays.count { it.status == DayStatus.COMPLETED }
    val totalDaysPassed = weekDays.count { !it.isFuture }
    val percentage = if (totalDaysPassed > 0) (completedThisWeek * 100) / totalDaysPassed else 0
    
    Column(modifier = modifier) {
        // Week Stats Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "This Week",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$completedThisWeek/$totalDaysPassed",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "completed",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        Spacer(Modifier.height(16.dp))
        
        // Progress Bar
        val animatedProgress by animateFloatAsState(
            targetValue = percentage / 100f,
            animationSpec = tween(500),
            label = "progress"
        )
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        if (percentage >= 70) SuccessColor
                        else if (percentage >= 40) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                    )
            )
        }
        
        Spacer(Modifier.height(20.dp))
        
        // Days Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            weekDays.forEach { day ->
                DayCircle(day = day)
            }
        }
        
        Spacer(Modifier.height(16.dp))
        
        // Motivational Message
        val message = when {
            percentage >= 100 -> "Perfect week! 🎉"
            percentage >= 70 -> "Great progress!"
            percentage >= 40 -> "Keep it up!"
            completedThisWeek > 0 -> "Good start!"
            else -> "Start your week strong"
        }
        
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DayCircle(day: DayData) {
    val primaryColor = MaterialTheme.colorScheme.primary
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Day name
        Text(
            text = day.dayName,
            style = MaterialTheme.typography.labelSmall,
            color = if (day.isToday) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal
        )
        
        Spacer(Modifier.height(6.dp))
        
        // Circle with status
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    when {
                        day.status == DayStatus.COMPLETED -> SuccessColor
                        day.status == DayStatus.SKIPPED -> NeutralColor
                        day.isToday -> Color.Transparent
                        day.isFuture -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                )
                .then(
                    if (day.isToday && day.status == null) {
                        Modifier.border(2.dp, primaryColor, CircleShape)
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                day.status == DayStatus.COMPLETED -> {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                day.status == DayStatus.SKIPPED -> {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
                day.isToday -> {
                    Text(
                        text = day.date.dayOfMonth.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                }
                !day.isFuture -> {
                    // Missed day - show small dot
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    )
                }
            }
        }
    }
}

private data class DayData(
    val date: LocalDate,
    val dayName: String,
    val status: DayStatus?,
    val isToday: Boolean,
    val isFuture: Boolean
)
