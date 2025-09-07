package com.example.stockplatform.data.remote

import com.example.stockplatform.data.model.CompanyOverviewResponse
import com.example.stockplatform.data.model.StockSearchResponse
import com.example.stockplatform.data.model.TimeSeriesResponse
import com.example.stockplatform.data.model.TopGainersLosersResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    @GET("query")
    suspend fun getTopGainersLosers(
        @Query("function") function: String = "TOP_GAINERS_LOSERS",
        @Query("apikey") apiKey: String
    ): TopGainersLosersResponse


    @GET("query")
    suspend fun searchStocks(
        @Query("function") function: String = "SYMBOL_SEARCH",
        @Query("keywords") keywords: String,
        @Query("apikey") apiKey: String
    ): StockSearchResponse

    @GET("query")
    suspend fun getTimeSeries(
        @Query("function") function: String,
        @Query("symbol") symbol: String,
        @Query("apikey") apiKey: String,
        @Query("interval") interval: String? = null
    ): TimeSeriesResponse

    @GET("query")
    suspend fun getCompanyOverview(
        @Query("function") function: String = "OVERVIEW",
        @Query("symbol") symbol: String,
        @Query("apikey") apiKey: String
    ): CompanyOverviewResponse
}
