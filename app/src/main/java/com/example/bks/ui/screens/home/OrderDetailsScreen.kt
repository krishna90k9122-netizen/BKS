package com.example.bks.ui.screens.home

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bks.models.MockOrder
import com.example.bks.models.ServiceType
import com.example.bks.models.icon
import com.example.bks.ui.components.BksOrderStatusPill
import com.example.bks.ui.components.BksPrimaryButton
import com.example.bks.ui.components.BksSecondaryButton
import com.example.bks.ui.components.BksSurfaceCard
import com.example.bks.ui.components.BksTopBar
import com.example.bks.ui.components.BksUiTokens
import com.example.bks.ui.theme.BksTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrderDetailsScreen(
    order: MockOrder?,
    onBackClick: () -> Unit,
    onTrackOrder: (String) -> Unit,
    onReorder: (ServiceType) -> Unit,
    onCancelOrder: (orderId: String, reason: String) -> Unit = { _, _ -> }
) {
    val colors = BksTheme.colors
    val context = LocalContext.current
    var showHelpDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            BksTopBar(
                title = "Order Details",
                subtitle = order?.let { "#${it.orderId}" } ?: "Not Found",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        if (order == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Order details unavailable.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(
                    horizontal = BksUiTokens.ScreenHorizontalPadding,
                    vertical = 14.dp
                ),
                verticalArrangement = Arrangement.spacedBy(BksUiTokens.CardSpacing)
            ) {
                item {
                    BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.goldContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = order.serviceType.icon(),
                                        contentDescription = null,
                                        tint = colors.goldAccentText,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = order.serviceTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = order.createdAtLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                            BksOrderStatusPill(status = order.status)
                        }
                    }
                }

                item {
                    BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Route Information",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.goldAccentText
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        RoutePointRow(
                            dotColor = colors.pickupGreen,
                            label = "PICKUP",
                            area = order.pickupArea,
                            address = order.pickupFullAddress
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        RoutePointRow(
                            dotColor = colors.dropOrange,
                            label = "DROP",
                            area = order.dropArea,
                            address = order.dropFullAddress
                        )
                    }
                }

                item {
                    BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Parcel & Fare Summary",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.goldAccentText
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        KeyValueRow("Parcel", order.parcelSummary)
                        if (order.weightKg > 0.0) {
                            KeyValueRow("Weight", "${order.weightKg} kg")
                        }
                        KeyValueRow("Route Distance", "${order.distanceKm} km")
                        KeyValueRow("Total Bill", order.formattedFare)
                        if (order.walletUsed > 0) {
                            KeyValueRow("BKS Wallet Used", "-₹${order.walletUsed}")
                        }
                        KeyValueRow("Settlement", "BKS Rider App")

                        HorizontalDivider(
                            color = colors.border,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Payable to Rider",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "₹${order.riderPayableAmount}",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = colors.goldAccentText
                            )
                        }
                    }
                }

                item {
                    BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(colors.goldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = colors.goldAccentText
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = order.riderName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = order.riderVehicle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            if (order.riderRating > 0f) {
                                Text(
                                    text = "★ ${order.riderRating}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.goldAccentText
                                )
                            }
                            if (order.status.isOngoing && order.riderPhone.isNotBlank()) {
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(
                                    onClick = {
                                        val cleanPhone = order.riderPhone.filter { it.isDigit() || it == '+' }
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanPhone"))
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(colors.successContainer)
                                        .border(1.dp, colors.success.copy(alpha = 0.4f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Phone,
                                        contentDescription = "Call Rider",
                                        tint = colors.success,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        if (order.status.isOngoing && !order.deliveryPin.isNullOrBlank()) {
                            HorizontalDivider(
                                color = colors.border,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.goldContainer)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = colors.goldAccentText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Delivery Verification PIN",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.textPrimary
                                    )
                                }
                                Text(
                                    text = order.deliveryPin,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = colors.goldAccentText
                                )
                            }
                        }

                        if (order.customerRating != null) {
                            HorizontalDivider(
                                color = colors.border,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                            Text(
                                text = "Your Rating: ${"★".repeat(order.customerRating)} (${order.customerRating}/5)",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.goldAccentText
                            )
                            if (!order.customerReview.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = order.customerReview,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (order.status.isOngoing) {
                            BksPrimaryButton(
                                text = "Track Live Order",
                                leadingIcon = Icons.Rounded.LocalShipping,
                                onClick = { onTrackOrder(order.orderId) }
                            )
                            OutlinedButton(
                                onClick = { showCancelDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, colors.error.copy(alpha = 0.6f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Cancel,
                                    contentDescription = null,
                                    tint = colors.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Cancel Order",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.error
                                )
                            }
                        } else {
                            BksPrimaryButton(
                                text = "Book Similar Delivery",
                                onClick = { onReorder(order.serviceType) }
                            )
                        }

                        BksSecondaryButton(
                            text = "Need Help with This Order?",
                            leadingIcon = Icons.Rounded.SupportAgent,
                            onClick = { showHelpDialog = true }
                        )
                    }
                }
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("BKS Support • Jamshedpur") },
            text = {
                Text(
                    "Need assistance with order #${order?.orderId ?: ""}? Our BKS support desk is available 24/7 at +91 657-000-0199."
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("Got it", color = colors.goldAccentText)
                }
            }
        )
    }

    if (showCancelDialog && order != null) {
        val quickReasons = listOf("Booked by mistake", "Changed pickup/drop", "Rider delay", "Other")
        var selectedReason by remember { mutableStateOf(quickReasons.first()) }
        var customNote by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            title = { Text("Cancel Order #${order.orderId}?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (order.walletUsed > 0) {
                        Text(
                            text = "₹${order.walletUsed} deducted from BKS Wallet will be refunded automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.success
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickReasons.forEach { reason ->
                            val isSelected = selectedReason == reason
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { selectedReason = reason },
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) colors.goldContainer else colors.background,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) colors.gold else colors.border
                                )
                            ) {
                                Text(
                                    text = reason,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) colors.goldAccentText else colors.textSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = customNote,
                        onValueChange = { customNote = it },
                        label = { Text("Additional Note (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val finalReason = if (customNote.isNotBlank()) "$selectedReason: ${customNote.trim()}" else selectedReason
                        onCancelOrder(order.orderId, finalReason)
                        showCancelDialog = false
                    }
                ) {
                    Text("Confirm Cancel", color = colors.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("Keep Order", color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun RoutePointRow(
    dotColor: Color,
    label: String,
    area: String,
    address: String
) {
    val colors = BksTheme.colors

    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .padding(top = 5.dp)
                .size(10.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = "$label • $area",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textPrimary
            )
            Text(
                text = address,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
        }
    }
}

@Composable
private fun KeyValueRow(label: String, value: String) {
    val colors = BksTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textPrimary
        )
    }
}
