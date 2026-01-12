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
import com.hushhabbit.core.presentation.DayStatus
import com.hushhabbit.ui.theme.DangerColor
import com.hushhabbit.ui.theme.SuccessColor
import java.time.LocalDate

@Composable
fun SimpleHeatmap(
    history: Map<LocalDate, DayStatus>,
    primaryColor: Color,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val weeksToShow = 12
    
    Column(modifier = modifier.fillMaxWidth()) {
        // Grid - 7 rows (days) x 12 columns (weeks)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            repeat(weeksToShow) { weekOffset ->
                val weekStart = today.minusWeeks((weeksToShow - 1 - weekOffset).toLong())
                    .minusDays(today.dayOfWeek.value.toLong() % 7)
                
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    repeat(7) { dayIndex ->
                        val date = weekStart.plusDays(dayIndex.toLong())
                        val status = history[date]
                        
                        val cellColor = when {
                            date.isAfter(today) -> Color.Transparent
                            status == DayStatus.COMPLETED -> SuccessColor
                            status == DayStatus.SKIPPED -> DangerColor.copy(alpha = 0.6f)
                            date.isBefore(today) || date == today -> MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                            else -> Color.Transparent
                        }
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(2.dp))
                                .background(cellColor)
                        )
                    }
                }
            }
        }
        
        Spacer(Modifier.height(12.dp))
        
        // Stats
        val completed = history.count { it.value == DayStatus.COMPLETED }
        val total = history.size
        val rate = if (total > 0) (completed * 100) / total else 0
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(SuccessColor)
                )
                Spacer(Modifier.width(6.dp))
                Text("$completed days", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            }
            Text("$rate% success", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
