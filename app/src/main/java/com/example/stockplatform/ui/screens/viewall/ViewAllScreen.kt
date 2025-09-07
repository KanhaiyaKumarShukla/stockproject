package com.example.stockplatform.ui.screens.viewall

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.stockplatform.domain.model.Stock
import com.example.stockplatform.ui.screens.components.EmptyState
import com.example.stockplatform.ui.screens.components.ErrorMessage
import com.example.stockplatform.ui.screens.components.LoadingIndicator
import com.example.stockplatform.ui.screens.explore.ExploreViewModel
import com.example.stockplatform.ui.screens.explore.StockGridItem
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.example.stockplatform.ui.screens.components.ErrorSnackbar
import com.example.stockplatform.ui.screens.explore.GridStockItem


// Update your ViewAllScreen to handle the grid layout
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewAllScreen(section: String, navController: NavController) {
    val viewModel: ExploreViewModel = hiltViewModel()

    val topGainers by viewModel.topGainers.collectAsState()
    val topLosers by viewModel.topLosers.collectAsState()
    val mostActive by viewModel.mostActive.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val showErrorSnackbar by viewModel.showErrorSnackbar.collectAsState()

    val stocks = when (section) {
        "gainers" -> topGainers
        "losers" -> topLosers
        "active" -> mostActive
        else -> emptyList()
    }

    val title = when (section) {
        "gainers" -> "Top Gainers"
        "losers" -> "Top Losers"
        "active" -> "Most Active"
        else -> "Stocks"
    }

    LaunchedEffect(Unit) {
        if (stocks.isEmpty()) {
            viewModel.loadStocks()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            if (error != null && stocks.isEmpty()) {
                ErrorMessage(
                    message = error!!,
                    onRetry = { viewModel.loadStocks() },
                    onDismiss = { viewModel.clearError() },
                    modifier = Modifier.padding(innerPadding)
                )
            } else if (isLoading && stocks.isEmpty()) {
                LoadingIndicator(modifier = Modifier.padding(innerPadding))
            } else if (stocks.isEmpty()) {
                EmptyState(
                    message = "No stocks available",
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
                // Use a grid layout for the View All screen with consistent spacing
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(stocks) { stock ->
                        GridStockItem(
                            stock = stock,
                            onClick = { navController.navigate("product/${stock.symbol}") },
                            modifier = Modifier.aspectRatio(0.9f) // Consistent aspect ratio
                        )
                    }
                }
            }

            if (showErrorSnackbar && error != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp)
                ) {
                    ErrorSnackbar(
                        errorMessage = error!!,
                        onRetry = { viewModel.loadStocks() },
                        onDismiss = { viewModel.dismissErrorSnackbar() }
                    )
                }
            }
        }
    }
}