package com.example.stockplatform.ui.screens.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.geometry.Offset
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StockChart(timeSeries: List<com.example.stockplatform.domain.model.TimeSeriesDataPoint>,
               timeRange: com.example.stockplatform.ui.screens.product.TimeRange) {
    if (timeSeries.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No chart data available",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
        return
    }

    // Calculate price change for color determination
    val firstPrice = timeSeries.first().close
    val lastPrice = timeSeries.last().close
    val isPositive = lastPrice >= firstPrice
    val lineColor = if (isPositive) Color(0xFF2E7D32) else Color(0xFFC62828)
    val fillColor = if (isPositive) Color(0x402E7D32) else Color(0x40C62828)

    // Get min and max values for scaling
    val minPrice = timeSeries.minOf { it.close }
    val maxPrice = timeSeries.maxOf { it.close }

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Simple line chart implementation using Canvas
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                if (timeSeries.size < 2) return@Canvas

                val width = size.width
                val height = size.height
                val padding = 16.dp.toPx()

                val xStep = (width - 2f * padding) / (timeSeries.size - 1f)
                val yScale = (height - 2f * padding) / (maxPrice - minPrice)

                // Draw filled area under line
                val path = Path().apply {
                    moveTo(padding, height - padding)

                    timeSeries.forEachIndexed { index, dataPoint ->
                        val x = padding + index * xStep
                        val y = height - padding - (dataPoint.close - minPrice) * yScale

                        if (index == 0) {
                            moveTo(x.toFloat(), y.toFloat())
                        } else {
                            lineTo(x.toFloat(), y.toFloat())
                        }
                    }

                    lineTo(padding + (timeSeries.size - 1) * xStep, height - padding)
                    close()
                }

                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        colors = listOf(fillColor, Color.Transparent),
                        startY = height - padding,
                        endY = 0f
                    )
                )

                // Draw line
                val linePath = Path().apply {
                    timeSeries.forEachIndexed { index, dataPoint ->
                        val x = padding + index * xStep
                        val y = height - padding - (dataPoint.close - minPrice) * yScale

                        if (index == 0) {
                            moveTo(x.toFloat(), y.toFloat())
                        } else {
                            lineTo(x.toFloat(), y.toFloat())
                        }
                    }
                }

                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Draw current price indicator
                val lastPoint = timeSeries.last()
                val lastX = padding + (timeSeries.size - 1) * xStep
                val lastY = height - padding - (lastPoint.close - minPrice) * yScale

                drawCircle(
                    color = lineColor,
                    radius = 6.dp.toPx(),
                    center = Offset(lastX.toFloat(), lastY.toFloat())
                )
            }

            // Current price label
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Text(
                    text = "$${String.format("%.2f", timeSeries.last().close)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// Helper function to format timestamp based on time range
private fun formatTimestamp(timestamp: Long, timeRange: TimeRange): String {
    val date = Date(timestamp)
    return when (timeRange) {
        TimeRange.ONE_DAY -> SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
        TimeRange.ONE_WEEK -> SimpleDateFormat("EEE", Locale.getDefault()).format(date)
        TimeRange.ONE_MONTH -> SimpleDateFormat("MMM dd", Locale.getDefault()).format(date)
        TimeRange.THREE_MONTHS -> SimpleDateFormat("MMM dd", Locale.getDefault()).format(date)
        TimeRange.SIX_MONTHS -> SimpleDateFormat("MMM", Locale.getDefault()).format(date)
        TimeRange.ONE_YEAR -> SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(date)
    }
}

// TimeRange enum
enum class TimeRange(val displayName: String) {
    ONE_DAY("1D"),
    ONE_WEEK("1W"),
    ONE_MONTH("1M"),
    THREE_MONTHS("3M"),
    SIX_MONTHS("6M"),
    ONE_YEAR("1Y")
}

// Data classes
data class TimeSeriesDataPoint(
    val timestamp: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Long
)