package com.example.stockplatform.ui.screens.watchlist

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockplatform.data.model.ApiStockDto
import com.example.stockplatform.domain.model.Resource
import com.example.stockplatform.domain.model.Stock
import com.example.stockplatform.domain.model.Watchlist
import com.example.stockplatform.domain.repository.StockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class WatchlistViewModel @Inject constructor(
    private val repository: StockRepository
) : ViewModel() {

    private val _watchlists = MutableStateFlow<List<Watchlist>>(emptyList())
    val watchlists: StateFlow<List<Watchlist>> = _watchlists.asStateFlow()

    private val _selectedWatchlistStocks = MutableStateFlow<List<Stock>>(emptyList())
    val selectedWatchlistStocks: StateFlow<List<Stock>> = _selectedWatchlistStocks.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _showCreateDialog = MutableStateFlow(false)
    val showCreateDialog: StateFlow<Boolean> = _showCreateDialog.asStateFlow()

    private val _watchlistCounts = MutableStateFlow<Map<Long, Int>>(emptyMap())
    val watchlistCounts: StateFlow<Map<Long, Int>> = _watchlistCounts.asStateFlow()

    init {
        loadWatchlists()
    }
    fun loadWatchlists() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                repository.getWatchlists().collect { watchlists ->
                    //Log.d("WatchlistDetailScreen", "Loaded watchlists: $watchlists")
                    _watchlists.value = watchlists
                    //Log.d("WatchlistDetailScreen", "Watchlists loaded successfully: ${_watchlists.value}")
                    val counts = mutableMapOf<Long, Int>()
                    watchlists.forEach { watchlist ->
                        repository.getWatchlistStockCount(watchlist.id).collect { count ->
                            counts[watchlist.id] = count
                        }
                    }
                    _watchlistCounts.value = counts
                    _isLoading.value = false
                }
                //Log.d("WatchlistDetailScreen", "Watchlists loaded successfully --- : ${_watchlists.value}")
            } catch (e: Exception) {
                //Log.e("WatchlistDetailScreen", "Failed to load watchlists: ${e.message}")
                _error.value = "Failed to load watchlists: ${e.message}"
                _isLoading.value = false
            }
        }
    }
    private suspend fun refreshWatchlistCounts() {
        val counts = mutableMapOf<Long, Int>()
        _watchlists.value.forEach { watchlist ->
            repository.getWatchlistStockCount(watchlist.id).collect { count ->
                counts[watchlist.id] = count
            }
        }
        _watchlistCounts.value = counts
    }

    fun selectWatchlist(watchlistId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                repository.getWatchlistStocks(watchlistId).collect { stocks ->
                    _selectedWatchlistStocks.value = stocks
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = "Failed to load watchlist stocks: ${e.message}"
                _isLoading.value = false
            }
        }
    }
    private val _createdWatchlistId = MutableStateFlow<Long?>(null)
    val createdWatchlistId: StateFlow<Long?> = _createdWatchlistId.asStateFlow()

    fun clearCreatedWatchlistId() {
        _createdWatchlistId.value = null
    }
    fun createWatchlist(name: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val result = repository.createWatchlist(name)
                if (result is Resource.Success) {
                    _createdWatchlistId.value = result.data
                    loadWatchlists() // Reload the watchlists
                } else if (result is Resource.Error) {
                    _error.value = result.message
                }
            } catch (e: Exception) {
                _error.value = "Failed to create watchlist: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteWatchlist(watchlistId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val result = repository.deleteWatchlist(watchlistId)
                if (result is Resource.Success) {
                    loadWatchlists() // Reload the watchlists
                } else if (result is Resource.Error) {
                    _error.value = result.message
                }
            } catch (e: Exception) {
                _error.value = "Failed to delete watchlist: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addToWatchlist(watchlistId: Long, symbol: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val result = repository.addToWatchlist(watchlistId, symbol)
                if (result is Resource.Error) {
                    _error.value = result.message
                } else {
                    // Refresh counts after adding
                    refreshWatchlistCounts()
                }
            } catch (e: Exception) {
                _error.value = "Failed to add to watchlist: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun showCreateDialog() {
        _showCreateDialog.value = true
    }

    fun hideCreateDialog() {
        _showCreateDialog.value = false
    }

    fun clearError() {
        _error.value = null
    }
}