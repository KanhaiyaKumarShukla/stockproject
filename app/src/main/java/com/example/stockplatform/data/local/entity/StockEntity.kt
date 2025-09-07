package com.example.stockplatform.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stocks")
data class StockEntity(
    @PrimaryKey val symbol: String,
    val name: String,
    val price: Double,
    val changeAmount: Double,
    val changePercentage: String,
    val volume: String,
    val type: String, // "gainer", "loser", "active", or "search"
    val lastUpdated: Long = System.currentTimeMillis()
)
