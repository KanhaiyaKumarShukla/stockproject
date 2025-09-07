package com.example.stockplatform.data.model

import com.google.gson.annotations.SerializedName

data class ApiStockDto(
    @SerializedName("ticker") val symbol: String,
    @SerializedName("price") val price: String,
    @SerializedName("change_amount") val changeAmount: String,
    @SerializedName("change_percentage") val changePercentage: String,
    @SerializedName("volume") val volume: String
)
