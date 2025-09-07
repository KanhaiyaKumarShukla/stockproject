package com.example.stockplatform.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.stockplatform.data.local.entity.StockEntity
import com.example.stockplatform.data.local.entity.WatchlistEntity
import com.example.stockplatform.data.model.WatchlistStockCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlists")
    fun getWatchlists(): Flow<List<WatchlistEntity>>

    @Insert
    suspend fun insertWatchlist(watchlist: WatchlistEntity): Long

    @Query("DELETE FROM watchlists WHERE id = :id")
    suspend fun deleteWatchlist(id: Long)

    @Query("SELECT * FROM stocks INNER JOIN watchlist_stock_cross_ref ON stocks.symbol = watchlist_stock_cross_ref.symbol WHERE watchlist_stock_cross_ref.watchlistId = :watchlistId")
    fun getStocksForWatchlist(watchlistId: Long): Flow<List<StockEntity>>

    @Insert
    suspend fun addStockToWatchlist(crossRef: WatchlistStockCrossRef)

    @Query("DELETE FROM watchlist_stock_cross_ref WHERE watchlistId = :watchlistId AND symbol = :symbol")
    suspend fun removeStockFromWatchlist(watchlistId: Long, symbol: String)

    @Query("SELECT EXISTS(SELECT * FROM watchlist_stock_cross_ref WHERE watchlistId = :watchlistId AND symbol = :symbol)")
    suspend fun isStockInWatchlist(watchlistId: Long, symbol: String): Boolean

    @Query("DELETE FROM watchlist_stock_cross_ref WHERE watchlistId = :watchlistId")
    suspend fun removeAllStocksFromWatchlist(watchlistId: Long)
}