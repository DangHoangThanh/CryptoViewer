package com.hoangthanh.cryptoviewer.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.hoangthanh.cryptoviewer.data.model.CoinMarket
import com.hoangthanh.cryptoviewer.ui.theme.LocalExtendedColors
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

@Composable
fun CoinListItem(
    coin: CoinMarket,
    onClick: () -> Unit
) {
    val extColors = LocalExtendedColors.current
    val change = coin.priceChangePercentage24h ?: 0.0
    val isPositive = change >= 0
    val priceColor = if (isPositive) extColors.priceUp else extColors.priceDown
    val priceBadgeBg = if (isPositive) extColors.priceUpContainer else extColors.priceDownContainer
    val sparkPrices = coin.sparklineIn7d?.price ?: emptyList()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Coin logo
        AsyncImage(
            model = coin.image,
            contentDescription = coin.name,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(16.dp))

        // Name + rank
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = coin.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${coin.symbol.uppercase()} · #${coin.marketCapRank ?: "—"}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Sparkline
        if (sparkPrices.size >= 2) {
            SparklineChart(
                prices = sparkPrices,
                isPositive = isPositive,
                lineColor = priceColor,
                modifier = Modifier
                    .size(width = 64.dp, height = 32.dp)
                    .padding(horizontal = 8.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Price + change badge
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatPrice(coin.currentPrice),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = priceBadgeBg
            ) {
                Text(
                    text = "${if (isPositive) "+" else ""}${"%.2f".format(change)}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = priceColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

fun formatPrice(price: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    return when {
        price >= 1_000 -> {
            formatter.maximumFractionDigits = 0
            formatter.format(price)
        }
        price >= 1 -> {
            formatter.maximumFractionDigits = 2
            formatter.format(price)
        }
        else -> {
            formatter.maximumFractionDigits = 6
            formatter.format(price)
        }
    }
}
