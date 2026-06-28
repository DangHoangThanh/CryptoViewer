package com.hoangthanh.cryptoviewer.ui.theme

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

object FormatUtils {

    private val usdFormat = NumberFormat.getCurrencyInstance(Locale.US)
    private val compactFormat = NumberFormat.getNumberInstance(Locale.US)

    fun formatPrice(price: Double): String {
        return when {
            price >= 1_000 -> usdFormat.apply { maximumFractionDigits = 0 }.format(price)
            price >= 1     -> usdFormat.apply { maximumFractionDigits = 2 }.format(price)
            price >= 0.01  -> usdFormat.apply { maximumFractionDigits = 4 }.format(price)
            else           -> usdFormat.apply { maximumFractionDigits = 6 }.format(price)
        }
    }

    fun formatMarketCap(value: Double): String {
        return when {
            value >= 1_000_000_000_000 -> "${"%.2f".format(value / 1_000_000_000_000)}T"
            value >= 1_000_000_000     -> "${"%.2f".format(value / 1_000_000_000)}B"
            value >= 1_000_000         -> "${"%.2f".format(value / 1_000_000)}M"
            else                       -> compactFormat.format(value)
        }
    }

    fun formatSupply(value: Double, symbol: String): String {
        return when {
            value >= 1_000_000_000 -> "${"%.2f".format(value / 1_000_000_000)}B $symbol"
            value >= 1_000_000     -> "${"%.2f".format(value / 1_000_000)}M $symbol"
            value >= 1_000         -> "${"%.2f".format(value / 1_000)}K $symbol"
            else                   -> "${compactFormat.format(value)} $symbol"
        }
    }

    fun formatPercent(value: Double): String {
        val prefix = if (value >= 0) "+" else ""
        return "$prefix${"%.2f".format(value)}%"
    }

    fun formatPriceChange(value: Double): String {
        val prefix = if (value >= 0) "+" else "-"
        return "$prefix${formatPrice(abs(value))}"
    }
}
