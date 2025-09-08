package com.example.stockplatform.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import com.example.stockplatform.data.local.entity.StockEntity
import com.example.stockplatform.data.local.entity.WatchlistEntity

@Entity(
    tableName = "watchlist_stock_cross_ref",
    primaryKeys = ["watchlistId", "symbol"],
    foreignKeys = [
        ForeignKey(
            entity = WatchlistEntity::class,
            parentColumns = ["id"],
            childColumns = ["watchlistId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = StockEntity::class,
            parentColumns = ["symbol"],
            childColumns = ["symbol"],
            onDelete = ForeignKey.NO_ACTION
        )
    ]
)
data class WatchlistStockCrossRef(
    val watchlistId: Long,
    val symbol: String,
    val addedAt: Long = System.currentTimeMillis()
)