package com.example.stockplatform.data.model

import com.google.gson.annotations.SerializedName

data class CompanyOverviewResponse(
    @SerializedName("Symbol") val symbol: String?,
    @SerializedName("AssetType") val assetType: String?,
    @SerializedName("Name") val name: String?,
    @SerializedName("Description") val description: String?,
    @SerializedName("Exchange") val exchange: String?,
    @SerializedName("Currency") val currency: String?,
    @SerializedName("Country") val country: String?,
    @SerializedName("Sector") val sector: String?,
    @SerializedName("Industry") val industry: String?,
    @SerializedName("MarketCapitalization") val marketCapitalization: String?,
    @SerializedName("PERatio") val peRatio: String?,
    @SerializedName("DividendPerShare") val dividendPerShare: String?,
    @SerializedName("DividendYield") val dividendYield: String?,
    @SerializedName("EPS") val eps: String?,
    @SerializedName("52WeekHigh") val weekHigh52: String?,
    @SerializedName("52WeekLow") val weekLow52: String?
)