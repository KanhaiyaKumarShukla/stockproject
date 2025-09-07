package com.example.stockplatform.domain.model

data class TimeSeriesDataPoint(
    val timestamp: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Long
)