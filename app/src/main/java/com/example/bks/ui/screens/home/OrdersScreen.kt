package com.example.bks.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.bks.data.CustomerUiState
import com.example.bks.models.OrderHistoryFilter
import com.example.bks.models.ServiceType
import com.example.bks.ui.components.BksCustomerBottomBar
import com.example.bks.ui.components.BksOrderSummaryCard
import com.example.bks.ui.components.BksSurfaceCard
import com.example.bks.ui.components.BksTopBar
import com.example.bks.ui.components.BksUiTokens
import com.example.bks.ui.components.CustomerBottomTab
import com.example.bks.ui.theme.BksTheme

@Composable
fun OrdersScreen(
    uiState: CustomerUiState,
    onFilterSelected: (OrderHistoryFilter) -> Unit,
    onOrderClick: (String) -> Unit,
    onTrackOrderClick: (String) -> Unit,
    onReorderClick: (ServiceType) -> Unit,
    onBottomTabSelected: (CustomerBottomTab) -> Unit
) {
    val colors = BksTheme.colors

    Scaffold(
        containerColor = colors.background,
        topBar = {
            BksTopBar(
                title = "My Orders",
                subtitle = "${uiState.orders.size} total bookings in Jamshedpur"
            )
        },
        bottomBar = {
            BksCustomerBottomBar(
                selectedTab = CustomerBottomTab.ORDERS,
                onTabSelected = onBottomTabSelected
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyRow(
                contentPadding = PaddingValues(
                    horizontal = BksUiTokens.ScreenHorizontalPadding,
                    vertical = 12.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(OrderHistoryFilter.entries) { filter ->
                    val selected = filter == uiState.selectedOrderFilter
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onFilterSelected(filter) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) colors.goldContainer else colors.surface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) colors.gold else colors.border
                        )
                    ) {
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) colors.goldAccentText else colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            if (uiState.filteredOrders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(BksUiTokens.ScreenHorizontalPadding),
                    contentAlignment = Alignment.Center
                ) {
                    BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Inventory2,
                                contentDescription = null,
                                tint = colors.goldAccentText,
                                modifier = Modifier.size(42.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No ${uiState.selectedOrderFilter.label.lowercase()} orders",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Your BKS bookings will appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = BksUiTokens.ScreenHorizontalPadding,
                        vertical = 6.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(BksUiTokens.CardSpacing)
                ) {
                    items(uiState.filteredOrders, key = { it.orderId }) { order ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            BksOrderSummaryCard(
                                order = order,
                                onClick = { onOrderClick(order.orderId) }
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                if (order.status.isOngoing) {
                                    TextButton(onClick = { onTrackOrderClick(order.orderId) }) {
                                        Text(
                                            text = "Track Order",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.goldAccentText
                                        )
                                    }
                                } else {
                                    TextButton(onClick = { onReorderClick(order.serviceType) }) {
                                        Text(
                                            text = "Reorder",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.goldAccentText
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}
