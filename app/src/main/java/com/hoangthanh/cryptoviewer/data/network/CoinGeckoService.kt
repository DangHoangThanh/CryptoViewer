package com.hoangthanh.cryptoviewer.data.network

import com.hoangthanh.cryptoviewer.BuildConfig
import com.hoangthanh.cryptoviewer.data.model.ChartResponse
import com.hoangthanh.cryptoviewer.data.model.CoinDetail
import com.hoangthanh.cryptoviewer.data.model.CoinMarket
import com.hoangthanh.cryptoviewer.data.model.SearchResult
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface CoinGeckoService {

    // Top coins list with sparklines for home screen
    @GET("coins/markets")
    suspend fun getTopCoins(
        @Query("vs_currency") vsCurrency: String = "usd",
        @Query("order") order: String = "market_cap_desc",
        @Query("per_page") perPage: Int = 100,
        @Query("page") page: Int = 1,
        @Query("sparkline") sparkline: Boolean = true,
        @Query("price_change_percentage") priceChangePercentage: String = "24h"
    ): List<CoinMarket>

    // Search coins by name or symbol
    @GET("search")
    suspend fun searchCoins(
        @Query("query") query: String
    ): SearchResult

    // Full coin detail for detail screen
    @GET("coins/{id}")
    suspend fun getCoinDetail(
        @Path("id") id: String,
        @Query("localization") localization: Boolean = false,
        @Query("tickers") tickers: Boolean = false,
        @Query("market_data") marketData: Boolean = true,
        @Query("community_data") communityData: Boolean = false,
        @Query("developer_data") developerData: Boolean = false,
        @Query("sparkline") sparkline: Boolean = false
    ): CoinDetail

    // Price chart data for detail screen
    @GET("coins/{id}/market_chart")
    suspend fun getCoinChart(
        @Path("id") id: String,
        @Query("vs_currency") vsCurrency: String = "usd",
        @Query("days") days: String
    ): ChartResponse
}

object CoinGeckoClient {
    private const val BASE_URL = "https://api.coingecko.com/api/v3/"

    // Replace with your free Demo API key from coingecko.com
    private const val API_KEY = BuildConfig.COINGECKO_API_KEY

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("x-cg-demo-api-key", API_KEY)
                .build()
            chain.proceed(request)
        }
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val service: CoinGeckoService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CoinGeckoService::class.java)
    }
}
