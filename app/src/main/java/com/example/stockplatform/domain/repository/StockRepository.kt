package com.example.stockplatform.domain.repository

import com.example.stockplatform.data.model.ApiStockDto
import com.example.stockplatform.data.model.StockSearchResponse
import com.example.stockplatform.domain.model.CompanyOverview
import com.example.stockplatform.domain.model.Resource
import com.example.stockplatform.domain.model.Stock
import com.example.stockplatform.domain.model.TimeSeriesDataPoint
import com.example.stockplatform.domain.model.Watchlist
import com.example.stockplatform.ui.screens.product.TimeRange
import kotlinx.coroutines.flow.Flow

interface StockRepository {
    // Stocks
    fun getTopGainers(): Flow<List<Stock>>
    fun getTopLosers(): Flow<List<Stock>>
    fun getMostActive(): Flow<List<Stock>>
    suspend fun refreshTopGainersLosers()
    suspend fun searchStocks(query: String): Resource<List<Stock>>
    suspend fun getCompanyOverview(symbol: String): Resource<CompanyOverview>
    suspend fun getTimeSeries(symbol: String, timeRange: TimeRange): Resource<List<TimeSeriesDataPoint>>
    // Watchlist
    fun getWatchlists(): Flow<List<Watchlist>>
    suspend fun createWatchlist(name: String): Resource<Long>
    suspend fun addToWatchlist(watchlistId: Long, symbol: String): Resource<Unit>
    suspend fun removeFromWatchlist(watchlistId: Long, symbol: String): Resource<Unit>
    fun getWatchlistStocks(watchlistId: Long): Flow<List<Stock>>
    suspend fun isStockInWatchlist(watchlistId: Long, symbol: String): Boolean

    suspend fun getStocksByType(type: String, page: Int): Resource<List<Stock>>

    suspend fun getWatchlistStockCount(watchlistId: Long): Int

    suspend fun deleteWatchlist(watchlistId: Long): Resource<Unit>
    suspend fun ensureDefaultWatchlistExists(): Long
}
