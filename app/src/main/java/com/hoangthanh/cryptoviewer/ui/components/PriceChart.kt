package com.hoangthanh.cryptoviewer.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
                    modifier = Modifier.fillMaxSize().padding(bottom = 20.dp)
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
        val paddingLeft  = 52f
        val paddingRight = 8f
        val paddingTop   = 8f
        val paddingBot   = 0f

        val w = size.width - paddingLeft - paddingRight
        val h = size.height - paddingTop - paddingBot

        val minP = points.minOf { it.price }
        val maxP = points.maxOf { it.price }
        val range = (maxP - minP).coerceAtLeast(0.0001f)

        fun xOf(i: Int) = paddingLeft + (i.toFloat() / (points.size - 1)) * w
        fun yOf(p: Float) = paddingTop + h - ((p - minP) / range) * h

        // Grid lines
        for (i in 0..3) {
            val y = paddingTop + (i.toFloat() / 3) * h
            drawLine(
                color = gridColor,
                start = Offset(paddingLeft, y),
                end = Offset(size.width - paddingRight, y),
                strokeWidth = 0.5.dp.toPx()
            )
            val price = maxP - (i.toFloat() / 3) * range
            val label = formatPrice(price)
            val measured = textMeasurer.measure(
                label,
                style = TextStyle(fontSize = 9.sp, color = labelColor)
            )
            drawText(measured, topLeft = Offset(0f, y - measured.size.height / 2f))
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
            lineTo(xOf(visible.size - 1), paddingTop + h)
            lineTo(xOf(0), paddingTop + h)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.2f), Color.Transparent),
                startY = paddingTop,
                endY = paddingTop + h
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

        // X-axis date labels
        if (visible.isNotEmpty()) {
            val fmt = SimpleDateFormat("MM/dd", Locale.getDefault())
            val startLabel = fmt.format(Date(visible.first().timestamp))
            val endLabel = fmt.format(Date(visible.last().timestamp))

            val startM = textMeasurer.measure(startLabel, TextStyle(fontSize = 9.sp, color = labelColor))
            val endM = textMeasurer.measure(endLabel, TextStyle(fontSize = 9.sp, color = labelColor))

            drawText(startM, topLeft = Offset(paddingLeft, size.height - startM.size.height))
            drawText(endM, topLeft = Offset(size.width - paddingRight - endM.size.width, size.height - endM.size.height))
        }
    }
}

private fun formatPrice(price: Float): String {
    return when {
        price >= 1_000 -> "$${"%,.0f".format(price)}"
        price >= 1     -> "$%.2f".format(price)
        else           -> "$%.4f".format(price)
    }
}
