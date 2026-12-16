package com.example.bks.ui.screens.tracking

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bks.models.BksAddress
import com.example.bks.models.MockOrder
import com.example.bks.models.OrderChatMessage
import com.example.bks.models.OrderStatus
import com.example.bks.ui.components.BksOrderStatusPill
import com.example.bks.ui.components.BksPrimaryButton
import com.example.bks.ui.components.BksSurfaceCard
import com.example.bks.ui.components.BksTopBar
import com.example.bks.ui.components.BksUiTokens
import com.example.bks.ui.components.OsmLiveTrackingMap
import com.example.bks.ui.theme.BksTheme
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiveTrackingScreen(
    order: MockOrder?,
    onUpdateStatus: (String, OrderStatus) -> Unit,
    onProceedToRating: (String) -> Unit,
    onBackClick: () -> Unit,
    savedAddresses: List<BksAddress> = emptyList(),
    chatMessages: List<OrderChatMessage> = emptyList(),
    onRefreshOrder: () -> Unit = {},
    onSendMessage: (String) -> Unit = {},
    onCancelOrder: (orderId: String, reason: String) -> Unit = { _, _ -> }
) {
    val colors = BksTheme.colors
    val context = LocalContext.current
    val timeline = OrderStatus.trackingTimelineSteps
    var autoSimulate by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }
    var showChatDialog by remember { mutableStateOf(false) }

    val currentStepIndex = if (order == null) {
        0
    } else {
        timeline.indexOf(order.status).coerceAtLeast(0)
    }

    // Sync initial order & chat messages from backend + poll while ongoing
    LaunchedEffect(order?.orderId, order?.status) {
        if (order != null) {
            onRefreshOrder()
            while (order.status.isOngoing) {
                delay(6000)
                onRefreshOrder()
            }
        }
    }

    LaunchedEffect(autoSimulate, order?.status) {
        if (autoSimulate && order != null && currentStepIndex < timeline.lastIndex) {
            delay(2600)
            val nextStatus = timeline[currentStepIndex + 1]
            onUpdateStatus(order.orderId, nextStatus)
            if (nextStatus == OrderStatus.DELIVERED) {
                autoSimulate = false
            }
        }
    }

    val targetProgress = when (order?.status) {
        OrderStatus.BOOKING_CONFIRMED -> 0.05f
        OrderStatus.RIDER_ASSIGNED -> 0.14f
        OrderStatus.RIDER_REACHED_PICKUP -> 0.25f
        OrderStatus.PARCEL_PICKED_UP -> 0.42f
        OrderStatus.IN_TRANSIT -> 0.66f
        OrderStatus.NEAR_DESTINATION -> 0.88f
        OrderStatus.DELIVERED -> 1.0f
        else -> 0.5f
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            BksTopBar(
                title = "Live Order Tracking",
                subtitle = order?.let { "#${it.orderId} • ${it.serviceTitle}" } ?: "Order Tracking",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            if (order != null && order.status == OrderStatus.DELIVERED) {
                Surface(
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border),
                    shadowElevation = if (colors.isDark) 0.dp else 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(
                                horizontal = BksUiTokens.ScreenHorizontalPadding,
                                vertical = 12.dp
                            )
                    ) {
                        BksPrimaryButton(
                            text = "Delivery Completed • Rate Rider",
                            trailingIcon = Icons.Rounded.Star,
                            onClick = { onProceedToRating(order.orderId) }
                        )
                    }
                }
            }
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
                    text = "Order not found.",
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
                    val pickupHub = savedAddresses.find {
                        order.pickupArea.contains(it.areaName, ignoreCase = true)
                    }
                    val dropHub = savedAddresses.find {
                        order.dropArea.contains(it.areaName, ignoreCase = true)
                    }
                    val animatedRouteProgress by animateFloatAsState(
                        targetValue = targetProgress,
                        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                        label = "osm_rider_progress"
                    )
                    LiveTrackingRouteMap(
                        pickupArea = order.pickupArea.substringBefore(","),
                        dropArea = order.dropArea.substringBefore(","),
                        pickupLat = order.pickupLat ?: pickupHub?.lat ?: 22.8135,
                        pickupLng = order.pickupLng ?: pickupHub?.lng ?: 86.1679,
                        dropLat = order.dropLat ?: dropHub?.lat ?: 22.7925,
                        dropLng = order.dropLng ?: dropHub?.lng ?: 86.1842,
                        progress = animatedRouteProgress,
                        distanceKm = order.distanceKm,
                        etaLabel = order.etaLabel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(235.dp)
                    )
                }

                item {
                    BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = order.status.displayLabel,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.goldAccentText
                                )
                                Text(
                                    text = "${order.distanceKm} km route • ${order.etaLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            BksOrderStatusPill(status = order.status)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.background)
                                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Live Route Preview",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted,
                                modifier = Modifier.weight(1f)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(
                                            enabled = currentStepIndex < timeline.lastIndex
                                        ) {
                                            autoSimulate = !autoSimulate
                                        },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (autoSimulate) colors.gold else colors.surface,
                                    border = BorderStroke(1.dp, colors.border)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (autoSimulate) {
                                                Icons.Rounded.Pause
                                            } else {
                                                Icons.Rounded.PlayArrow
                                            },
                                            contentDescription = null,
                                            tint = if (autoSimulate) colors.onGold else colors.goldAccentText,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = if (autoSimulate) "Pause" else "Simulate",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (autoSimulate) colors.onGold else colors.goldAccentText
                                        )
                                    }
                                }

                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(
                                            enabled = currentStepIndex < timeline.lastIndex
                                        ) {
                                            autoSimulate = false
                                            onUpdateStatus(
                                                order.orderId,
                                                timeline[currentStepIndex + 1]
                                            )
                                        },
                                    shape = RoundedCornerShape(8.dp),
                                    color = colors.surface,
                                    border = BorderStroke(1.dp, colors.border)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SkipNext,
                                            contentDescription = null,
                                            tint = colors.textPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "Next",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    val initials = order.riderName
                        .split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .joinToString("") { it.first().uppercase() }
                        .ifBlank { "BK" }

                    BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(colors.goldContainer)
                                    .border(1.5.dp, colors.gold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = colors.goldAccentText
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = order.riderName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = "Verified",
                                        tint = colors.success,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = order.riderVehicle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = "★ ${order.riderRating} • BKS Delivery Partner",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.goldAccentText
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(
                                    onClick = {
                                        val cleanPhone = order.riderPhone.filter { it.isDigit() || it == '+' }
                                        if (cleanPhone.isNotBlank()) {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanPhone"))
                                                )
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(colors.successContainer)
                                        .border(1.dp, colors.success.copy(alpha = 0.4f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Phone,
                                        contentDescription = "Call Rider",
                                        tint = colors.success,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { showChatDialog = true },
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(colors.goldContainer)
                                        .border(1.dp, colors.gold.copy(alpha = 0.45f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChatBubbleOutline,
                                        contentDescription = "Chat with Rider",
                                        tint = colors.goldAccentText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        if (order.status.isOngoing && !order.deliveryPin.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.goldContainer)
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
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
                                        text = "Share Delivery PIN • Rider App Bill: ₹${order.riderPayableAmount}",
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
                    }
                }

                item {
                    BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Order Status Timeline",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        timeline.forEachIndexed { idx, stepStatus ->
                            val isDone = idx < currentStepIndex ||
                                (order.status == OrderStatus.DELIVERED && idx == currentStepIndex)
                            val isCurrent = idx == currentStepIndex && order.status != OrderStatus.DELIVERED
                            val isLast = idx == timeline.lastIndex

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isDone -> colors.success
                                                    isCurrent -> colors.gold
                                                    else -> colors.surfaceElevated
                                                }
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = when {
                                                    isDone -> colors.success
                                                    isCurrent -> colors.gold
                                                    else -> colors.border
                                                },
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isDone) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        } else if (isCurrent) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.onGold)
                                            )
                                        }
                                    }

                                    if (!isLast) {
                                        Box(
                                            modifier = Modifier
                                                .width(2.dp)
                                                .height(26.dp)
                                                .background(
                                                    if (isDone) colors.success else colors.border
                                                )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(bottom = if (isLast) 0.dp else 14.dp)
                                ) {
                                    Text(
                                        text = stepStatus.displayLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = when {
                                            isCurrent -> colors.goldAccentText
                                            isDone -> colors.textPrimary
                                            else -> colors.textMuted
                                        }
                                    )
                                    if (isCurrent) {
                                        Text(
                                            text = order.etaLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (order.status.isOngoing) {
                    item {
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
                    }
                }
            }
        }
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

    if (showChatDialog && order != null) {
        LiveRiderChatDialog(
            riderName = order.riderName,
            messages = chatMessages,
            onSendMessage = onSendMessage,
            onDismiss = { showChatDialog = false }
        )
    }
}

@Composable
private fun LiveTrackingRouteMap(
    pickupArea: String,
    dropArea: String,
    pickupLat: Double,
    pickupLng: Double,
    dropLat: Double,
    dropLng: Double,
    progress: Float,
    distanceKm: Double,
    etaLabel: String,
    modifier: Modifier = Modifier
) {
    val colors = BksTheme.colors

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(colors.mapBackground)
            .border(1.dp, colors.border, RoundedCornerShape(20.dp))
    ) {
        OsmLiveTrackingMap(
            pickupLat = pickupLat,
            pickupLng = pickupLng,
            dropLat = dropLat,
            dropLng = dropLng,
            pickupArea = pickupArea,
            dropArea = dropArea,
            progress = progress,
            modifier = Modifier.fillMaxSize()
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.surface.copy(alpha = 0.92f))
                .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalShipping,
                contentDescription = null,
                tint = colors.goldAccentText,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$pickupArea → $dropArea • $distanceKm km",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textPrimary
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.gold)
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = etaLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = colors.onGold
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LiveRiderChatDialog(
    riderName: String,
    messages: List<OrderChatMessage>,
    onSendMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = BksTheme.colors
    val displayMessages = remember(messages) {
        if (messages.isEmpty()) {
            listOf(
                OrderChatMessage(
                    id = "welcome",
                    isFromCustomer = false,
                    message = "Namaste! Main aapka BKS rider hoon, route par hoon."
                )
            )
        } else {
            messages
        }
    }
    var draft by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.textPrimary,
        title = { Text("Chat with $riderName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.background)
                        .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    displayMessages.takeLast(5).forEach { chat ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = if (chat.isFromCustomer) Alignment.CenterEnd else Alignment.CenterStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (chat.isFromCustomer) colors.gold else colors.surfaceElevated)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = chat.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (chat.isFromCustomer) colors.onGold else colors.textPrimary
                                )
                            }
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("At gate", "Call on arrival", "Coming down").forEach { quick ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onSendMessage(quick) },
                            shape = RoundedCornerShape(50),
                            color = colors.goldContainer
                        ) {
                            Text(
                                text = quick,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.goldAccentText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Message rider...") },
                        singleLine = true
                    )
                    IconButton(
                        onClick = {
                            if (draft.isNotBlank()) {
                                onSendMessage(draft.trim())
                                draft = ""
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send",
                            tint = colors.goldAccentText
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = colors.goldAccentText)
            }
        }
    )
}
