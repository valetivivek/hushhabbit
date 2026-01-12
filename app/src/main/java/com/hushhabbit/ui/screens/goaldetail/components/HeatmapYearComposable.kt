package com.hushhabbit.ui.screens.goaldetail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hushhabbit.core.presentation.DayStatus
import com.hushhabbit.ui.theme.DangerColor
import com.hushhabbit.ui.theme.NeutralColor
import com.hushhabbit.ui.theme.SuccessColor
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun HeatmapYearComposable(
    history: Map<LocalDate, DayStatus>,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val startDate = today.minusMonths(6)
    
    Column(modifier = modifier.fillMaxWidth()) {
        // Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Less",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(8.dp))
            
            listOf(
                NeutralColor.copy(alpha = 0.2f),
                SuccessColor.copy(alpha = 0.3f),
                SuccessColor.copy(alpha = 0.6f),
                SuccessColor
            ).forEach { color ->
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(color)
                )
                Spacer(Modifier.width(4.dp))
            }
            
            Text(
                text = "More",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Spacer(Modifier.height(16.dp))
        
        // Month labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            var currentMonth = startDate.month
            val months = mutableListOf<String>()
            var iterDate = startDate
            
            while (!iterDate.isAfter(today)) {
                if (iterDate.month != currentMonth || iterDate == startDate) {
                    months.add(iterDate.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()))
                    currentMonth = iterDate.month
                }
                iterDate = iterDate.plusWeeks(1)
            }
            
            months.take(6).forEach { month ->
                Text(
                    text = month,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        
        Spacer(Modifier.height(8.dp))
        
        // Heatmap grid (7 rows = days of week, columns = weeks)
        val weeksCount = ((today.toEpochDay() - startDate.toEpochDay()) / 7).toInt() + 1
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            repeat(weeksCount.coerceAtMost(26)) { weekIndex ->
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    repeat(7) { dayOfWeek ->
                        val date = startDate.plusWeeks(weekIndex.toLong()).plusDays(dayOfWeek.toLong())
                        
                        val cellColor = when {
                            date.isAfter(today) -> Color.Transparent
                            history[date] == DayStatus.COMPLETED -> SuccessColor
                            history[date] == DayStatus.SKIPPED -> DangerColor.copy(alpha = 0.7f)
                            else -> NeutralColor.copy(alpha = 0.15f)
                        }
                        
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(2.dp))
                                .background(cellColor)
                        )
                    }
                }
            }
        }
        
        Spacer(Modifier.height(12.dp))
        
        // Stats summary
        val completedCount = history.count { it.value == DayStatus.COMPLETED }
        val totalDays = ((today.toEpochDay() - startDate.toEpochDay()) + 1).toInt()
        val percentage = if (totalDays > 0) (completedCount * 100) / totalDays else 0
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$completedCount days completed",
                style = MaterialTheme.typography.bodySmall,
                color = SuccessColor,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "$percentage% success rate",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
