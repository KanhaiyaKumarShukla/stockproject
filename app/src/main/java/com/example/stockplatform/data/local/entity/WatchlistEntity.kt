package com.example.stockplatform.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// WatchlistEntity.kt
@Entity(tableName = "watchlists")
data class WatchlistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

