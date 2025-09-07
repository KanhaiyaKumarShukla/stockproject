package com.example.stockplatform.domain.model

data class CompanyOverview(
    val symbol: String,
    val name: String,
    val description: String? = null,
    val exchange: String? = null,
    val sector: String? = null,
    val industry: String? = null,
    val marketCap: String? = null,
    val peRatio: String? = null,
    val dividendYield: String? = null,
    val currentPrice: Double? = null,
    val priceChange: Double? = null,
    val priceChangePercent: Double? = null
)