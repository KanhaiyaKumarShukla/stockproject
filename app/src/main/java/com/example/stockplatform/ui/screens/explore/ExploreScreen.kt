package com.example.stockplatform.ui.screens.explore

import androidx.compose.foundation.background
import com.example.stockplatform.ui.screens.components.SearchBar
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.stockplatform.domain.model.Stock
import com.example.stockplatform.ui.screens.components.EmptyState
import com.example.stockplatform.ui.screens.components.ErrorMessage
import com.example.stockplatform.ui.screens.components.ErrorSnackbar
import com.example.stockplatform.ui.screens.components.LoadingIndicator
import com.example.stockplatform.ui.screens.components.StockCard
import com.example.stockplatform.ui.screens.components.StockChart

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(navController: NavController) {
    val viewModel: ExploreViewModel = hiltViewModel()
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val topGainers by viewModel.topGainers.collectAsState()
    val topLosers by viewModel.topLosers.collectAsState()
    val mostActive by viewModel.mostActive.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val error by viewModel.error.collectAsState()
    val showErrorSnackbar by viewModel.showErrorSnackbar.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadStocks()
    }

    // Handle search when query changes
    LaunchedEffect(searchQuery) {
        if (searchQuery.length > 2) {
            viewModel.searchStocks(searchQuery)
        } else if (searchQuery.isEmpty()) {
            viewModel.clearSearch()
        }
    }

    Scaffold(
        topBar = {
            if (showSearch) {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onSearch = { /* Handle explicit search if needed */ },
                    active = showSearch,
                    onActiveChange = { showSearch = it },
                    placeholder = "Search stocks..." ,
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            modifier = Modifier.size(28.dp) // Larger search icon
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "StockHub",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    ),
                    actions = {
                        IconButton(
                            onClick = { navController.navigate("search") }
                        ) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Main content
            if (error != null && topGainers.isEmpty() && topLosers.isEmpty() && mostActive.isEmpty()) {
                // Show full error screen if no data is available
                ErrorMessage(
                    message = error!!,
                    onRetry = { viewModel.loadStocks() },
                    onDismiss = { viewModel.clearError() },
                    modifier = Modifier.padding(innerPadding)
                )
            }  else if (isLoading && topGainers.isEmpty() && !showSearch) {
                LoadingIndicator(modifier = Modifier.padding(innerPadding))
            } else if (showSearch && searchQuery.isNotEmpty()) {
                // Show search results
                if (isSearching) {
                    LoadingIndicator(modifier = Modifier.padding(innerPadding))
                } else if (searchResults.isEmpty()) {
                    EmptyState(
                        message = "No results found for \"$searchQuery\"",
                        modifier = Modifier.padding(innerPadding)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        items(searchResults) { stock ->
                            StockCard(
                                stock = stock,
                                onClick = { navController.navigate("product/${stock.symbol}") }
                            )
                        }
                    }
                }
            } else {
                // Show regular explore content
                LazyColumn(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    // Top Gainers Section
                    item {
                        SectionHeader(
                            title = "Top Gainers",
                            onClickViewAll = { navController.navigate("viewAll/gainers") }
                        )
                    }

                    if (topGainers.isEmpty()) {
                        item {
                            EmptyState(message = "No gainers available")
                        }
                    } else {
                        item {
                            // 2x2 grid for top gainers
                            val chunkedGainers = topGainers.chunked(4)
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                items(chunkedGainers) { chunk ->
                                    Box(
                                        modifier = Modifier
                                            .width((LocalConfiguration.current.screenWidthDp - 48).dp)
                                            .height(320.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            // First row of 2x2 grid
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                if (chunk.size >= 1) {
                                                    GridStockItem(
                                                        stock = chunk[0],
                                                        onClick = { navController.navigate("product/${chunk[0].symbol}") },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                } else {
                                                    PlaceholderItem(modifier = Modifier.weight(1f))
                                                }
                                                if (chunk.size >= 2) {
                                                    GridStockItem(
                                                        stock = chunk[1],
                                                        onClick = { navController.navigate("product/${chunk[1].symbol}") },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                } else {
                                                    PlaceholderItem(modifier = Modifier.weight(1f))
                                                }
                                            }

                                            // Second row of 2x2 grid
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                if (chunk.size >= 3) {
                                                    GridStockItem(
                                                        stock = chunk[2],
                                                        onClick = { navController.navigate("product/${chunk[2].symbol}") },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                } else {
                                                    PlaceholderItem(modifier = Modifier.weight(1f))
                                                }

                                                // Fourth item or placeholder
                                                if (chunk.size >= 4) {
                                                    GridStockItem(
                                                        stock = chunk[3],
                                                        onClick = { navController.navigate("product/${chunk[3].symbol}") },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }else {
                                                    PlaceholderItem(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Top Losers Section
                    item {
                        SectionHeader(
                            title = "Top Losers",
                            onClickViewAll = { navController.navigate("viewAll/losers") }
                        )
                    }

                    if (topLosers.isEmpty()) {
                        item {
                            EmptyState(message = "No losers available")
                        }
                    } else {
                        item {
                            // 2x2 grid for top losers
                            val chunkedLosers = topLosers.chunked(4)
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                items(chunkedLosers) { chunk ->
                                    Box(
                                        modifier = Modifier
                                            .width((LocalConfiguration.current.screenWidthDp - 48).dp)
                                            .height(320.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            // First row of 2x2 grid
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                if (chunk.size >= 1) {
                                                    GridStockItem(
                                                        stock = chunk[0],
                                                        onClick = { navController.navigate("product/${chunk[0].symbol}") },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                } else {
                                                    PlaceholderItem(modifier = Modifier.weight(1f))
                                                }
                                                if (chunk.size >= 2) {
                                                    GridStockItem(
                                                        stock = chunk[1],
                                                        onClick = { navController.navigate("product/${chunk[1].symbol}") },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                } else {
                                                    PlaceholderItem(modifier = Modifier.weight(1f))
                                                }
                                            }

                                            // Second row of 2x2 grid
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                if (chunk.size >= 3) {
                                                    GridStockItem(
                                                        stock = chunk[2],
                                                        onClick = { navController.navigate("product/${chunk[2].symbol}") },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                } else {
                                                    PlaceholderItem(modifier = Modifier.weight(1f))
                                                }

                                                // Fourth item or placeholder
                                                if (chunk.size >= 4) {
                                                    GridStockItem(
                                                        stock = chunk[3],
                                                        onClick = { navController.navigate("product/${chunk[3].symbol}") },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }else {
                                                    PlaceholderItem(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Most Active Section
                    item {
                        SectionHeader(
                            title = "Most Active",
                            onClickViewAll = { navController.navigate("viewAll/active") }
                        )
                    }

                    if (mostActive.isEmpty()) {
                        item {
                            EmptyState(message = "No active stocks available")
                        }
                    } else {
                        item {
                            // 2x2 grid for most active
                            val chunkedActive = mostActive.chunked(4)
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                items(chunkedActive) { chunk ->
                                    Box(
                                        modifier = Modifier
                                            .width((LocalConfiguration.current.screenWidthDp - 48).dp)
                                            .height(320.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            // First row of 2x2 grid
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                if (chunk.size >= 1) {
                                                    GridStockItem(
                                                        stock = chunk[0],
                                                        onClick = { navController.navigate("product/${chunk[0].symbol}") },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                } else {
                                                    PlaceholderItem(modifier = Modifier.weight(1f))
                                                }
                                                if (chunk.size >= 2) {
                                                    GridStockItem(
                                                        stock = chunk[1],
                                                        onClick = { navController.navigate("product/${chunk[1].symbol}") },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                } else {
                                                    PlaceholderItem(modifier = Modifier.weight(1f))
                                                }
                                            }

                                            // Second row of 2x2 grid
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                if (chunk.size >= 3) {
                                                    GridStockItem(
                                                        stock = chunk[2],
                                                        onClick = { navController.navigate("product/${chunk[2].symbol}") },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                } else {
                                                    PlaceholderItem(modifier = Modifier.weight(1f))
                                                }

                                                // Fourth item or placeholder
                                                if (chunk.size >= 4) {
                                                    GridStockItem(
                                                        stock = chunk[3],
                                                        onClick = { navController.navigate("product/${chunk[3].symbol}") },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }else {
                                                    PlaceholderItem(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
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

@Composable
fun PlaceholderItem(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = MaterialTheme.shapes.medium
            )
    )
}

@Composable
fun SectionHeader(title: String, onClickViewAll: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp) // Reduced from 16.dp to 8.dp
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        TextButton(
            onClick = onClickViewAll,
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text("View All", style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
fun GridStockItem(stock: Stock, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val isPositive = stock.changeAmount >= 0

    Card(
        modifier = modifier
            .fillMaxSize(),
        onClick = onClick,
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (isPositive) listOf(
                            Color(0xFFE8F5E9),
                            Color(0xFFC8E6C9)
                        ) else listOf(
                            Color(0xFFFFEBEE),
                            Color(0xFFFFCDD2)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp) // Reduced from 16.dp to 12.dp
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Stock symbol with icon - made more compact
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (isPositive) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                        contentDescription = if (isPositive) "Gaining" else "Losing",
                        tint = if (isPositive) Color(0xFF2E7D32) else Color(0xFFC62828),
                        modifier = Modifier.size(20.dp) // Reduced from 24.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp)) // Reduced from 8.dp
                    Text(
                        text = stock.symbol,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), // Reduced from titleLarge
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Price and change info - made more compact
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "$${stock.price}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp)) // Reduced from 8.dp

                    Text(
                        text = stock.changePercentage,
                        style = MaterialTheme.typography.bodyMedium, // Reduced from bodyLarge
                        color = if (isPositive) Color(0xFF2E7D32) else Color(0xFFC62828),
                        fontWeight = FontWeight.Medium
                    )
                }

                // Visual indicator - made thinner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp) // Reduced from 6.dp
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = if (isPositive) listOf(
                                    Color(0xFF4CAF50),
                                    Color(0xFF81C784)
                                ) else listOf(
                                    Color(0xFFF44336),
                                    Color(0xFFEF9A9A)
                                )
                            ),
                            shape = RoundedCornerShape(50)
                        )
                )
            }
        }
    }
}

// New component for grid items
@Composable
fun StockGridItem(stock: Stock, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(96.dp)
            .height(96.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stock.symbol,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "$${stock.price}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stock.changePercentage,
                color = if (stock.changeAmount >= 0) Color.Green else Color.Red,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
