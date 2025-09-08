package com.example.stockplatform.ui.screens.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.Icon
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.stockplatform.domain.model.CompanyOverview
import com.example.stockplatform.ui.screens.components.EmptyState
import com.example.stockplatform.ui.screens.components.ErrorMessage
import com.example.stockplatform.ui.screens.components.LoadingIndicator

@Composable
fun CompanyOverviewSection(overview: CompanyOverview?) {
    if (overview == null) return

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Company Header (unchanged)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = overview.name,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = overview.symbol,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Exchange badge
                if (!overview.exchange.isNullOrEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = overview.exchange,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Description (unchanged)
            if (!overview.description.isNullOrEmpty()) {

                var expanded by remember { mutableStateOf(false) }
                var maxLines by remember { mutableStateOf(5) }

                Text(
                    text = "Description",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = overview.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.2,
                    maxLines = if (expanded) Int.MAX_VALUE else maxLines,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = { textLayoutResult ->
                        if (!expanded && textLayoutResult.hasVisualOverflow) {
                            maxLines = 5 // Show "Read more" only when text overflows
                        }
                    }
                )
                if (maxLines == 5) {
                    TextButton(
                        onClick = { expanded = !expanded },
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Text(
                            text = if (expanded) "Read less" else "Read more",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }


                Spacer(modifier = Modifier.height(16.dp))
            }

            // Key Metrics Grid - FIXED with equal height cards
            Text(
                text = "Key Metrics",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Use a fixed grid with equal height rows
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // First row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Sector card
                    if (!overview.sector.isNullOrEmpty()) {
                        EqualHeightMetricCard(
                            title = "Sector",
                            value = overview.sector!!,
                            icon = Icons.Default.Business,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        // Empty space to maintain grid structure
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    // Industry card
                    if (!overview.industry.isNullOrEmpty()) {
                        EqualHeightMetricCard(
                            title = "Industry",
                            value = overview.industry!!,
                            icon = Icons.Filled.Domain,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        // Empty space to maintain grid structure
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                // Second row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Market Cap card
                    if (!overview.marketCap.isNullOrEmpty()) {
                        EqualHeightMetricCard(
                            title = "Market Cap",
                            value = formatMarketCap(overview.marketCap),
                            icon = Icons.Default.AttachMoney,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        // Empty space to maintain grid structure
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    // P/E Ratio card
                    if (!overview.peRatio.isNullOrEmpty()) {
                        EqualHeightMetricCard(
                            title = "P/E Ratio",
                            value = overview.peRatio!!,
                            icon = Icons.Default.TrendingUp,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        // Empty space to maintain grid structure
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                // Third row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Dividend Yield card
                    if (!overview.dividendYield.isNullOrEmpty()) {
                        EqualHeightMetricCard(
                            title = "Dividend Yield",
                            value = overview.dividendYield!!,
                            icon = Icons.Default.AccountBalance,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        // Empty space to maintain grid structure
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    // Exchange card
                    if (!overview.exchange.isNullOrEmpty()) {
                        EqualHeightMetricCard(
                            title = "Exchange",
                            value = overview.exchange!!,
                            icon = Icons.Default.Public,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        // Empty space to maintain grid structure
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun EqualHeightMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    // Use a Box with fixed height to ensure consistent card sizing
    Box(modifier = modifier) {
        Card(
            modifier = Modifier.fillMaxSize(),
            elevation = CardDefaults.cardElevation(2.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

// Add a fixed height modifier extension to ensure consistent sizing
fun Modifier.equalHeight() = this
    .heightIn(min = 80.dp) // Set a minimum height for consistency
    .defaultMinSize(minHeight = 80.dp) // Ensure minimum size


// Helper function to format market cap
private fun formatMarketCap(marketCap: String?): String {
    if (marketCap.isNullOrEmpty()) return "N/A"

    return try {
        val value = marketCap.toDoubleOrNull() ?: return marketCap

        when {
            value >= 1_000_000_000_000 -> "${(value / 1_000_000_000_000).format(2)}T"
            value >= 1_000_000_000 -> "${(value / 1_000_000_000).format(2)}B"
            value >= 1_000_000 -> "${(value / 1_000_000).format(2)}M"
            else -> marketCap
        }
    } catch (e: Exception) {
        marketCap
    }
}

// Extension function to format numbers
private fun Double.format(digits: Int): String = "%.${digits}f".format(this)