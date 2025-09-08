package com.example.stockplatform.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.stockplatform.data.local.entity.TimeSeriesEntity


@Dao
interface TimeSeriesDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimeSeries(timeSeries: TimeSeriesEntity)

    @Query("SELECT * FROM time_series_data WHERE symbol = :symbol AND timeRange = :timeRange")
    suspend fun getTimeSeries(symbol: String, timeRange: String): TimeSeriesEntity?

    @Query("DELETE FROM time_series_data WHERE symbol = :symbol")
    suspend fun deleteTimeSeries(symbol: String)
}