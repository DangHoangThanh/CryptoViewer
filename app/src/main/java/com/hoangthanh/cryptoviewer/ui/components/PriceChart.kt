package com.hoangthanh.cryptoviewer.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hoangthanh.cryptoviewer.data.model.ChartPoint
import com.hoangthanh.cryptoviewer.data.model.ChartUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PriceChart(
    chartState: ChartUiState,
    isPositive: Boolean,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        when (chartState) {
            is ChartUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(32.dp),
                    strokeWidth = 2.dp,
                    color = lineColor
                )
            }
            is ChartUiState.Error -> {
                // Silent — error shown in parent
            }
            is ChartUiState.Success -> {
                AnimatedLineChart(
                    points = chartState.points,
                    lineColor = lineColor,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun AnimatedLineChart(
    points: List<ChartPoint>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    if (points.size < 2) return

    val progress = remember { Animatable(0f) }
    LaunchedEffect(points) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(700))
    }

    val textMeasurer = rememberTextMeasurer()
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Canvas(modifier = modifier) {
        val leftOffset   = 50.dp.toPx()
        val rightOffset  = 16.dp.toPx()
        val topOffset    = 8.dp.toPx()
        val bottomOffset = 32.dp.toPx()

        val w = size.width - leftOffset - rightOffset
        val h = size.height - topOffset - bottomOffset

        val minP = points.minOf { it.price }
        val maxP = points.maxOf { it.price }
        val range = (maxP - minP).coerceAtLeast(0.0001f)

        fun xOf(i: Int) = leftOffset + (i.toFloat() / (points.size - 1)) * w
        fun yOf(p: Float) = topOffset + h - ((p - minP) / range) * h

        // Horizontal Grid lines (Y-axis)
        for (i in 0..3) {
            val y = topOffset + (i.toFloat() / 3) * h
            drawLine(
                color = gridColor,
                start = Offset(leftOffset, y),
                end = Offset(size.width - rightOffset, y),
                strokeWidth = 0.5.dp.toPx()
            )
            val price = maxP - (i.toFloat() / 3) * range
            val label = formatPrice(price)
            val measured = textMeasurer.measure(
                label,
                style = TextStyle(fontSize = 10.sp, color = labelColor)
            )
            // Position text relative to the grid line, ensuring it stays within leftOffset
            drawText(
                measured, 
                topLeft = Offset(leftOffset - measured.size.width - 8.dp.toPx(), y - measured.size.height / 2f)
            )
        }

        // Vertical Grid lines & X-axis Labels
        val verticalSteps = 4
        val fmt = SimpleDateFormat("MM/dd", Locale.getDefault())
        for (i in 0 until verticalSteps) {
            val fraction = i.toFloat() / (verticalSteps - 1)
            val x = leftOffset + fraction * w
            
            // Fainter vertical grid lines
            drawLine(
                color = gridColor.copy(alpha = 0.3f),
                start = Offset(x, topOffset),
                end = Offset(x, topOffset + h),
                strokeWidth = 0.5.dp.toPx()
            )

            // Date labels
            val pointIndex = (fraction * (points.size - 1)).toInt()
            if (pointIndex in points.indices) {
                val label = fmt.format(Date(points[pointIndex].timestamp))
                val measured = textMeasurer.measure(label, TextStyle(fontSize = 10.sp, color = labelColor))
                drawText(
                    measured,
                    topLeft = Offset(x - measured.size.width / 2f, topOffset + h + 8.dp.toPx())
                )
            }
        }

        val count = (points.size * progress.value).toInt().coerceAtLeast(2)
        val visible = points.take(count)

        // Fill
        val fillPath = Path().apply {
            moveTo(xOf(0), yOf(visible[0].price))
            for (i in 1 until visible.size) {
                val cx = (xOf(i - 1) + xOf(i)) / 2f
                cubicTo(cx, yOf(visible[i - 1].price), cx, yOf(visible[i].price), xOf(i), yOf(visible[i].price))
            }
            lineTo(xOf(visible.size - 1), topOffset + h)
            lineTo(xOf(0), topOffset + h)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.2f), Color.Transparent),
                startY = topOffset,
                endY = topOffset + h
            )
        )

        // Line
        val linePath = Path().apply {
            moveTo(xOf(0), yOf(visible[0].price))
            for (i in 1 until visible.size) {
                val cx = (xOf(i - 1) + xOf(i)) / 2f
                cubicTo(cx, yOf(visible[i - 1].price), cx, yOf(visible[i].price), xOf(i), yOf(visible[i].price))
            }
        }
        drawPath(linePath, color = lineColor, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))

        // End dot
        val lastX = xOf(visible.size - 1)
        val lastY = yOf(visible.last().price)
        drawCircle(Color.White, 5.dp.toPx(), Offset(lastX, lastY))
        drawCircle(lineColor, 3.5.dp.toPx(), Offset(lastX, lastY))
    }
}

private fun formatPrice(price: Float): String {
    return when {
        price >= 1_000 -> "$${"%,.0f".format(price)}"
        price >= 1     -> "$%.2f".format(price)
        else           -> "$%.4f".format(price)
    }
}
