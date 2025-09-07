package com.example.stockplatform.domain.model

data class CompanyOverview(
    val symbol: String,
    val name: String,
    val description: String,
    val exchange: String,
    val sector: String,
    val industry: String,
    val marketCap: String,
    val peRatio: String,
    val dividendYield: String,
    val currentPrice: Double = 0.0,
    val priceChange: Double = 0.0,
    val priceChangePercent: Double = 0.0
)