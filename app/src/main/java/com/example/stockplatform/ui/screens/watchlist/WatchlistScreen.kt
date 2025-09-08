package com.example.stockplatform.ui.screens.watchlist

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.stockplatform.domain.model.Watchlist
import com.example.stockplatform.ui.screens.components.EmptyState
import com.example.stockplatform.ui.screens.components.EmptyWatchlistState
import com.example.stockplatform.ui.screens.components.ErrorMessage
import com.example.stockplatform.ui.screens.components.LoadingIndicator
import com.example.stockplatform.ui.screens.components.StockCard
import com.example.stockplatform.ui.screens.components.WatchlistItem
import timber.log.Timber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchlistScreen(navController: NavController) {
    val viewModel: WatchlistViewModel = hiltViewModel()
    val watchlists by viewModel.watchlists.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val showCreateDialog by viewModel.showCreateDialog.collectAsState()
    val watchlistCounts by viewModel.watchlistCounts.collectAsState()

    LaunchedEffect(Unit) {
        if (watchlists.isEmpty()) {
            viewModel.loadWatchlists()
        }
    }
    BackHandler {
        navController.navigate("main") {
            popUpTo("main") { inclusive = false }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Watchlists",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                navigationIcon = {
                    IconButton(onClick = {
                        navController.navigate("main") {
                            popUpTo("main") { inclusive = false }
                        }
                    }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back to Explore",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.showCreateDialog() },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            Icons.Filled.BookmarkAdd,
                            contentDescription = "Create Watchlist",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (watchlists.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { viewModel.showCreateDialog() },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Filled.BookmarkAdd, contentDescription = "Create Watchlist")
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()) {

            if (isLoading && watchlists.isEmpty()) {
                LoadingIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (error != null) {
                ErrorMessage(
                    message = error!!,
                    onRetry = { viewModel.loadWatchlists() },
                    onDismiss = { viewModel.clearError() },
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (watchlists.isEmpty()) {
                EmptyWatchlistState(
                    onCreateClick = { viewModel.showCreateDialog() },
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(watchlists, key = { it.id }) { watchlist ->
                        val stockCount = watchlistCounts[watchlist.id] ?: 0
                        WatchlistCard(
                            watchlist = watchlist,
                            stockCount = stockCount,
                            onWatchlistClick = {
                                navController.navigate("watchlist/${watchlist.id}"){
                                    launchSingleTop = true
                                }
                            },
                            onDeleteClick = { viewModel.deleteWatchlist(watchlist.id) }
                        )
                    }
                }
            }

            if (showCreateDialog) {
                CreateWatchlistDialog(
                    onDismiss = { viewModel.hideCreateDialog() },
                    onConfirm = { name -> viewModel.createWatchlist(name) }
                )
            }
        }
    }
}

@Composable
fun WatchlistCard(
    watchlist: Watchlist,
    stockCount: Int,
    onWatchlistClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        onClick = onWatchlistClick,
        modifier = Modifier.fillMaxWidth(),
        //elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondary.copy(alpha=0.2f)
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = watchlist.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Filled.BookmarkRemove,
                        contentDescription = "Delete watchlist",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // You could add stock count or preview here
            Text(
                text = "${if (stockCount == 1) "stock" else "stocks"}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Progress bar or placeholder for when stocks are loading
            if (stockCount > 0) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                    progress = 1f, // Full progress since we have stocks
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                // Optional: Show a placeholder or nothing for empty watchlists
                Text(
                    text = "Add stocks to this watchlist",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateWatchlistDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var watchlistName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Create New Watchlist",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            OutlinedTextField(
                value = watchlistName,
                onValueChange = { watchlistName = it },
                label = { Text("Watchlist Name") },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                )
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    if (watchlistName.isNotBlank()) {
                        onConfirm(watchlistName)
                        onDismiss()
                    }
                },
                enabled = watchlistName.isNotBlank()
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}


@SuppressLint("StateFlowValueCalledInComposition")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchlistDetailScreen(
    watchlistId: Long,
    navController: NavController
) {
    val viewModel: WatchlistViewModel = hiltViewModel()
    val watchlistStocks by viewModel.selectedWatchlistStocks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val watchlists by viewModel.watchlists.collectAsState()
    LaunchedEffect(watchlistId) {
        viewModel.selectWatchlist(watchlistId)

    }
    BackHandler {
        navController.popBackStack()
    }

    val watchlist = watchlists.find { it.id == watchlistId }

    Timber.tag("WatchlistDetailScreen").d("Watchlist: $watchlist, $watchlistId, ${watchlists}")

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = watchlist?.name ?: "Watchlist",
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
        Box(modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()) {

            if (isLoading && watchlistStocks.isEmpty()) {
                LoadingIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (error != null) {
                ErrorMessage(
                    message = error!!,
                    onRetry = { viewModel.selectWatchlist(watchlistId) },
                    onDismiss = { viewModel.clearError() },
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (watchlistStocks.isEmpty()) {
                EmptyState(
                    message = "No stocks in this watchlist",
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(watchlistStocks) { stock ->
                        StockCard(
                            stock = stock,
                            onClick = { navController.navigate("product/${stock.symbol}") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddToWatchlistDialog(
    symbol: String,
    onDismiss: () -> Unit,
    onConfirm: (watchlistId: Long) -> Unit,
    onCreateNew: (String) -> Unit
) {
    val viewModel: WatchlistViewModel = hiltViewModel()
    val watchlists by viewModel.watchlists.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }
    var newWatchlistName by remember { mutableStateOf("") }

    if (showCreateDialog) {
        CreateWatchlistDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { name ->
                onCreateNew(name)
                showCreateDialog = false
            }
        )
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = "Add to Watchlist",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column {
                    Text(
                        text = "Select a watchlist to add $symbol:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (watchlists.isEmpty()) {
                        Text(
                            text = "No watchlists available",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 200.dp)
                        ) {
                            items(watchlists) { watchlist ->
                                Card(
                                    onClick = { onConfirm(watchlist.id) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    elevation = CardDefaults.cardElevation(2.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                ) {
                                    Text(
                                        text = watchlist.name,
                                        modifier = Modifier.padding(16.dp),
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showCreateDialog = true }) {
                    Text("New Watchlist")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        )
    }
}