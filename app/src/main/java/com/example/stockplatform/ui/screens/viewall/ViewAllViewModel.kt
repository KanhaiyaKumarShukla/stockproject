package com.example.stockplatform.ui.screens.viewall

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockplatform.data.model.ApiStockDto
import com.example.stockplatform.domain.model.Stock
import com.example.stockplatform.domain.repository.StockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

// presentation/viewall/ViewAllViewModel.kt
@HiltViewModel
class ViewAllViewModel @Inject constructor(
    private val repository: StockRepository
) : ViewModel() {

    private val _stocks = MutableStateFlow<List<Stock>>(emptyList())
    val stocks: StateFlow<List<Stock>> = _stocks.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _section = MutableStateFlow("")
    val section: StateFlow<String> = _section.asStateFlow()

    private val _page = MutableStateFlow(1)
    val page: StateFlow<Int> = _page.asStateFlow()

    private val _hasMore = MutableStateFlow(true)
    val hasMore: StateFlow<Boolean> = _hasMore.asStateFlow()

    fun loadStocks(section: String) {
        _section.value = section

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                // Load the appropriate stocks based on section
                when (section) {
                    "gainers" -> {
                        repository.getTopGainers().collect { _stocks.value = it }
                    }
                    "losers" -> {
                        repository.getTopLosers().collect { _stocks.value = it }
                    }
                    "active" -> {
                        repository.getMostActive().collect { _stocks.value = it }
                    }
                }

                // For now, we're not implementing real pagination since the API
                // doesn't support it. This is a placeholder for future implementation.
                _hasMore.value = false
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load stocks"
                Timber.e(e, "Error loading stocks for section: $section")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadMore() {
        // Placeholder for pagination implementation
        // This would increment the page and fetch more data
        // For now, we'll just set hasMore to false
        _hasMore.value = false
    }

    fun clearError() {
        _error.value = null
    }
}