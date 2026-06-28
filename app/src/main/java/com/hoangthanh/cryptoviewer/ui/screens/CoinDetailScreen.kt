package com.hoangthanh.cryptoviewer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.hoangthanh.cryptoviewer.data.model.ChartRange
import com.hoangthanh.cryptoviewer.data.model.CoinDetail
import com.hoangthanh.cryptoviewer.data.model.CoinDetailUiState
import com.hoangthanh.cryptoviewer.ui.components.PriceChart
import com.hoangthanh.cryptoviewer.ui.components.StatCard
import com.hoangthanh.cryptoviewer.ui.components.formatPrice
import com.hoangthanh.cryptoviewer.ui.theme.LocalExtendedColors
import com.hoangthanh.cryptoviewer.viewmodel.CoinDetailViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CoinDetailScreen(
    onBack: () -> Unit,
    viewModel: CoinDetailViewModel = viewModel()
) {
    val detailState by viewModel.detailState.collectAsState()
    val chartState by viewModel.chartState.collectAsState()
    val selectedRange by viewModel.selectedRange.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                title = {
                    when (val s = detailState) {
                        is CoinDetailUiState.Success ->
                            Text(
                                text = s.detail.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                        else -> {}
                    }
                },
                actions = {
                    when (val s = detailState) {
                        is CoinDetailUiState.Success ->
                            Text(
                                text = s.detail.symbol.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(end = 16.dp)
                            )
                        else -> {}
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        when (val state = detailState) {
            is CoinDetailUiState.Loading -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is CoinDetailUiState.Error -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Failed to load", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = viewModel::loadDetail) { Text("Retry") }
                    }
                }
            }
            is CoinDetailUiState.Success -> {
                CoinDetailContent(
                    detail = state.detail,
                    chartState = chartState,
                    selectedRange = selectedRange,
                    onRangeSelected = viewModel::onRangeSelected,
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CoinDetailContent(
    detail: CoinDetail,
    chartState: com.hoangthanh.cryptoviewer.data.model.ChartUiState,
    selectedRange: ChartRange,
    onRangeSelected: (ChartRange) -> Unit,
    modifier: Modifier = Modifier
) {
    val extColors = LocalExtendedColors.current
    val usdPrice = detail.marketData.currentPrice["usd"] ?: 0.0
    val change24h = detail.marketData.priceChangePercentage24h ?: 0.0
    val isPositive = change24h >= 0
    val priceColor = if (isPositive) extColors.priceUp else extColors.priceDown

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Header: logo + price
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = detail.image.large,
                contentDescription = detail.name,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = formatPrice(usdPrice),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${if (isPositive) "▲" else "▼"} ${"%.2f".format(Math.abs(change24h))}%  today",
                    style = MaterialTheme.typography.bodyMedium,
                    color = priceColor
                )
            }
        }

        // Price chart
        PriceChart(
            chartState = chartState,
            isPositive = isPositive,
            lineColor = priceColor,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        // Range selector chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ChartRange.entries.forEach { range ->
                FilterChip(
                    selected = selectedRange == range,
                    onClick = { onRangeSelected(range) },
                    label = {
                        Text(
                            text = range.label,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            color = MaterialTheme.colorScheme.outlineVariant
        )

        // Stats grid
        Text(
            text = "Market data",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = 2
        ) {
            val marketCap = detail.marketData.marketCap["usd"]
            val volume = detail.marketData.totalVolume["usd"]
            val supply = detail.marketData.circulatingSupply
            val ath = detail.marketData.ath["usd"]
            val atl = detail.marketData.atl["usd"]
            val change7d = detail.marketData.priceChangePercentage7d
            val change30d = detail.marketData.priceChangePercentage30d

            if (marketCap != null)
                StatCard("Market cap", formatCompact(marketCap), Modifier.weight(1f))
            if (volume != null)
                StatCard("24h volume", formatCompact(volume), Modifier.weight(1f))
            if (supply != null)
                StatCard("Circ. supply", formatCompactRaw(supply) + " ${detail.symbol.uppercase()}", Modifier.weight(1f))
            if (ath != null)
                StatCard("All-time high", formatPrice(ath), Modifier.weight(1f))
            if (atl != null)
                StatCard("All-time low", formatPrice(atl), Modifier.weight(1f))
            if (change7d != null)
                StatCard("7d change", "${if (change7d >= 0) "+" else ""}${"%.2f".format(change7d)}%", Modifier.weight(1f))
            if (change30d != null)
                StatCard("30d change", "${if (change30d >= 0) "+" else ""}${"%.2f".format(change30d)}%", Modifier.weight(1f))
            if (detail.marketCapRank != null)
                StatCard("Market rank", "#${detail.marketCapRank}", Modifier.weight(1f))
        }

        // Description
        val rawDesc = detail.description.en.trim()
        if (rawDesc.isNotEmpty()) {
            val cleanDesc = rawDesc.replace(Regex("<[^>]*>"), "").replace("&amp;", "&")
            var expanded by remember { mutableStateOf(false) }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Text(
                text = "About ${detail.name}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            Text(
                text = cleanDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (expanded) Int.MAX_VALUE else 4,
                overflow = if (expanded) TextOverflow.Clip else TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            TextButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Text(if (expanded) "Show less" else "Show more")
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

private fun formatCompact(value: Double): String {
    return when {
        value >= 1_000_000_000_000 -> "${"$%.2f".format(value / 1_000_000_000_000)}T"
        value >= 1_000_000_000     -> "${"$%.2f".format(value / 1_000_000_000)}B"
        value >= 1_000_000         -> "${"$%.2f".format(value / 1_000_000)}M"
        else                       -> NumberFormat.getCurrencyInstance(Locale.US).format(value)
    }
}

private fun formatCompactRaw(value: Double): String {
    return when {
        value >= 1_000_000_000 -> "${"%.2f".format(value / 1_000_000_000)}B"
        value >= 1_000_000     -> "${"%.2f".format(value / 1_000_000)}M"
        value >= 1_000         -> "${"%.2f".format(value / 1_000)}K"
        else                   -> "%.0f".format(value)
    }
}
