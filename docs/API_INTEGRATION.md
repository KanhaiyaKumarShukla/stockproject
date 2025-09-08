# API Integration Guide

## Alpha Vantage API Integration

This document details how the Stock Platform app integrates with the Alpha Vantage API for real-time stock data.

## 🔑 API Configuration

### API Key Setup
```kotlin
// Location: data/repository/StockRepositoryImpl.kt
private val apiKey = "B2DEOYJ68VWNBEK6" // Replace with your API key
```

### Base URL
```kotlin
// Location: di/NetworkModule.kt
private const val BASE_URL = "https://www.alphavantage.co/"
```

## 📡 API Endpoints Used

### 1. Top Gainers and Losers
**Endpoint**: `TOP_GAINERS_LOSERS`
```kotlin
@GET("query")
suspend fun getTopGainersLosers(
    @Query("function") function: String = "TOP_GAINERS_LOSERS",
    @Query("apikey") apiKey: String
): TopGainersLosersResponse
```

**Response Structure**:
```json
{
  "metadata": {...},
  "top_gainers": [
    {
      "ticker": "AAPL",
      "price": "150.00",
      "change_amount": "5.00",
      "change_percentage": "3.45%",
      "volume": "1000000"
    }
  ],
  "top_losers": [...],
  "most_actively_traded": [...]
}
```

### 2. Symbol Search
**Endpoint**: `SYMBOL_SEARCH`
```kotlin
@GET("query")
suspend fun searchStocks(
    @Query("function") function: String = "SYMBOL_SEARCH",
    @Query("keywords") keywords: String,
    @Query("apikey") apiKey: String
): StockSearchResponse
```

**Response Structure**:
```json
{
  "bestMatches": [
    {
      "1. symbol": "AAPL",
      "2. name": "Apple Inc.",
      "3. type": "Equity",
      "4. region": "United States",
      "5. marketOpen": "09:30",
      "6. marketClose": "16:00",
      "7. timezone": "UTC-04",
      "8. currency": "USD",
      "9. matchScore": "1.0000"
    }
  ]
}
```

### 3. Company Overview
**Endpoint**: `OVERVIEW`
```kotlin
@GET("query")
suspend fun getCompanyOverview(
    @Query("function") function: String = "OVERVIEW",
    @Query("symbol") symbol: String,
    @Query("apikey") apiKey: String
): CompanyOverviewResponse
```

**Response Structure**:
```json
{
  "Symbol": "AAPL",
  "AssetType": "Common Stock",
  "Name": "Apple Inc",
  "Description": "Apple Inc. designs, manufactures...",
  "CIK": "320193",
  "Exchange": "NASDAQ",
  "Currency": "USD",
  "Country": "USA",
  "Sector": "Technology",
  "Industry": "Consumer Electronics",
  "Address": "One Apple Park Way, Cupertino, CA, United States, 95014",
  "MarketCapitalization": "2800000000000",
  "EBITDA": "130541000000",
  "PERatio": "28.57",
  "PEGRatio": "2.26",
  "BookValue": "4.146",
  "DividendPerShare": "0.92",
  "DividendYield": "0.0061",
  "EPS": "5.61",
  "RevenuePerShareTTM": "24.32"
}
```

### 4. Time Series Data
**Endpoints**: `TIME_SERIES_INTRADAY`, `TIME_SERIES_DAILY`, `TIME_SERIES_WEEKLY`

```kotlin
@GET("query")
suspend fun getTimeSeries(
    @Query("function") function: String,
    @Query("symbol") symbol: String,
    @Query("apikey") apiKey: String,
    @Query("interval") interval: String? = null
): TimeSeriesResponse
```

**Time Range Mapping**:
```kotlin
val (function, interval) = when (timeRange) {
    TimeRange.ONE_DAY -> Pair("TIME_SERIES_INTRADAY", "60min")
    TimeRange.ONE_WEEK, TimeRange.ONE_MONTH, TimeRange.THREE_MONTHS -> 
        Pair("TIME_SERIES_DAILY", null)
    TimeRange.SIX_MONTHS, TimeRange.ONE_YEAR -> 
        Pair("TIME_SERIES_WEEKLY", null)
}
```

## 🔄 Data Flow Architecture

### 1. Repository Pattern
```kotlin
interface StockRepository {
    suspend fun refreshTopGainersLosers()
    fun getTopGainers(): Flow<List<Stock>>
    suspend fun searchStocks(query: String): Resource<List<Stock>>
    suspend fun getCompanyOverview(symbol: String): Resource<CompanyOverview>
    suspend fun getTimeSeries(symbol: String, timeRange: TimeRange): Resource<List<TimeSeriesDataPoint>>
}
```

### 2. Network + Cache Strategy
```kotlin
// 1. Check network availability
if (!isNetworkAvailable()) {
    // Return cached data or error
    return getCachedData() ?: Resource.Error("No internet connection")
}

// 2. Fetch from API
val response = apiService.getApiData()

// 3. Cache the response
cacheData(response)

// 4. Return processed data
return Resource.Success(processedData)
```

### 3. Error Handling
```kotlin
try {
    val response = apiService.getData()
    return Resource.Success(response)
} catch (e: UnknownHostException) {
    return Resource.Error("Cannot connect to server")
} catch (e: SocketTimeoutException) {
    return Resource.Error("Request timed out")
} catch (e: IOException) {
    return Resource.Error("Network error: ${e.message}")
}
```

