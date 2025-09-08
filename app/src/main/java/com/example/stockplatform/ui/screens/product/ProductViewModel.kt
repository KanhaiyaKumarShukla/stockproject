package com.example.stockplatform.ui.screens.product

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockplatform.data.model.ApiStockDto
import com.example.stockplatform.domain.model.CompanyOverview
import com.example.stockplatform.domain.model.Resource
import com.example.stockplatform.domain.model.TimeSeriesDataPoint
import com.example.stockplatform.domain.repository.StockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

// presentation/product/ProductViewModel.kt
@HiltViewModel
class ProductViewModel @Inject constructor(
    private val repository: StockRepository
) : ViewModel() {

    private val _companyOverview = MutableStateFlow<CompanyOverview?>(null)
    val companyOverview: StateFlow<CompanyOverview?> = _companyOverview.asStateFlow()

    private val _timeSeries = MutableStateFlow<List<TimeSeriesDataPoint>>(emptyList())
    val timeSeries: StateFlow<List<TimeSeriesDataPoint>> = _timeSeries.asStateFlow()

    private val _isInWatchlist = MutableStateFlow(false)
    val isInWatchlist: StateFlow<Boolean> = _isInWatchlist.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _selectedTimeRange = MutableStateFlow(TimeRange.ONE_DAY)
    val selectedTimeRange: StateFlow<TimeRange> = _selectedTimeRange.asStateFlow()

    private var currentSymbol: String = ""
    private var currentWatchlistId: Long = 1 // Default watchlist for now

    fun loadProductData(symbol: String) {
        currentSymbol = symbol
        loadCompanyOverview()
        loadTimeSeriesData()
        checkWatchlistStatus()
    }

    private fun loadCompanyOverview() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val result = repository.getCompanyOverview(currentSymbol)
                when (result) {
                    is Resource.Success -> {
                        // Check if we have at least the basic info
                        if (result.data.symbol.isNotBlank() && result.data.name.isNotBlank()) {
                            _companyOverview.value = result.data
                        } else {
                            _error.value = "Incomplete company information"
                        }
                    }
                    is Resource.Error -> _error.value = result.message
                    Resource.Loading -> { /* Handle loading if needed */ }
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load company overview"
                Timber.e(e, "Error loading company overview")
            } finally {
                Timber.tag("product").d("Company overview loaded: ${_companyOverview.value}")
                _isLoading.value = false
            }
        }
    }

    fun loadTimeSeriesData() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val result = repository.getTimeSeries(currentSymbol, _selectedTimeRange.value)
                when (result) {
                    is Resource.Success -> _timeSeries.value = result.data!!
                    is Resource.Error -> _error.value = result.message
                    else -> {}
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load time series data"
                Timber.e(e, "Error loading time series data")
            } finally {
                Timber.tag("product").d("Time series data loaded: ${_timeSeries.value}")
                _isLoading.value = false
            }
        }
    }

    fun setTimeRange(timeRange: TimeRange) {
        _selectedTimeRange.value = timeRange
        loadTimeSeriesData()
    }


    private suspend fun getDefaultWatchlistId(): Long {
        if (currentWatchlistId == 0L) {
            currentWatchlistId = repository.ensureDefaultWatchlistExists()
        }
        return currentWatchlistId
    }

    private fun checkWatchlistStatus() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val watchlistId = getDefaultWatchlistId()
                _isInWatchlist.value = repository.isStockInWatchlist(watchlistId, currentSymbol)
            } catch (e: Exception) {
                Timber.e(e, "Error checking watchlist status")
            } finally {
                Timber.tag("product").d("Watchlist status checked: ${_isInWatchlist.value}")
                _isLoading.value = false
            }
        }
    }

    fun toggleWatchlist() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val watchlistId = getDefaultWatchlistId()
                if (_isInWatchlist.value) {
                    Timber.tag("remove").d("yes")
                    val result = repository.removeFromWatchlist(watchlistId, currentSymbol)
                    if (result is Resource.Success) {
                        _isInWatchlist.value = false
                    } else if (result is Resource.Error) {
                        _error.value = result.message
                    }
                    Timber.tag("watchlist").d("Stock removed from watchlist: ${result.toString()}")
                } else {
                    Timber.tag("remove").d("no")
                    val result = repository.addToWatchlist(watchlistId, currentSymbol)
                    if (result is Resource.Success) {
                        _isInWatchlist.value = true
                    } else if (result is Resource.Error) {
                        _error.value = result.message
                    }
                }
            }  catch (e: Exception) {
                _error.value = e.message ?: "Failed to update watchlist"
                Timber.tag("watchlist").e(e, "Error updating watchlist")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addToSpecificWatchlist(watchlistId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val result = repository.addToWatchlist(watchlistId, currentSymbol)
                if (result is Resource.Success) {
                    _isInWatchlist.value = true
                    Timber.tag("watchlist").d("Stock added to specific watchlist dsfjksdf: ${result.data}")
                } else if (result is Resource.Error) {
                    _error.value = result.message
                    Timber.tag("watchlist").e("Error adding to specific watchlist: ${result.message}")
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to add to watchlist"
                Timber.tag("watchlist").e(e, "Error adding to specific watchlist")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}