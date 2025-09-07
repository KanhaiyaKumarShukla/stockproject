package com.example.stockplatform.data.model

import com.google.gson.annotations.SerializedName

data class TimeSeriesResponse(
    @SerializedName("Time Series (60min)") val timeSeriesIntraday: Map<String, TimeSeriesData>? = null,
    @SerializedName("Time Series (Daily)") val timeSeriesDaily: Map<String, TimeSeriesData>? = null,
    @SerializedName("Weekly Time Series") val timeSeriesWeekly: Map<String, TimeSeriesData>? = null
)

data class MetaData(
    @SerializedName("1. Information") val information: String,
    @SerializedName("2. Symbol") val symbol: String,
    @SerializedName("3. Last Refreshed") val lastRefreshed: String,
    @SerializedName("4. Output Size") val outputSize: String,
    @SerializedName("5. Time Zone") val timeZone: String
)

data class TimeSeriesData(
    @SerializedName("1. open") val open: String,
    @SerializedName("2. high") val high: String,
    @SerializedName("3. low") val low: String,
    @SerializedName("4. close") val close: String,
    @SerializedName("5. volume") val volume: String
)