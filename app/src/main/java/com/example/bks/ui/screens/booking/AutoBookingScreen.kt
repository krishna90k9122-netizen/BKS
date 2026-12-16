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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ElectricRickshaw
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.bks.data.CustomerUiState
import com.example.bks.models.BookingConfirmationDraft
import com.example.bks.models.PaymentMethod
import com.example.bks.models.ServiceType
import com.example.bks.ui.components.BksGlassCard
import com.example.bks.ui.components.BksGlassTone
import com.example.bks.ui.components.BksPrimaryButton
import com.example.bks.ui.components.BksSurfaceCard
import com.example.bks.ui.components.BksTopBar
import com.example.bks.ui.components.BksUiTokens
import com.example.bks.ui.components.BookingLabeledField
import com.example.bks.ui.components.BookingLocationPickerCard
import com.example.bks.ui.components.BookingSummaryRow
import com.example.bks.ui.components.JamshedpurMapPreview
import com.example.bks.ui.components.RiderBillingSummaryCard
import com.example.bks.location.BksGeoService
import com.example.bks.ui.theme.BksTheme
import com.example.bks.utils.FareCalculator
import com.example.bks.utils.InputValidation
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AutoBookingScreen(
    uiState: CustomerUiState,
    onBackClick: () -> Unit,
    onProceedToConfirmation: (BookingConfirmationDraft) -> Unit
) {
    val colors = BksTheme.colors
    var pickupAddress by remember { mutableStateOf(uiState.pickupAddress) }
    var dropAddress by remember {
        mutableStateOf(
            if (uiState.dropAddress.id != uiState.pickupAddress.id) {
                uiState.dropAddress
            } else {
                uiState.savedAddresses.firstOrNull { it.id != uiState.pickupAddress.id }
                    ?: uiState.dropAddress
            }
        )
    }
    var contactName by remember { mutableStateOf(uiState.customer.name) }
    var contactPhone by remember { mutableStateOf(uiState.customer.phone) }
    var recipientName by remember { mutableStateOf("") }
    var recipientPhone by remember { mutableStateOf("") }

    val goodsTypes = listOf(
        "Shop Stock",
        "Hardware & Tools",
        "Kirana / Bulk Bags",
        "Electronics / Appliances",
        "Furniture / Small Load"
    )
    var selectedGoodsType by remember { mutableStateOf(goodsTypes.first()) }
    var goodsWeightText by remember { mutableStateOf("120") }
    var dimensionsText by remember { mutableStateOf("110 × 90 × 80 cm") }
    var notes by remember { mutableStateOf("") }
    var useWalletBonus by remember { mutableStateOf(uiState.walletBalance > 0) }

    var distanceKm by remember(pickupAddress.id, dropAddress.id) {
        mutableDoubleStateOf(
            FareCalculator.estimateMockJamshedpurDistanceKm(pickupAddress, dropAddress)
        )
    }
    LaunchedEffect(pickupAddress.lat, pickupAddress.lng, dropAddress.lat, dropAddress.lng) {
        distanceKm = BksGeoService.getDrivingRoute(pickupAddress, dropAddress).distanceKm
    }
    val estimatedMinutes = (distanceKm * 4.0).roundToInt().coerceAtLeast(18)
    val parsedWeight = goodsWeightText.toDoubleOrNull() ?: 0.0
    val isFormValid =
        InputValidation.nameError(contactName) == null &&
            InputValidation.nameError(recipientName) == null &&
            InputValidation.mobileError(recipientPhone) == null &&
            parsedWeight > 0.0

    Scaffold(
        containerColor = colors.background,
        topBar = {
            BksTopBar(
                title = "Auto Delivery",
                subtitle = "3-Wheeler Cargo • Up to 500 kg",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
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
                        text = "Review Auto Booking",
                        enabled = isFormValid,
                        trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = {
                            onProceedToConfirmation(
                                BookingConfirmationDraft(
                                    serviceType = ServiceType.AUTO_DELIVERY,
                                    serviceTitle = "Auto Delivery",
                                    pickupAddress = pickupAddress,
                                    pickupContactName = contactName,
                                    pickupContactPhone = contactPhone,
                                    pickupInstructions = notes,
                                    dropAddress = dropAddress,
                                    recipientName = recipientName,
                                    recipientPhone = recipientPhone,
                                    dropInstructions = "",
                                    itemTitle = "$selectedGoodsType ($parsedWeight kg)",
                                    itemDetails = "3-Wheeler Cargo Auto • $dimensionsText",
                                    weightKg = parsedWeight,
                                    dimensionsText = dimensionsText,
                                    isFragile = false,
                                    distanceKm = distanceKm,
                                    estimatedTimeLabel = "$estimatedMinutes mins",
                                    ratePerKm = 0,
                                    totalFareRupees = null,
                                    pricingHeadline = "Auto Estimate Pending",
                                    pricingSubtext = "Dedicated Auto Delivery bill settled in Rider App.",
                                    paymentMethod = PaymentMethod.CASH,
                                    useWalletBonus = useWalletBonus
                                )
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentPadding = PaddingValues(
                horizontal = BksUiTokens.ScreenHorizontalPadding,
                vertical = 14.dp
            ),
            verticalArrangement = Arrangement.spacedBy(BksUiTokens.CardSpacing)
        ) {
            item {
                BksGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    tone = BksGlassTone.GOLD
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.gold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ElectricRickshaw,
                                contentDescription = null,
                                tint = colors.onGold,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "BKS Cargo Auto (3-Wheeler)",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Max Payload: 500 kg • Deck: 5.5 ft × 4.5 ft • Covered",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.goldAccentText
                            )
                        }
                    }
                }
            }

            item {
                BookingLocationPickerCard(
                    title = "Pickup Location",
                    selectedAddress = pickupAddress,
                    availableLocations = uiState.savedAddresses,
                    pinColor = colors.success,
                    onAddressSelected = { pickupAddress = it }
                )
            }

            item {
                BookingLocationPickerCard(
                    title = "Drop Location",
                    selectedAddress = dropAddress,
                    availableLocations = uiState.savedAddresses,
                    pinColor = colors.gold,
                    onAddressSelected = { dropAddress = it }
                )
            }

            item {
                JamshedpurMapPreview(
                    selectedLocation = dropAddress,
                    secondaryLocation = pickupAddress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                )
            }

            item {
                BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Goods Type & Load Details",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.goldAccentText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        goodsTypes.forEach { goods ->
                            val selected = goods == selectedGoodsType
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { selectedGoodsType = goods },
                                shape = RoundedCornerShape(50),
                                color = if (selected) colors.goldContainer else colors.background,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) colors.gold else colors.border
                                )
                            ) {
                                Text(
                                    text = goods,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) colors.goldAccentText else colors.textSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BookingLabeledField(
                            label = "Approx. Weight (kg)",
                            value = goodsWeightText,
                            onValueChange = { raw ->
                                if (raw.length <= 4 && raw.all { it.isDigit() }) {
                                    goodsWeightText = raw
                                }
                            },
                            placeholder = "e.g. 120",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                        BookingLabeledField(
                            label = "Load Dimensions",
                            value = dimensionsText,
                            onValueChange = { dimensionsText = it },
                            placeholder = "L × W × H",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Pickup & Recipient Contacts",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.goldAccentText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    BookingLabeledField(
                        label = "Sender Name",
                        value = contactName,
                        onValueChange = { contactName = it },
                        placeholder = "Sender name"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    BookingLabeledField(
                        label = "Recipient Name",
                        value = recipientName,
                        onValueChange = { recipientName = it },
                        placeholder = "Recipient name"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    BookingLabeledField(
                        label = "Recipient Phone",
                        value = recipientPhone,
                        onValueChange = { recipientPhone = it },
                        placeholder = "Enter 10-digit mobile number",
                        keyboardType = KeyboardType.Phone
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    BookingLabeledField(
                        label = "Loading / Unloading Notes",
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = "Optional helper or gate note...",
                        singleLine = false,
                        maxLines = 2
                    )
                }
            }

            item {
                BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Auto Delivery Fare Estimate UI",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.goldAccentText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    BookingSummaryRow(label = "Route Distance", value = "$distanceKm km")
                    BookingSummaryRow(label = "Estimated Transit", value = "$estimatedMinutes mins")
                    BookingSummaryRow(label = "Vehicle Type", value = "BKS Cargo Auto (Up to 500 kg)")
                    HorizontalDivider(
                        color = colors.border,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                    Text(
                        text = "Auto Delivery Fare Estimate: Confirmed by BKS dispatch tariff (separate from Bike Delivery pricing).",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = colors.textSecondary
                    )
                }
            }

            item {
                RiderBillingSummaryCard(
                    walletBalance = uiState.walletBalance,
                    useWalletBonus = useWalletBonus,
                    onToggleWalletBonus = { useWalletBonus = it }
                )
            }
        }
    }
}
