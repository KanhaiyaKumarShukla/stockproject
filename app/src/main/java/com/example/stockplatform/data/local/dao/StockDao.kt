package com.example.stockplatform.data.local.dao

import androidx.room.*
import com.example.stockplatform.data.local.entity.StockEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StockDao {

    @Query("SELECT * FROM stocks WHERE type = :type")
    fun getStocksByType(type: String): Flow<List<StockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStocks(stocks: List<StockEntity>)

    @Query("DELETE FROM stocks WHERE type = :type AND type != 'watchlist'")
    suspend fun clearStocksByType(type: String)

    @Query("SELECT * FROM stocks WHERE symbol = :symbol")
    suspend fun getStock(symbol: String): StockEntity?

    @Query("SELECT * FROM stocks WHERE type = :type")
    suspend fun getStocksByTypeOnce(type: String): List<StockEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStock(stock: StockEntity)
}
