package com.hoangthanh.cryptoviewer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun SparklineChart(
    prices: List<Double>,
    isPositive: Boolean,
    modifier: Modifier = Modifier,
    lineColor: Color
) {
    if (prices.size < 2) return

    Canvas(modifier = modifier) {
        val minPrice = prices.min().toFloat()
        val maxPrice = prices.max().toFloat()
        val range = (maxPrice - minPrice).coerceAtLeast(0.0001f)

        val stepX = size.width / (prices.size - 1)

        fun xOf(i: Int) = i * stepX
        fun yOf(price: Double) =
            size.height - ((price.toFloat() - minPrice) / range) * size.height

        val linePath = Path().apply {
            moveTo(xOf(0), yOf(prices[0]))
            for (i in 1 until prices.size) {
                val x0 = xOf(i - 1); val y0 = yOf(prices[i - 1])
                val x1 = xOf(i);     val y1 = yOf(prices[i])
                val cx = (x0 + x1) / 2f
                cubicTo(cx, y0, cx, y1, x1, y1)
            }
        }

        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
