package com.hoangthanh.cryptoviewer.data.network

import com.hoangthanh.cryptoviewer.data.model.ChartPoint
import com.hoangthanh.cryptoviewer.data.model.CoinDetail
import com.hoangthanh.cryptoviewer.data.model.CoinMarket
import com.hoangthanh.cryptoviewer.data.model.SearchCoin

class CoinRepository {

    private val service = CoinGeckoClient.service

    suspend fun getTopCoins(page: Int = 1): List<CoinMarket> {
        return service.getTopCoins(page = page)
    }

    suspend fun searchCoins(query: String): List<SearchCoin> {
        return service.searchCoins(query).coins
    }

    suspend fun getCoinDetail(id: String): CoinDetail {
        return service.getCoinDetail(id)
    }

    suspend fun getCoinChart(id: String, days: String): List<ChartPoint> {
        val response = service.getCoinChart(id = id, days = days)
        return response.prices.map { pair ->
            ChartPoint(
                timestamp = pair[0].toLong(),
                price = pair[1].toFloat()
            )
        }
    }
}
