package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryTeal

data class DailyCount(
    val dayLabel: String,
    val count: Int
)

@Composable
fun DailyActivityChart(
    dailyCounts: List<DailyCount>,
    modifier: Modifier = Modifier
) {
    val maxCount = (dailyCounts.maxOfOrNull { it.count } ?: 10).coerceAtLeast(5)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("activity_chart"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "نمودار مطالعه روزانه (۷ روز اخیر)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF1F2937)
                )

                Text(
                    text = "مجموع: ${dailyCounts.sumOf { it.count }} کارت",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = SecondaryTeal
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Canvas Bar Chart
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val barWidth = 28.dp.toPx()
                val spaceBetween = (canvasWidth - (barWidth * dailyCounts.size)) / (dailyCounts.size + 1)

                dailyCounts.forEachIndexed { index, item ->
                    val barHeight = (item.count.toFloat() / maxCount) * (canvasHeight - 20.dp.toPx())
                    val x = spaceBetween + index * (barWidth + spaceBetween)
                    val y = canvasHeight - barHeight

                    // Draw bar background track
                    drawRoundRect(
                        color = Color(0xFFE8EAF6),
                        topLeft = Offset(x, 0f),
                        size = Size(barWidth, canvasHeight),
                        cornerRadius = CornerRadius(12f, 12f)
                    )

                    // Draw actual value bar
                    if (barHeight > 0) {
                        drawRoundRect(
                            color = PrimaryIndigo,
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // X-Axis Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                dailyCounts.forEach { item ->
                    Text(
                        text = item.dayLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B7280)
                    )
                }
            }
        }
    }
}
