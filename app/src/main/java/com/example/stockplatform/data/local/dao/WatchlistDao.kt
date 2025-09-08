package com.example.stockplatform.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.stockplatform.data.local.entity.StockEntity
import com.example.stockplatform.data.local.entity.WatchlistEntity
import com.example.stockplatform.data.model.WatchlistStockCrossRef
import kotlinx.coroutines.flow.Flow
import timber.log.Timber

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

    @Query("SELECT EXISTS(SELECT * FROM watchlist_stock_cross_ref WHERE symbol = :symbol)")
    suspend fun isStockInAnyWatchlist(symbol: String): Boolean

    @Query("DELETE FROM watchlist_stock_cross_ref WHERE watchlistId = :watchlistId")
    suspend fun removeAllStocksFromWatchlist(watchlistId: Long)

    @Transaction
    suspend fun addStockToWatchlistWithCheck(crossRef: WatchlistStockCrossRef) {
        // Check if the relationship already exists
        val exists = isStockInWatchlist(crossRef.watchlistId, crossRef.symbol)
        if (!exists) {
            try {
                addStockToWatchlist(crossRef)
                Timber.tag("watchlist").d("Stock added to watchlist")
            } catch (e: Exception) {
                // If foreign key constraint fails, it might be because the stock doesn't exist
                // We'll let the repository handle creating the stock first
                Timber.tag("watchlist").e(e, "Error adding stock to watchlist")
                throw e
            }
        }
    }

    @Transaction
    suspend fun removeStockFromWatchlistSafe(watchlistId: Long, symbol: String) {
        removeStockFromWatchlist(watchlistId, symbol)
    }

    @Query("SELECT COUNT(*) FROM watchlist_stock_cross_ref WHERE watchlistId = :watchlistId")
    fun getWatchlistStockCount(watchlistId: Long): Flow<Int>
}