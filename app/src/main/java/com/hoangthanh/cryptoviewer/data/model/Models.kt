package com.hoangthanh.cryptoviewer.data.model

import com.google.gson.annotations.SerializedName

// ── API response models ───────────────────────────────────────────────────────

data class CoinMarket(
    val id: String,
    val symbol: String,
    val name: String,
    val image: String,
    @SerializedName("current_price") val currentPrice: Double,
    @SerializedName("market_cap") val marketCap: Double?,
    @SerializedName("market_cap_rank") val marketCapRank: Int?,
    @SerializedName("price_change_percentage_24h") val priceChangePercentage24h: Double?,
    @SerializedName("total_volume") val totalVolume: Double?,
    @SerializedName("sparkline_in_7d") val sparklineIn7d: SparklineData?
)

data class SparklineData(
    val price: List<Double>
)

data class CoinDetail(
    val id: String,
    val symbol: String,
    val name: String,
    val image: CoinImage,
    val description: CoinDescription,
    @SerializedName("market_cap_rank") val marketCapRank: Int?,
    @SerializedName("market_data") val marketData: MarketData,
    val links: CoinLinks?
)

data class CoinImage(
    val thumb: String,
    val small: String,
    val large: String
)

data class CoinDescription(
    val en: String
)

data class MarketData(
    @SerializedName("current_price") val currentPrice: Map<String, Double>,
    @SerializedName("market_cap") val marketCap: Map<String, Double>,
    @SerializedName("total_volume") val totalVolume: Map<String, Double>,
    @SerializedName("price_change_percentage_24h") val priceChangePercentage24h: Double?,
    @SerializedName("price_change_percentage_7d") val priceChangePercentage7d: Double?,
    @SerializedName("price_change_percentage_30d") val priceChangePercentage30d: Double?,
    @SerializedName("circulating_supply") val circulatingSupply: Double?,
    @SerializedName("total_supply") val totalSupply: Double?,
    @SerializedName("ath") val ath: Map<String, Double>,
    @SerializedName("atl") val atl: Map<String, Double>
)

data class CoinLinks(
    val homepage: List<String>?,
    @SerializedName("blockchain_site") val blockchainSite: List<String>?
)

data class SearchResult(
    val coins: List<SearchCoin>
)

data class SearchCoin(
    val id: String,
    val name: String,
    val symbol: String,
    val thumb: String,
    @SerializedName("market_cap_rank") val marketCapRank: Int?
)

data class ChartResponse(
    val prices: List<List<Double>>
)

// ── UI models ─────────────────────────────────────────────────────────────────

data class ChartPoint(
    val timestamp: Long,
    val price: Float
)

enum class ChartRange(val label: String, val days: String) {
    DAY_1("1d", "1"),
    WEEK_1("7d", "7"),
    MONTH_1("30d", "30"),
    MONTH_3("90d", "90"),
    YEAR_1("1y", "365")
}

// ── UI state sealed classes ───────────────────────────────────────────────────

sealed class CoinListUiState {
    object Loading : CoinListUiState()
    data class Success(val coins: List<CoinMarket>) : CoinListUiState()
    data class Error(val message: String) : CoinListUiState()
}

sealed class SearchUiState {
    object Idle : SearchUiState()
    object Loading : SearchUiState()
    data class Success(val results: List<SearchCoin>) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}

sealed class CoinDetailUiState {
    object Loading : CoinDetailUiState()
    data class Success(val detail: CoinDetail) : CoinDetailUiState()
    data class Error(val message: String) : CoinDetailUiState()
}

sealed class ChartUiState {
    object Loading : ChartUiState()
    data class Success(val points: List<ChartPoint>) : ChartUiState()
    data class Error(val message: String) : ChartUiState()
}
