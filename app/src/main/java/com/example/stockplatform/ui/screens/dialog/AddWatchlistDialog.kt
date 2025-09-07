package com.example.stockplatform.ui.screens.dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.stockplatform.domain.model.Watchlist

import com.example.stockplatform.ui.screens.watchlist.WatchlistViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToWatchlistDialog(
    symbol: String,
    onDismiss: () -> Unit,
    onWatchlistSelected: (Long) -> Unit,
    onCreateNewWatchlist: (String) -> Unit
) {
    val viewModel: WatchlistViewModel = hiltViewModel()
    val watchlists by viewModel.watchlists.collectAsState()
    var showCreateField by remember { mutableStateOf(false) }
    var newWatchlistName by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Add $symbol to Watchlist",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Show create field if enabled
            if (showCreateField) {
                OutlinedTextField(
                    value = newWatchlistName,
                    onValueChange = { newWatchlistName = it },
                    label = { Text("Watchlist Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    singleLine = true
                )

                Button(
                    onClick = {
                        if (newWatchlistName.isNotBlank()) {
                            onCreateNewWatchlist(newWatchlistName)
                            newWatchlistName = ""
                            showCreateField = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = newWatchlistName.isNotBlank()
                ) {
                    Text("Create Watchlist")
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(modifier = Modifier.padding(vertical = 8.dp))
            }

            // Watchlist list with limited height
            if (watchlists.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 300.dp) // Limit height
                ) {
                    items(watchlists) { watchlist ->
                        WatchlistItem(
                            watchlist = watchlist,
                            onWatchlistSelected = onWatchlistSelected
                        )
                    }
                }
            } else {
                Text(
                    text = "No watchlists available",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Toggle between show create field and hide
            Button(
                onClick = { showCreateField = !showCreateField },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (showCreateField) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.primary
                )
            ) {
                Text(if (showCreateField) "Cancel" else "Create New Watchlist")
            }
        }
    }
}
@Composable
fun WatchlistItem(
    watchlist: Watchlist,
    onWatchlistSelected: (Long) -> Unit
) {
    val viewModel: WatchlistViewModel = hiltViewModel()
    val stockCount by viewModel.watchlistCounts.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onWatchlistSelected(watchlist.id) },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = watchlist.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${stockCount[watchlist.id] ?: 0} stocks",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add to watchlist",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}