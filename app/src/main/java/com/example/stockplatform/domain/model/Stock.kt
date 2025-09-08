package com.example.stockplatform.domain.model

data class Stock(
    val symbol: String,
    val name: String,
    val price: Double,
    val changeAmount: Double,
    val changePercentage: String,
    val volume: String,
    val region: String? = null,
    val currency: String? = null,
    val type: String? = null
)