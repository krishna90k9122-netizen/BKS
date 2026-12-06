package com.example.bks.ui.screens.booking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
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
import com.example.bks.models.ExpressUrgency
import com.example.bks.models.PaymentMethod
import com.example.bks.models.ServiceType
import com.example.bks.ui.components.BksPrimaryButton
import com.example.bks.ui.components.BksSurfaceCard
import com.example.bks.ui.components.BksTopBar
import com.example.bks.ui.components.BookingLabeledField
import com.example.bks.ui.components.BookingLocationPickerCard
import com.example.bks.ui.components.BookingSummaryRow
import com.example.bks.ui.components.JamshedpurMapPreview
import com.example.bks.ui.components.RiderBillingSummaryCard
import com.example.bks.location.BksGeoService
import com.example.bks.ui.theme.BksTheme
import com.example.bks.utils.FareCalculator
import com.example.bks.utils.InputValidation

@Composable
fun ExpressBookingScreen(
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
    var parcelTitle by remember { mutableStateOf("Urgent Signed Agreement") }
    var weightText by remember { mutableStateOf("2") }
    var recipientName by remember { mutableStateOf("Priya Singh") }
    var recipientPhone by remember { mutableStateOf("+91 98354 10293") }
    var selectedUrgency by remember { mutableStateOf(ExpressUrgency.SUPER_EXPRESS) }
    var useWalletBonus by remember { mutableStateOf(uiState.walletBalance > 0) }

    var distanceKm by remember(pickupAddress.id, dropAddress.id) {
        mutableDoubleStateOf(
            FareCalculator.estimateMockJamshedpurDistanceKm(pickupAddress, dropAddress)
        )
    }
    LaunchedEffect(pickupAddress.lat, pickupAddress.lng, dropAddress.lat, dropAddress.lng) {
        distanceKm = BksGeoService.getDrivingRoute(pickupAddress, dropAddress).distanceKm
    }
    val parsedWeight = weightText.toDoubleOrNull() ?: 1.0
    val isFormValid =
        parcelTitle.isNotBlank() &&
            InputValidation.nameError(recipientName) == null &&
            InputValidation.mobileError(recipientPhone) == null &&
            parsedWeight > 0.0

    Scaffold(
        containerColor = colors.background,
        topBar = {
            BksTopBar(
                title = "Express Delivery",
                subtitle = "Priority Urgent Dispatch • Jamshedpur",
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
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    BksPrimaryButton(
                        text = "Review Express Booking",
                        enabled = isFormValid,
                        trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = {
                            onProceedToConfirmation(
                                BookingConfirmationDraft(
                                    serviceType = ServiceType.EXPRESS_DELIVERY,
                                    serviceTitle = "Express Delivery",
                                    pickupAddress = pickupAddress,
                                    pickupContactName = uiState.customer.name,
                                    pickupContactPhone = uiState.customer.phone,
                                    pickupInstructions = "Priority Express: ${selectedUrgency.title}",
                                    dropAddress = dropAddress,
                                    recipientName = recipientName,
                                    recipientPhone = recipientPhone,
                                    dropInstructions = "",
                                    itemTitle = "$parcelTitle ($parsedWeight kg)",
                                    itemDetails = "${selectedUrgency.title} • ${selectedUrgency.etaWindow}",
                                    weightKg = parsedWeight,
                                    dimensionsText = "Express Parcel",
                                    isFragile = false,
                                    distanceKm = distanceKm,
                                    estimatedTimeLabel = selectedUrgency.etaWindow,
                                    ratePerKm = 0,
                                    totalFareRupees = null,
                                    pricingHeadline = "Express Estimate",
                                    pricingSubtext = selectedUrgency.placeholderEstimateLabel,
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
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                BookingLocationPickerCard(
                    title = "Pickup Address",
                    selectedAddress = pickupAddress,
                    availableLocations = uiState.savedAddresses,
                    pinColor = colors.success,
                    onAddressSelected = { pickupAddress = it }
                )
            }

            item {
                BookingLocationPickerCard(
                    title = "Drop Address",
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = colors.goldAccentText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Select Express Urgency",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.goldAccentText
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ExpressUrgency.entries.forEach { urgency ->
                            val selected = urgency == selectedUrgency
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { selectedUrgency = urgency },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) colors.goldContainer else colors.background,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) colors.gold else colors.border
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = urgency.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = colors.textPrimary
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(colors.gold)
                                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = urgency.etaWindow,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.onGold
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = urgency.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = colors.goldAccentText,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Urgent Parcel & Recipient",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.goldAccentText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    BookingLabeledField(
                        label = "Parcel Details *",
                        value = parcelTitle,
                        onValueChange = { parcelTitle = it },
                        placeholder = "Documents, medicines, keys..."
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    BookingLabeledField(
                        label = "Weight (kg)",
                        value = weightText,
                        onValueChange = { raw ->
                            if (raw.length <= 4 && raw.all { it.isDigit() || it == '.' }) {
                                weightText = raw
                            }
                        },
                        placeholder = "e.g. 2",
                        keyboardType = KeyboardType.Decimal
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    BookingLabeledField(
                        label = "Recipient Name *",
                        value = recipientName,
                        onValueChange = { recipientName = it },
                        placeholder = "Receiver name"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    BookingLabeledField(
                        label = "Recipient Phone",
                        value = recipientPhone,
                        onValueChange = { recipientPhone = it },
                        placeholder = "+91 98354 XXXXX",
                        keyboardType = KeyboardType.Phone
                    )
                }
            }

            item {
                BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Estimated Delivery & Fare UI",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.goldAccentText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    BookingSummaryRow(label = "Route Distance", value = "$distanceKm km")
                    BookingSummaryRow(
                        label = "Estimated Delivery Time",
                        value = selectedUrgency.etaWindow,
                        highlightValue = true
                    )
                    HorizontalDivider(
                        color = colors.border,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                    Text(
                        text = selectedUrgency.placeholderEstimateLabel,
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
