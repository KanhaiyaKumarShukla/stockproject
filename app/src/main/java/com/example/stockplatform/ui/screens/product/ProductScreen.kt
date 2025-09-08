package com.example.stockplatform.ui.screens.product

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.stockplatform.domain.model.CompanyOverview
import com.example.stockplatform.domain.model.TimeSeriesDataPoint
import com.example.stockplatform.ui.screens.components.CompanyOverviewSection
import com.example.stockplatform.ui.screens.components.ErrorMessage
import com.example.stockplatform.ui.screens.components.LoadingIndicator
import com.example.stockplatform.ui.screens.components.StockChart
import com.example.stockplatform.ui.screens.dialog.AddToWatchlistDialog
import com.example.stockplatform.ui.screens.watchlist.WatchlistViewModel
import timber.log.Timber
import kotlin.io.path.Path
import kotlin.io.path.moveTo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductScreen(symbol: String, navController: NavController) {
    val viewModel: ProductViewModel = hiltViewModel()
    val watchlistViewModel: WatchlistViewModel = hiltViewModel()
    var selectedTimeRange by remember { mutableStateOf(TimeRange.ONE_DAY) }
    var showWatchlistDialog by remember { mutableStateOf(false) }

    val companyOverview by viewModel.companyOverview.collectAsState()
    val timeSeries by viewModel.timeSeries.collectAsState()
    val isInWatchlist by viewModel.isInWatchlist.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(symbol) {
        viewModel.loadProductData(symbol)
        watchlistViewModel.loadWatchlists()
    }

    // Load data when time range changes
    LaunchedEffect(selectedTimeRange) {
        viewModel.setTimeRange(selectedTimeRange)
    }

    LaunchedEffect(showWatchlistDialog) {
        if (showWatchlistDialog) {
            watchlistViewModel.loadWatchlists()
        }
    }

    // In ProductScreen, add this to watch for newly created watchlists
    val createdWatchlistId by watchlistViewModel.createdWatchlistId.collectAsState()

    LaunchedEffect(createdWatchlistId) {
        createdWatchlistId?.let { watchlistId ->
            viewModel.addToSpecificWatchlist(watchlistId)
            watchlistViewModel.clearCreatedWatchlistId()
            showWatchlistDialog = false
        }
    }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = symbol,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                actions = {
                    IconButton(
                        onClick = {
                            if (isInWatchlist) {
                                viewModel.toggleWatchlist()
                            } else {
                                showWatchlistDialog = true
                            }
                            Timber.tag("remove").d("watchlist button clicked: {$isInWatchlist}")
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        if (error != null && error!!.contains("watchlist", ignoreCase = true)) {
                            // Show error icon if watchlist operation failed
                            Icon(
                                imageVector = Icons.Default.Error,
                                contentDescription = "Watchlist error",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(28.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (isInWatchlist) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = if (isInWatchlist) "Remove from watchlist" else "Add to watchlist",
                                tint = if (isInWatchlist) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (error != null) {
            ErrorMessage(
                message = error!!,
                onRetry = { viewModel.loadProductData(symbol) },
                onDismiss = { viewModel.clearError() },
                modifier = Modifier.padding(innerPadding)
            )
        } else if (isLoading) {
            LoadingIndicator(modifier = Modifier.padding(innerPadding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp)
            ) {
                item {
                    // Current price and change
                    PriceHeader(companyOverview, timeSeries)
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }

                item {
                    // Time range selector
                    TimeRangeSelector(selectedTimeRange) { range ->
                        selectedTimeRange = range
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item {
                    // Stock chart
                    StockChart(timeSeries, selectedTimeRange)
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }

                item {
                    // Company overview
                    CompanyOverviewSection(companyOverview)
                }
            }
            if (showWatchlistDialog) {
                AddToWatchlistDialog(
                    symbol = symbol,
                    onDismiss = { showWatchlistDialog = false },
                    onWatchlistSelected = { watchlistId ->
                        viewModel.addToSpecificWatchlist(watchlistId)
                        showWatchlistDialog = false
                    },
                    onCreateNewWatchlist = { watchlistName ->
                        watchlistViewModel.createWatchlist(watchlistName)
                    }
                )
            }
        }
    }
}

@Composable
fun PriceHeader(overview: CompanyOverview?, timeSeries: List<TimeSeriesDataPoint>) {
    // Calculate price change from time series data
    val currentPrice = timeSeries.lastOrNull()?.close ?: overview?.currentPrice ?: 0.0
    val firstPrice = timeSeries.firstOrNull()?.close ?: 0.0
    val priceChange = if (timeSeries.isNotEmpty()) currentPrice - firstPrice else overview?.priceChange ?: 0.0
    val priceChangePercent = if (firstPrice != 0.0) (priceChange / firstPrice) * 100 else overview?.priceChangePercent ?: 0.0
    val isPositive = priceChange >= 0

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "$${String.format("%.2f", currentPrice)}",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${if (isPositive) "+" else ""}${String.format("%.2f", priceChange)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (isPositive) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                    Text(
                        text = "${if (isPositive) "+" else ""}${String.format("%.2f", priceChangePercent)}%",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isPositive) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = overview?.name ?: "",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}


@Composable
fun TimeRangeSelector(selectedRange: TimeRange, onRangeSelected: (TimeRange) -> Unit) {
    val ranges = listOf(
        TimeRange.ONE_DAY,
        TimeRange.ONE_WEEK,
        TimeRange.ONE_MONTH,
        TimeRange.THREE_MONTHS,
        TimeRange.SIX_MONTHS,
        TimeRange.ONE_YEAR
    )

    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier.fillMaxWidth()
    ) {
        ranges.forEach { range ->
            FilterChip(
                selected = selectedRange == range,
                onClick = { onRangeSelected(range) },
                label = {
                    Text(
                        text = range.displayName,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
    }
}


enum class TimeRange(val displayName: String) {
    ONE_DAY("1D"),
    ONE_WEEK("1W"),
    ONE_MONTH("1M"),
    THREE_MONTHS("3M"),
    SIX_MONTHS("6M"),
    ONE_YEAR("1Y")
}