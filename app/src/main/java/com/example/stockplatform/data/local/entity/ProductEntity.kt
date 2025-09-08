package com.example.stockplatform.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "company_overview")
data class CompanyOverviewEntity(
    @PrimaryKey val symbol: String,
    val name: String?,
    val description: String?,
    val exchange: String?,
    val sector: String?,
    val industry: String?,
    val marketCap: String?,
    val peRatio: String?,
    val dividendYield: String?,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "time_series_data")
data class TimeSeriesEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val symbol: String,
    val timeRange: String, // Store as string (e.g., "ONE_DAY")
    val data: String, // Store as JSON string
    val lastUpdated: Long = System.currentTimeMillis()
)