package com.example.bks.ui.screens.booking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bks.models.BookingConfirmationDraft
import com.example.bks.models.OfferCoupon
import com.example.bks.models.icon
import com.example.bks.ui.components.BksPrimaryButton
import com.example.bks.ui.components.BksSurfaceCard
import com.example.bks.ui.components.BksTopBar
import com.example.bks.ui.components.BksUiTokens
import com.example.bks.ui.components.BookingSummaryRow
import com.example.bks.ui.components.JamshedpurMapPreview
import com.example.bks.ui.theme.BksTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookingConfirmationScreen(
    draft: BookingConfirmationDraft?,
    onBackClick: () -> Unit,
    onConfirmBooking: () -> Unit,
    walletBalance: Int = 0,
    onToggleWalletBonus: (Boolean) -> Unit = {},
    availableCoupons: List<OfferCoupon> = emptyList(),
    couponStatusMessage: String? = null,
    couponIsError: Boolean = false,
    onApplyCoupon: (String) -> Unit = {},
    onRemoveCoupon: () -> Unit = {},
    isSubmitting: Boolean = false,
    errorMessage: String? = null
) {
    val colors = BksTheme.colors
    var couponInput by remember(draft?.couponCode) {
        mutableStateOf(draft?.couponCode.orEmpty())
    }
    val totalBill = draft?.totalFareRupees ?: 0
    val walletDeducted = if (draft != null && draft.useWalletBonus && walletBalance > 0 && totalBill > 0) {
        minOf(walletBalance, totalBill)
    } else {
        0
    }
    val riderPayable = (totalBill - walletDeducted).coerceAtLeast(0)

    Scaffold(
        containerColor = colors.background,
        topBar = {
            BksTopBar(
                title = "Booking Confirmation",
                subtitle = draft?.serviceTitle ?: "Review Summary",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            if (draft != null) {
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Payable in Rider App",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                            Text(
                                text = if (draft.totalFareRupees != null) "₹$riderPayable" else draft.pricingHeadline,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = colors.goldAccentText
                            )
                        }

                        if (!errorMessage.isNullOrBlank()) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.error,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        BksPrimaryButton(
                            text = if (isSubmitting) "Booking Now..." else "Book Now",
                            isLoading = isSubmitting,
                            trailingIcon = Icons.Rounded.CheckCircle,
                            onClick = onConfirmBooking
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        if (draft == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No active booking summary.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    horizontal = BksUiTokens.ScreenHorizontalPadding,
                    vertical = 14.dp
                ),
                verticalArrangement = Arrangement.spacedBy(BksUiTokens.CardSpacing)
            ) {
                item {
                    BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.goldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = draft.serviceType.icon(),
                                    contentDescription = null,
                                    tint = colors.goldAccentText,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = draft.serviceTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "${draft.distanceKm} km • ${draft.estimatedTimeLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.goldAccentText
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        JamshedpurMapPreview(
                            selectedLocation = draft.dropAddress,
                            secondaryLocation = draft.pickupAddress,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        )
                    }
                }

                item {
                    BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Pickup & Drop Details",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.goldAccentText
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 5.dp)
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(colors.success)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "PICKUP • ${draft.pickupAddress.areaName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = draft.pickupAddress.fullAddress,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = "${draft.pickupContactName} (${draft.pickupContactPhone})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.goldAccentText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 5.dp)
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(colors.gold)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "DROP • ${draft.dropAddress.areaName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = draft.dropAddress.fullAddress,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = "${draft.recipientName} (${draft.recipientPhone})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.goldAccentText
                                )
                            }
                        }
                    }
                }

                item {
                    BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Parcel / Shipment Details",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.goldAccentText
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        BookingSummaryRow(label = "Item", value = draft.itemTitle)
                        if (draft.dimensionsText.isNotBlank()) {
                            BookingSummaryRow(label = "Specs", value = draft.dimensionsText)
                        }
                        if (draft.isFragile) {
                            BookingSummaryRow(
                                label = "Handling",
                                value = "Fragile • Extra Care",
                                highlightValue = true
                            )
                        }
                        if (draft.itemDetails.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = draft.itemDetails,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }

                item {
                    BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocalOffer,
                                contentDescription = null,
                                tint = colors.goldAccentText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Apply Coupon Code",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.goldAccentText
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = couponInput,
                                onValueChange = { couponInput = it.uppercase() },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("e.g. BKSJSR") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                            if (draft.couponCode != null) {
                                TextButton(onClick = onRemoveCoupon) {
                                    Text("Remove", color = colors.error)
                                }
                            } else {
                                TextButton(
                                    onClick = { onApplyCoupon(couponInput) },
                                    enabled = couponInput.isNotBlank() && !isSubmitting
                                ) {
                                    Text("Apply", color = colors.goldAccentText)
                                }
                            }
                        }

                        if (availableCoupons.isNotEmpty() && draft.couponCode == null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                availableCoupons.forEach { c ->
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                couponInput = c.code
                                                onApplyCoupon(c.code)
                                            },
                                        shape = RoundedCornerShape(50),
                                        color = colors.goldContainer
                                    ) {
                                        Text(
                                            text = "${c.code} • ${c.title}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.goldAccentText,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (!couponStatusMessage.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = couponStatusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (couponIsError) colors.error else colors.success
                            )
                        }
                    }
                }

                item {
                    BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Bill Summary & Rider Settlement",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.goldAccentText
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        BookingSummaryRow(label = "Distance", value = "${draft.distanceKm} km")
                        if (draft.discountRupees > 0 && draft.couponCode != null) {
                            BookingSummaryRow(
                                label = "Coupon (${draft.couponCode})",
                                value = "-₹${draft.discountRupees}",
                                highlightValue = true
                            )
                        }
                        if (draft.totalFareRupees != null) {
                            BookingSummaryRow(label = "Total Delivery Bill", value = "₹$totalBill")
                        }
                        if (walletBalance > 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = colors.goldAccentText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Use BKS Wallet (₹$walletBalance)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textPrimary
                                    )
                                }
                                Switch(
                                    checked = draft.useWalletBonus,
                                    onCheckedChange = onToggleWalletBonus,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = colors.onGold,
                                        checkedTrackColor = colors.gold
                                    )
                                )
                            }
                        }
                        if (walletDeducted > 0) {
                            BookingSummaryRow(
                                label = "BKS Wallet Deducted",
                                value = "-₹$walletDeducted",
                                highlightValue = true
                            )
                        }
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
                                text = if (draft.totalFareRupees != null) "₹$riderPayable" else draft.pricingHeadline,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = colors.goldAccentText
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "No payment gateway needed. Remaining bill will be settled directly via the BKS Rider App.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }
    }
}
