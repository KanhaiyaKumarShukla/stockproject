package com.example.stockplatform.data.repository

import android.annotation.SuppressLint
import android.database.sqlite.SQLiteCantOpenDatabaseException
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import com.example.stockplatform.data.local.dao.StockDao
import com.example.stockplatform.data.local.entity.StockEntity
import com.example.stockplatform.data.model.ApiStockDto
import com.example.stockplatform.data.model.StockSearchResponse
import com.example.stockplatform.data.remote.ApiService
import com.example.stockplatform.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import android.util.Log
import com.example.stockplatform.data.local.dao.CompanyOverviewDao
import com.example.stockplatform.data.local.dao.TimeSeriesDao
import com.example.stockplatform.data.local.dao.WatchlistDao
import com.example.stockplatform.data.local.entity.CompanyOverviewEntity
import com.example.stockplatform.data.local.entity.TimeSeriesEntity
import com.example.stockplatform.data.local.entity.WatchlistEntity
import com.example.stockplatform.data.model.WatchlistStockCrossRef
import com.example.stockplatform.domain.model.CompanyOverview
import com.example.stockplatform.domain.model.Resource
import com.example.stockplatform.domain.model.Stock
import com.example.stockplatform.domain.model.TimeSeriesDataPoint
import com.example.stockplatform.domain.model.Watchlist
import com.example.stockplatform.ui.screens.product.TimeRange
import com.example.stockplatform.utils.NetworkException
import com.example.stockplatform.utils.NoNetworkException
import com.google.gson.Gson
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

class StockRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val stockDao: StockDao,
    private val watchlistDao: WatchlistDao,
    private val companyOverviewDao: CompanyOverviewDao,
    private val timeSeriesDao: TimeSeriesDao,
    private val connectivityManager: ConnectivityManager,
    private val gson: Gson

) : StockRepository {

    private val apiKey = "BCSI0CMN46ZR69VS" // "N7YSAV4N0RNNQ51P" //"H46FSUYVU2WW3H7A" // "demo" //temp: // 01: "BCSI0CMN46ZR69VS" // orig:"B2DEOYJ68VWNBEK6"
    private val cacheDuration = 5 * 60 * 1000

    override fun getTopGainers(): Flow<List<Stock>> {
        return stockDao.getStocksByType("gainer").map { entities ->
            entities.map { it.toStock() }
        }
    }

    override fun getTopLosers(): Flow<List<Stock>> {
        return stockDao.getStocksByType("loser").map { entities ->
            entities.map { it.toStock() }
        }
    }

    override fun getMostActive(): Flow<List<Stock>> {
        return stockDao.getStocksByType("active").map { entities ->
            entities.map { it.toStock() }
        }
    }

    @SuppressLint("NewApi")
    override suspend fun refreshTopGainersLosers() {

        if (!isNetworkAvailable()) {
            Timber.e("No network connection available")
            throw NoNetworkException("No internet connection")
        }
        try {
            val response = apiService.getTopGainersLosers(apiKey = apiKey)

            val gainersList = response.topGainers ?: emptyList()
            val losersList = response.topLosers ?: emptyList()
            val activeList = response.mostActive ?: emptyList()

            // Process gainers
            val gainerEntities = gainersList.map { dto ->
                StockEntity(
                    symbol = dto.symbol,
                    name = dto.symbol, // Using symbol as name since API doesn't provide name
                    price = dto.price.toDoubleOrNull() ?: 0.0,
                    changeAmount = dto.changeAmount.toDoubleOrNull() ?: 0.0,
                    changePercentage = dto.changePercentage,
                    volume = dto.volume,
                    type = "gainer"
                )
            }

            // Process losers
            val loserEntities = losersList.map { dto ->
                StockEntity(
                    symbol = dto.symbol,
                    name = dto.symbol,
                    price = dto.price.toDoubleOrNull() ?: 0.0,
                    changeAmount = dto.changeAmount.toDoubleOrNull() ?: 0.0,
                    changePercentage = dto.changePercentage,
                    volume = dto.volume,
                    type = "loser"
                )
            }

            // Process most active
            val activeEntities = activeList.map { dto ->
                StockEntity(
                    symbol = dto.symbol,
                    name = dto.symbol,
                    price = dto.price.toDoubleOrNull() ?: 0.0,
                    changeAmount = dto.changeAmount.toDoubleOrNull() ?: 0.0,
                    changePercentage = dto.changePercentage,
                    volume = dto.volume,
                    type = "active"
                )
            }

            // Update database
            stockDao.clearStocksByType("gainer")
            stockDao.insertStocks(gainerEntities)

            stockDao.clearStocksByType("loser")
            stockDao.insertStocks(loserEntities)

            stockDao.clearStocksByType("active")
            stockDao.insertStocks(activeEntities)

        }catch (e: UnknownHostException) {
            Timber.e(e, "Network error: Cannot resolve host")
            throw NetworkException("Cannot connect to server. Please check your internet connection.")
        } catch (e: SocketTimeoutException) {
            Timber.e(e, "Network error: Request timeout")
            throw NetworkException("Request timed out. Please try again.")
        } catch (e: IOException) {
            Timber.e(e, "Network error: ${e.message}")
            throw NetworkException("Network error: ${e.message}")
        }catch (e: SQLiteCantOpenDatabaseException) {
            Timber.tag("StockRepositoryDB").e("Database unavailable: ${e.message}")
            throw e
        } catch (e: Exception) {
            Timber.tag("StockRepository").e(e, "Error refreshing top gainers/losers")
            throw e
        }
    }

    @SuppressLint("NewApi", "ObsoleteSdkInt")
    private fun isNetworkAvailable(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            capabilities != null && (
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
                    )
        } else {
            val networkInfo = connectivityManager.activeNetworkInfo
            networkInfo != null && networkInfo.isConnected
        }
    }

    override suspend fun searchStocks(query: String): Resource<List<Stock>> {
        if (!isNetworkAvailable()) {
            return Resource.Error("No internet connection")
        }
        return try {
            val response = apiService.searchStocks(keywords = query, apiKey = apiKey)

            // Handle nullable bestMatches
            val stocks = response.bestMatches?.map { match ->
                Stock(
                    symbol = match.symbol,
                    name = match.name,
                    price = 0.0,
                    changeAmount = 0.0,
                    changePercentage = "",
                    volume = "",
                    region = match.region,
                    currency = match.currency,
                    type = match.type
                )
            } ?: emptyList()

            Resource.Success(stocks)
        } catch (e: UnknownHostException) {
            Timber.e(e, "Network error in searchStocks")
            Resource.Error("Cannot connect to server. Please check your internet connection.")
        } catch (e: SocketTimeoutException) {
            Timber.e(e, "Timeout error in searchStocks")
            Resource.Error("Request timed out. Please try again.")
        } catch (e: IOException) {
            Timber.e(e, "IO error in searchStocks")
            Resource.Error("Network error: ${e.message}")
        } catch (e: Exception) {
            Timber.tag("StockRepository").e(e, "Error searching stocks")
            Resource.Error(e.localizedMessage ?: "Unknown error")
        }
    }


    override suspend fun getCompanyOverview(symbol: String): Resource<CompanyOverview> {
        return try {
            // Try to fetch from network first
            if (isNetworkAvailable()) {
                val response = apiService.getCompanyOverview(symbol = symbol, apiKey = apiKey)
                val overview = CompanyOverview(
                    symbol = response.symbol ?: symbol,
                    name = response.name ?: symbol,
                    description = response.description,
                    exchange = response.exchange,
                    sector = response.sector,
                    industry = response.industry,
                    marketCap = response.marketCapitalization,
                    peRatio = response.peRatio,
                    dividendYield = response.dividendYield
                )

                // Save to database for caching
                companyOverviewDao.insertCompanyOverview(
                    CompanyOverviewEntity(
                        symbol = overview.symbol,
                        name = overview.name,
                        description = overview.description,
                        exchange = overview.exchange,
                        sector = overview.sector,
                        industry = overview.industry,
                        marketCap = overview.marketCap,
                        peRatio = overview.peRatio,
                        dividendYield = overview.dividendYield
                    )
                )

                Timber.tag("product").d("Impl: Fetched company overview: $overview")
                Resource.Success(overview)
            } else {
                // Network not available, try to get from cache
                val cached = companyOverviewDao.getCompanyOverview(symbol)
                if (cached != null) {
                    val overview = CompanyOverview(
                        symbol = cached.symbol,
                        name = cached.name ?: symbol,
                        description = cached.description,
                        exchange = cached.exchange,
                        sector = cached.sector,
                        industry = cached.industry,
                        marketCap = cached.marketCap,
                        peRatio = cached.peRatio,
                        dividendYield = cached.dividendYield
                    )
                    Timber.tag("product").d("Impl: Fetched company overview from cache: $overview")
                    Resource.Success(overview)
                } else {
                    Timber.tag("product").d("Impl: No cached company overview available")
                    Resource.Error("No internet connection and no cached data available")
                }
            }
        } catch (e: Exception) {
            // Try to get from cache if network request failed
            try {
                val cached = companyOverviewDao.getCompanyOverview(symbol)
                if (cached != null) {
                    val overview = CompanyOverview(
                        symbol = cached.symbol,
                        name = cached.name ?: symbol,
                        description = cached.description,
                        exchange = cached.exchange,
                        sector = cached.sector,
                        industry = cached.industry,
                        marketCap = cached.marketCap,
                        peRatio = cached.peRatio,
                        dividendYield = cached.dividendYield
                    )
                    Timber.tag("product").d("Impl: Fetched company overview from cache: $overview")
                    Resource.Success(overview)
                } else {
                    Timber.tag("product").d("Impl: No cached company overview available")
                    Resource.Error(e.localizedMessage ?: "Failed to load company overview")
                }
            } catch (dbException: Exception) {
                Timber.tag("product").e(dbException, "Error getting company overview from cache")
                Resource.Error(e.localizedMessage ?: "Failed to load company overview")
            }
        }
    }

    override suspend fun getTimeSeries(symbol: String, timeRange: TimeRange): Resource<List<TimeSeriesDataPoint>> {
        return try {
            // Try to fetch from network first
            if (isNetworkAvailable()) {
                // Map TimeRange to API function and interval
                val (function, interval) = when (timeRange) {
                    TimeRange.ONE_DAY -> Pair("TIME_SERIES_INTRADAY", "60min")
                    TimeRange.ONE_WEEK, TimeRange.ONE_MONTH, TimeRange.THREE_MONTHS -> Pair("TIME_SERIES_DAILY", null)
                    TimeRange.SIX_MONTHS, TimeRange.ONE_YEAR -> Pair("TIME_SERIES_WEEKLY", null)
                }

                val response = if (interval != null) {
                    apiService.getTimeSeries(function = function, symbol = symbol, apiKey = apiKey, interval = interval)
                } else {
                    apiService.getTimeSeries(function = function, symbol = symbol, apiKey = apiKey)
                }

                val timeSeries = when (timeRange) {
                    TimeRange.ONE_DAY -> {
                        response.timeSeriesIntraday?.map { (dateTime, data) ->
                            TimeSeriesDataPoint(
                                timestamp = parseDateTimeToTimestamp(dateTime),
                                open = data.open.toDoubleOrNull() ?: 0.0,
                                high = data.high.toDoubleOrNull() ?: 0.0,
                                low = data.low.toDoubleOrNull() ?: 0.0,
                                close = data.close.toDoubleOrNull() ?: 0.0,
                                volume = data.volume.toLongOrNull() ?: 0
                            )
                        }?.sortedBy { it.timestamp } ?: emptyList()
                    }
                    TimeRange.ONE_WEEK, TimeRange.ONE_MONTH, TimeRange.THREE_MONTHS -> {
                        response.timeSeriesDaily?.map { (date, data) ->
                            TimeSeriesDataPoint(
                                timestamp = parseDateToTimestamp(date),
                                open = data.open.toDoubleOrNull() ?: 0.0,
                                high = data.high.toDoubleOrNull() ?: 0.0,
                                low = data.low.toDoubleOrNull() ?: 0.0,
                                close = data.close.toDoubleOrNull() ?: 0.0,
                                volume = data.volume.toLongOrNull() ?: 0
                            )
                        }?.sortedBy { it.timestamp } ?: emptyList()
                    }
                    TimeRange.SIX_MONTHS, TimeRange.ONE_YEAR -> {
                        response.timeSeriesWeekly?.map { (date, data) ->
                            TimeSeriesDataPoint(
                                timestamp = parseDateToTimestamp(date),
                                open = data.open.toDoubleOrNull() ?: 0.0,
                                high = data.high.toDoubleOrNull() ?: 0.0,
                                low = data.low.toDoubleOrNull() ?: 0.0,
                                close = data.close.toDoubleOrNull() ?: 0.0,
                                volume = data.volume.toLongOrNull() ?: 0
                            )
                        }?.sortedBy { it.timestamp } ?: emptyList()
                    }
                }

                // Save to database for caching
                timeSeriesDao.insertTimeSeries(
                    TimeSeriesEntity(
                        symbol = symbol,
                        timeRange = timeRange.name,
                        data = gson.toJson(timeSeries)
                    )
                )

                Timber.tag("product").d("Impl: Fetched time series data ${symbol}, $interval: ${TimeSeriesEntity(
                    symbol = symbol,
                    timeRange = timeRange.name,
                    data = gson.toJson(timeSeries)
                )}")
                Resource.Success(timeSeries)
            } else {
                // Network not available, try to get from cache
                val cached = timeSeriesDao.getTimeSeries(symbol, timeRange.name)
                if (cached != null) {
                    val timeSeries = gson.fromJson(cached.data, Array<TimeSeriesDataPoint>::class.java).toList()
                    Timber.tag("product").d("Impl: Fetched time series data from cache: $timeSeries")
                    Resource.Success(timeSeries)
                } else {
                    Timber.tag("product").d("Impl: No cached time series data available")
                    Resource.Error("No internet connection and no cached data available")
                }
            }
        } catch (e: Exception) {
            // Try to get from cache if network request failed
            try {
                val cached = timeSeriesDao.getTimeSeries(symbol, timeRange.name)
                if (cached != null) {
                    val timeSeries = gson.fromJson(cached.data, Array<TimeSeriesDataPoint>::class.java).toList()
                    Timber.tag("product").d("Impl: Fetched time series data from cache: $timeSeries")
                    Resource.Success(timeSeries)
                } else {
                    Timber.tag("product").d("Impl: No cached time series data available")
                    Resource.Error(e.localizedMessage ?: "Failed to load time series data")
                }
            } catch (dbException: Exception) {
                Timber.tag("product").e(dbException, "Error getting time series data from cache")
                Resource.Error(e.localizedMessage ?: "Failed to load time series data")
            }
        }
    }

    private fun parseDateTimeToTimestamp(dateTime: String): Long {
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return try {
            format.parse(dateTime)?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    private fun parseDateToTimestamp(date: String): Long {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return try {
            format.parse(date)?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }
    override fun getWatchlists(): Flow<List<Watchlist>> {
        return watchlistDao.getWatchlists().map { entities ->
            entities.map { it.toWatchlist() }
        }
    }

    override suspend fun createWatchlist(name: String): Resource<Long> {
        return try {
            val id = watchlistDao.insertWatchlist(WatchlistEntity(name = name))
            Resource.Success(id)
        } catch (e: Exception) {
            Timber.tag("StockRepository").e(e, "Error creating watchlist")
            Resource.Error(e.localizedMessage ?: "Unknown error")
        }
    }

    override suspend fun addToWatchlist(watchlistId: Long, symbol: String): Resource<Unit> {
        return try {
            // First, check if the watchlist exists
            val watchlists = watchlistDao.getWatchlists().first()
            val watchlistExists = watchlists.any { it.id == watchlistId }

            if (!watchlistExists) {
                Timber.tag("Watchlist").e("Watchlist does not exist")
                return Resource.Error("Watchlist does not exist")
            }

            // Ensure the stock exists in our database
            var stock = stockDao.getStock(symbol)
            if (stock == null) {
                // If stock doesn't exist, try to fetch company overview
                val overviewResult = getCompanyOverview(symbol)
                if (overviewResult is Resource.Success) {
                    val overview = overviewResult.data
                    stock = StockEntity(
                        symbol = overview.symbol,
                        name = overview.name ?: symbol,
                        price = 0.0, // Will be updated later
                        changeAmount = 0.0,
                        changePercentage = "",
                        volume = "",
                        type = "watchlist"
                    )
                    stockDao.insertStock(stock)
                } else {
                    // Create a minimal stock entry if API call fails
                    stock = StockEntity(
                        symbol = symbol,
                        name = symbol,
                        price = 0.0,
                        changeAmount = 0.0,
                        changePercentage = "",
                        volume = "",
                        type = "watchlist"
                    )
                    stockDao.insertStock(stock)
                }
            }

            // Use the safe method to avoid duplicates
            watchlistDao.addStockToWatchlist(WatchlistStockCrossRef(watchlistId, symbol))
            Timber.tag("watchlist").d("Adding stock to watchlist: $symbol, ${WatchlistStockCrossRef(watchlistId, symbol)}")
            Resource.Success(Unit)
        } catch (e: Exception) {
            Timber.tag("StockRepository").e(e, "Error adding to watchlist: ${e.message}")
            Resource.Error("Failed to add to watchlist: ${e.localizedMessage ?: "Unknown error"}")
        }
    }
    override suspend fun ensureDefaultWatchlistExists(): Long {
        return try {
            val watchlists = watchlistDao.getWatchlists().first()
            if (watchlists.isEmpty()) {
                // Create a default watchlist
                watchlistDao.insertWatchlist(WatchlistEntity(name = "My Watchlist"))
            } else {
                watchlists.first().id
            }
        } catch (e: Exception) {
            Timber.e(e, "Error ensuring default watchlist exists")
            // Try to create a watchlist as fallback
            try {
                watchlistDao.insertWatchlist(WatchlistEntity(name = "My Watchlist"))
            } catch (e2: Exception) {
                Timber.e(e2, "Failed to create fallback watchlist")
                1L // Return a default ID
            }
        }
    }

    override suspend fun removeFromWatchlist(watchlistId: Long, symbol: String): Resource<Unit> {
        return try {
            watchlistDao.removeStockFromWatchlistSafe(watchlistId, symbol)

            Timber.tag("remove").d("Stock removed from watchlist pppp: $symbol")
            Resource.Success(Unit)
        } catch (e: Exception) {
            Timber.tag("StockRepository").e(e, "Error removing from watchlist")
            Resource.Error(e.localizedMessage ?: "Unknown error")
        }
    }

    override fun getWatchlistStocks(watchlistId: Long): Flow<List<Stock>> {
        return watchlistDao.getStocksForWatchlist(watchlistId).map { entities ->
            entities.map { it.toStock() }
        }
    }

    override suspend fun isStockInWatchlist(watchlistId: Long, symbol: String): Boolean {
        return try {
            watchlistDao.isStockInWatchlist(watchlistId, symbol)
        } catch (e: Exception) {
            Timber.tag("StockRepository").e(e, "Error checking if stock is in watchlist")
            false
        }
    }


    // Extension functions to convert entities to domain models
    private fun StockEntity.toStock(): Stock {
        return Stock(
            symbol = symbol,
            name = name,
            price = price,
            changeAmount = changeAmount,
            changePercentage = changePercentage,
            volume = volume
        )
    }
    private fun WatchlistEntity.toWatchlist(): Watchlist {
        return Watchlist(
            id = id,
            name = name,
            createdAt = createdAt
        )
    }
    override suspend fun getStocksByType(type: String, page: Int): Resource<List<Stock>> {
        return try {
            // Get the entities directly (not as Flow)
            val entities = when (type) {
                "gainer" -> stockDao.getStocksByTypeOnce("gainer")
                "loser" -> stockDao.getStocksByTypeOnce("loser")
                "active" -> stockDao.getStocksByTypeOnce("active")
                else -> emptyList()
            }

            Resource.Success(entities.map { it.toStock() })
        } catch (e: Exception) {
            Timber.tag("StockRepository").e(e, "Error getting stocks by type: $type")
            Resource.Error(e.localizedMessage ?: "Unknown error")
        }
    }

    fun getStocksByTypeFlow(type: String): Flow<List<Stock>> {
        return stockDao.getStocksByType(type).map { entities ->
            entities.map { it.toStock() }
        }
    }

    override suspend fun deleteWatchlist(watchlistId: Long): Resource<Unit> {
        return try {
            // First, remove all stock associations from this watchlist
            // (This is important to maintain database integrity)
            watchlistDao.removeAllStocksFromWatchlist(watchlistId)

            // Then delete the watchlist itself
            watchlistDao.deleteWatchlist(watchlistId)

            Resource.Success(Unit)
        } catch (e: Exception) {
            Timber.tag("StockRepository").e(e, "Error deleting watchlist")
            Resource.Error(e.localizedMessage ?: "Failed to delete watchlist")
        }
    }

    override fun getWatchlistStockCount(watchlistId: Long): Flow<Int> {
        return watchlistDao.getWatchlistStockCount(watchlistId)
            .catch { e ->
                Timber.tag("StockRepository").e(e, "Error getting watchlist stock count flow")
                emit(0)
            }
    }
}
