package com.example.stockplatform.ui.screens.dialog

import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.example.stockplatform.ui.screens.watchlist.WatchlistViewModel

@Composable
fun AddToWatchlistDialog(
    symbol: String,
    onDismiss: () -> Unit,
    onConfirm: (watchlistId: Long) -> Unit
) {
    val viewModel: WatchlistViewModel = hiltViewModel()
    val watchlists by viewModel.watchlists.collectAsState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to Watchlist") },
        text = {
            Column {
                if (watchlists.isEmpty()) {
                    Text("No watchlists available. Please create a watchlist first.")
                } else {
                    Text("Select a watchlist to add $symbol:")
                    Spacer(modifier = Modifier.height(16.dp))

                    LazyColumn {
                        items(watchlists.size) { i ->
                            val watchlist = watchlists[i]
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                onClick = { onConfirm(watchlist.id) }
                            ) {
                                Text(
                                    text = watchlist.name,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { /* Create new watchlist logic */ }) {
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