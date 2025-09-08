package com.example.stockplatform.ui.screens.explore

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockplatform.data.model.ApiStockDto
import com.example.stockplatform.domain.model.Resource
import com.example.stockplatform.domain.model.Stock
import com.example.stockplatform.domain.repository.StockRepository
import com.example.stockplatform.utils.NetworkException
import com.example.stockplatform.utils.NoNetworkException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val repository: StockRepository
) : ViewModel() {

    private val _topGainers = MutableStateFlow<List<Stock>>(emptyList())
    val topGainers: StateFlow<List<Stock>> = _topGainers.asStateFlow()

    private val _topLosers = MutableStateFlow<List<Stock>>(emptyList())
    val topLosers: StateFlow<List<Stock>> = _topLosers.asStateFlow()

    private val _mostActive = MutableStateFlow<List<Stock>>(emptyList())
    val mostActive: StateFlow<List<Stock>> = _mostActive.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _showErrorSnackbar = MutableStateFlow(false)
    val showErrorSnackbar: StateFlow<Boolean> = _showErrorSnackbar.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Stock>>(emptyList())
    val searchResults: StateFlow<List<Stock>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        observeStocks()
    }

    private fun observeStocks() {
        viewModelScope.launch {
            repository.getTopGainers().collect { _topGainers.value = it }
        }

        viewModelScope.launch {
            repository.getTopLosers().collect { _topLosers.value = it }
        }

        viewModelScope.launch {
            repository.getMostActive().collect { _mostActive.value = it }
        }
    }

    fun loadStocks() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _showErrorSnackbar.value = false

            try {
                repository.refreshTopGainersLosers()
            } catch (e: NoNetworkException) {
                _error.value = "No internet connection. Please check your network settings."
                _showErrorSnackbar.value = true
            } catch (e: NetworkException) {
                _error.value = e.message
                _showErrorSnackbar.value = true
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load stocks"
                _showErrorSnackbar.value = true
                //Timber.e(e, "Error loading stocks")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun searchStocks(query: String) {
        viewModelScope.launch {
            _isSearching.value = true
            _searchQuery.value = query
            _error.value = null
            _showErrorSnackbar.value = false

            if (query.isBlank()) {
                _searchResults.value = emptyList()
                _isSearching.value = false
                return@launch
            }

            try {
                val result = repository.searchStocks(query)
                when (result) {
                    is Resource.Success -> _searchResults.value = result.data ?: emptyList()
                    is Resource.Error -> {
                        _error.value = result.message
                        _showErrorSnackbar.value = true
                    }
                    is Resource.Loading -> _isSearching.value = true
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to search stocks"
                _showErrorSnackbar.value = true
                //Timber.e(e, "Error searching stocks")
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _searchResults.value = emptyList()
    }

    fun clearError() {
        _error.value = null
        _showErrorSnackbar.value = false
    }

    fun dismissErrorSnackbar() {
        _showErrorSnackbar.value = false
    }
}