## 💾 Caching Strategy

### Local Database Caching
```kotlin
// Cache duration: 5 minutes
private val cacheDuration = 5 * 60 * 1000

// Cache implementation
override suspend fun getCompanyOverview(symbol: String): Resource<CompanyOverview> {
    return try {
        if (isNetworkAvailable()) {
            // Fetch from API and cache
            val response = apiService.getCompanyOverview(symbol = symbol, apiKey = apiKey)
            companyOverviewDao.insertCompanyOverview(response.toEntity())
            Resource.Success(response.toDomain())
        } else {
            // Return cached data
            val cached = companyOverviewDao.getCompanyOverview(symbol)
            if (cached != null) {
                Resource.Success(cached.toDomain())
            } else {
                Resource.Error("No cached data available")
            }
        }
    } catch (e: Exception) {
        // Fallback to cache on error
        val cached = companyOverviewDao.getCompanyOverview(symbol)
        cached?.let { Resource.Success(it.toDomain()) } 
            ?: Resource.Error(e.localizedMessage ?: "Unknown error")
    }
}
```

### Cache Tables
1. **stocks**: Top gainers/losers/active stocks
2. **company_overview**: Company fundamental data
3. **time_series**: Chart data by symbol and time range

## 🚦 Rate Limiting

### API Limits
- **Free Tier**: 25 requests per day, 5 requests per minute
- **Premium**: Higher limits available

### App Rate Limiting Strategy
1. **Intelligent Caching**: 5-minute cache duration reduces API calls
2. **Offline Support**: Local database fallback
3. **User Feedback**: Loading states and error messages
4. **Request Optimization**: Batch similar requests when possible

### Rate Limit Handling
```kotlin
// Network availability check before each request
if (!isNetworkAvailable()) {
    throw NoNetworkException("No internet connection")
}

// Graceful degradation to cached data
catch (e: Exception) {
    val cached = getCachedData()
    if (cached != null) {
        return Resource.Success(cached)
    } else {
        return Resource.Error("API limit reached. Try again later.")
    }
}
```

## 🔧 Network Configuration

### Retrofit Setup
```kotlin
@Provides
@Singleton
fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
    return Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}

@Provides
@Singleton
fun provideOkHttpClient(): OkHttpClient {
    return OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
}
```

### Network Security
```xml
<!-- AndroidManifest.xml -->
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

## 📊 Data Transformation

### API Response to Domain Model
```kotlin
// Extension functions for data transformation
fun CompanyOverviewResponse.toDomain(): CompanyOverview {
    return CompanyOverview(
        symbol = symbol ?: "",
        name = name ?: "",
        description = description,
        exchange = exchange,
        sector = sector,
        industry = industry,
        marketCap = marketCapitalization,
        peRatio = peRatio,
        dividendYield = dividendYield
    )
}

fun ApiStockDto.toEntity(type: String): StockEntity {
    return StockEntity(
        symbol = symbol,
        name = symbol, // API doesn't provide name in this endpoint
        price = price.toDoubleOrNull() ?: 0.0,
        changeAmount = changeAmount.toDoubleOrNull() ?: 0.0,
        changePercentage = changePercentage,
        volume = volume,
        type = type
    )
}
```

## 🧪 Testing API Integration

### Unit Tests
```kotlin
@Test
fun `test API response transformation`() {
    val apiResponse = CompanyOverviewResponse(
        symbol = "AAPL",
        name = "Apple Inc.",
        // ... other fields
    )
    
    val domainModel = apiResponse.toDomain()
    
    assertEquals("AAPL", domainModel.symbol)
    assertEquals("Apple Inc.", domainModel.name)
}
```

### Integration Tests
```kotlin
@Test
fun `test repository caching behavior`() = runTest {
    // Mock network unavailable
    whenever(connectivityManager.activeNetwork).thenReturn(null)
    
    // Should return cached data
    val result = repository.getCompanyOverview("AAPL")
    
    assertTrue(result is Resource.Success)
}
```

## 🚨 Error Scenarios

### Common Error Cases
1. **Network Unavailable**: Return cached data or appropriate error
2. **API Rate Limit**: Show user-friendly message, suggest retry later
3. **Invalid Symbol**: Handle empty or malformed responses
4. **Server Error**: Graceful degradation with cached data
5. **Timeout**: Retry mechanism with exponential backoff

### Error Response Handling
```kotlin
when (response.code()) {
    429 -> Resource.Error("API rate limit exceeded. Please try again later.")
    404 -> Resource.Error("Stock symbol not found.")
    500 -> Resource.Error("Server error. Please try again later.")
    else -> Resource.Error("Unknown error occurred.")
}
```

## 📈 Performance Monitoring

### Network Request Logging
```kotlin
// Using Timber for production logging
Timber.tag("API").d("Fetching data for symbol: $symbol")
Timber.tag("API").d("Response received: ${response.body()}")
```

### Cache Hit Rate Monitoring
```kotlin
// Track cache effectiveness
val cacheHit = cachedData != null
Timber.tag("Cache").d("Cache hit for $symbol: $cacheHit")
```

This API integration provides robust, efficient, and user-friendly access to real-time stock data while respecting API rate limits and providing excellent offline support.
