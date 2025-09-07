package com.example.stockplatform.data.model

import com.google.gson.annotations.SerializedName
data class StockSearchResponse(
    @SerializedName("bestMatches") val bestMatches: List<BestMatch>?
)

data class BestMatch(
    @SerializedName("1. symbol") val symbol: String,
    @SerializedName("2. name") val name: String,
    @SerializedName("3. type") val type: String,
    @SerializedName("4. region") val region: String,
    @SerializedName("8. currency") val currency: String
)
/*
data class StockSearchResponse(
    @SerializedName("bestMatches")
    val bestMatches: List<BestMatch>
)
data class BestMatch(
    @SerializedName("1. symbol") val symbol: String,
    @SerializedName("2. name") val name: String,
    @SerializedName("3. type") val type: String,
    @SerializedName("4. region") val region: String,
    @SerializedName("5. marketOpen") val marketOpen: String?,
    @SerializedName("6. marketClose") val marketClose: String?,
    @SerializedName("7. timezone") val timezone: String?,
    @SerializedName("8. currency") val currency: String?,
    @SerializedName("9. matchScore") val matchScore: String?
)
*/
data class TopGainersLosersResponse(
    @SerializedName("metadata") val metadata: String,
    @SerializedName("last_updated") val lastUpdated: String,
    @SerializedName("top_gainers") val topGainers: List<ApiStockDto>,
    @SerializedName("top_losers") val topLosers: List<ApiStockDto>,
    @SerializedName("most_actively_traded") val mostActive: List<ApiStockDto>
)


