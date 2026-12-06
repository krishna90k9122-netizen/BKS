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
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.bks.ui.components.BksPrimaryButton
import com.example.bks.ui.components.BksSurfaceCard
import com.example.bks.ui.components.BksTopBar
import com.example.bks.ui.components.BookingLabeledField
import com.example.bks.ui.components.BookingLocationPickerCard
import com.example.bks.ui.components.BookingStepProgressBar
import com.example.bks.ui.components.BookingSummaryRow
import com.example.bks.ui.components.JamshedpurMapPreview
import com.example.bks.ui.components.ParcelPhotoAttachmentRow
import com.example.bks.ui.components.RiderBillingSummaryCard
import com.example.bks.location.BksGeoService
import com.example.bks.ui.theme.BksTheme
import com.example.bks.utils.BikeFareResult
import com.example.bks.utils.FareCalculator
import com.example.bks.utils.InputValidation
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BikeBookingScreen(
    uiState: CustomerUiState,
    onBackClick: () -> Unit,
    onProceedToConfirmation: (BookingConfirmationDraft) -> Unit
) {
    val colors = BksTheme.colors
    val steps = listOf("Pickup", "Drop", "Parcel", "Fare & Route")
    var currentStep by remember { mutableIntStateOf(0) }

    // Step A: Pickup Details (pre-populated from Home Main Booking Card)
    var pickupAddress by remember { mutableStateOf(uiState.pickupAddress) }
    var pickupContactName by remember { mutableStateOf(uiState.customer.name) }
    var pickupContactPhone by remember { mutableStateOf(uiState.customer.phone) }
    var pickupInstructions by remember { mutableStateOf("") }

    // Step B: Drop Details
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
    var recipientName by remember { mutableStateOf("Ankit Kumar") }
    var recipientPhone by remember { mutableStateOf("+91 98350 77412") }
    var dropInstructions by remember { mutableStateOf("") }

    // Step C: Parcel Details (pre-populated from Home Select Parcel)
    var selectedCategory by remember { mutableStateOf(uiState.quickParcelCategory) }
    var parcelDescription by remember { mutableStateOf("Sealed ${uiState.quickParcelCategory.label.lowercase()} package") }
    var weightText by remember { mutableStateOf(uiState.quickParcelWeightKg.toString()) }
    var dimensionsText by remember { mutableStateOf("30 × 20 × 15 cm") }
    var attachedPhotos by remember { mutableStateOf(emptyList<String>()) }
    var isFragile by remember { mutableStateOf(false) }

    // Step D: Route Distance & Payment
    var routeDistanceKm by remember {
        mutableDoubleStateOf(
            FareCalculator.estimateMockJamshedpurDistanceKm(pickupAddress, dropAddress)
        )
    }
    LaunchedEffect(pickupAddress.lat, pickupAddress.lng, dropAddress.lat, dropAddress.lng) {
        routeDistanceKm = BksGeoService.getDrivingRoute(pickupAddress, dropAddress).distanceKm
    }
    var useWalletBonus by remember { mutableStateOf(uiState.walletBalance > 0) }

    val parsedWeightKg = weightText.toDoubleOrNull() ?: 0.0
    val fareResult = FareCalculator.calculateBikeParcelFare(
        distanceKm = routeDistanceKm,
        weightKg = parsedWeightKg
    )

    val canAdvance = when (currentStep) {
        0 -> InputValidation.nameError(pickupContactName) == null &&
            InputValidation.mobileError(pickupContactPhone) == null
        1 -> InputValidation.nameError(recipientName) == null &&
            InputValidation.mobileError(recipientPhone) == null
        2 -> parcelDescription.isNotBlank() &&
            parsedWeightKg > 0.0 &&
            parsedWeightKg <= FareCalculator.MAX_BIKE_PARCEL_WEIGHT_KG
        3 -> fareResult is BikeFareResult.Valid
        else -> false
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Column {
                BksTopBar(
                    title = "Bike Parcel Booking",
                    subtitle = "Step ${currentStep + 1} of 4 • ${steps[currentStep]}",
                    onBackClick = {
                        if (currentStep > 0) currentStep -= 1 else onBackClick()
                    }
                )
                BookingStepProgressBar(
                    steps = steps,
                    currentStep = currentStep
                )
            }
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
                    if (currentStep == 3 && fareResult is BikeFareResult.Valid) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${fareResult.distanceKm} km × ₹${fareResult.ratePerKm}/km (${fareResult.weightSlabLabel})",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                            Text(
                                text = "₹${fareResult.totalFareRupees}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = colors.goldAccentText
                            )
                        }
                    }

                    BksPrimaryButton(
                        text = if (currentStep < 3) "Continue to ${steps[currentStep + 1]}" else "Review Booking",
                        enabled = canAdvance,
                        trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = {
                            if (currentStep < 3) {
                                if (currentStep == 1) {
                                    routeDistanceKm = FareCalculator.estimateMockJamshedpurDistanceKm(
                                        pickupAddress,
                                        dropAddress
                                    )
                                }
                                currentStep += 1
                            } else if (fareResult is BikeFareResult.Valid) {
                                onProceedToConfirmation(
                                    BookingConfirmationDraft(
                                        serviceType = ServiceType.BIKE_DELIVERY,
                                        serviceTitle = "Bike Delivery",
                                        pickupAddress = pickupAddress,
                                        pickupContactName = pickupContactName,
                                        pickupContactPhone = pickupContactPhone,
                                        pickupInstructions = pickupInstructions,
                                        dropAddress = dropAddress,
                                        recipientName = recipientName,
                                        recipientPhone = recipientPhone,
                                        dropInstructions = dropInstructions,
                                        itemTitle = "${selectedCategory.label} ($parsedWeightKg kg)",
                                        itemDetails = parcelDescription,
                                        weightKg = parsedWeightKg,
                                        dimensionsText = dimensionsText,
                                        isFragile = isFragile,
                                        distanceKm = fareResult.distanceKm,
                                        estimatedTimeLabel = "${fareResult.estimatedTravelMinutes} mins",
                                        ratePerKm = fareResult.ratePerKm,
                                        totalFareRupees = fareResult.totalFareRupees,
                                        pricingHeadline = "₹${fareResult.totalFareRupees}",
                                        pricingSubtext = "${fareResult.distanceKm} km × ₹${fareResult.ratePerKm}/km (${fareResult.weightSlabLabel})",
                                        paymentMethod = PaymentMethod.CASH,
                                        useWalletBonus = useWalletBonus,
                                        photoUris = attachedPhotos
                                    )
                                )
                            }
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
            when (currentStep) {
                0 -> {
                    item {
                        BookingLocationPickerCard(
                            title = "Pickup Address",
                            selectedAddress = pickupAddress,
                            availableLocations = uiState.savedAddresses,
                            pinColor = colors.success,
                            onAddressSelected = {
                                pickupAddress = it
                                routeDistanceKm = FareCalculator.estimateMockJamshedpurDistanceKm(
                                    pickupAddress,
                                    dropAddress
                                )
                            }
                        )
                    }
                    item {
                        BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Sender / Pickup Contact",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.goldAccentText
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            BookingLabeledField(
                                label = "Contact Person Name *",
                                value = pickupContactName,
                                onValueChange = { pickupContactName = it },
                                placeholder = "Sender full name"
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            BookingLabeledField(
                                label = "Contact Phone *",
                                value = pickupContactPhone,
                                onValueChange = { pickupContactPhone = it },
                                placeholder = "+91 98351 XXXXX",
                                keyboardType = KeyboardType.Phone
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            BookingLabeledField(
                                label = "Pickup Instructions (Optional)",
                                value = pickupInstructions,
                                onValueChange = { pickupInstructions = it },
                                placeholder = "Gate number, floor, call on arrival...",
                                singleLine = false,
                                maxLines = 3
                            )
                        }
                    }
                }

                1 -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            BookingLocationPickerCard(
                                title = "Drop Address",
                                selectedAddress = dropAddress,
                                availableLocations = uiState.savedAddresses,
                                pinColor = colors.gold,
                                onAddressSelected = {
                                    dropAddress = it
                                    routeDistanceKm = FareCalculator.estimateMockJamshedpurDistanceKm(
                                        pickupAddress,
                                        dropAddress
                                    )
                                }
                            )
                            TextButton(
                                onClick = {
                                    val temp = pickupAddress
                                    pickupAddress = dropAddress
                                    dropAddress = temp
                                    routeDistanceKm = FareCalculator.estimateMockJamshedpurDistanceKm(
                                        pickupAddress,
                                        dropAddress
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapVert,
                                    contentDescription = null,
                                    tint = colors.goldAccentText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Swap Pickup (${pickupAddress.areaName}) & Drop (${dropAddress.areaName})",
                                    color = colors.goldAccentText
                                )
                            }
                        }
                    }
                    item {
                        BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Recipient / Drop Contact",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.goldAccentText
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            BookingLabeledField(
                                label = "Recipient Name *",
                                value = recipientName,
                                onValueChange = { recipientName = it },
                                placeholder = "Receiver full name"
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            BookingLabeledField(
                                label = "Recipient Phone *",
                                value = recipientPhone,
                                onValueChange = { recipientPhone = it },
                                placeholder = "+91 98350 XXXXX",
                                keyboardType = KeyboardType.Phone
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            BookingLabeledField(
                                label = "Delivery Instructions (Optional)",
                                value = dropInstructions,
                                onValueChange = { dropInstructions = it },
                                placeholder = "Hand over at reception, call recipient...",
                                singleLine = false,
                                maxLines = 3
                            )
                        }
                    }
                }

                2 -> {
                    item {
                        BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Parcel Category",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.goldAccentText
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                com.example.bks.models.ParcelCategory.entries.forEach { category ->
                                    val selected = category == selectedCategory
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable { selectedCategory = category },
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) colors.goldContainer else colors.background,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) colors.gold else colors.border
                                        )
                                    ) {
                                        Text(
                                            text = category.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) colors.goldAccentText else colors.textSecondary,
                                            modifier = Modifier.padding(
                                                horizontal = 14.dp,
                                                vertical = 8.dp
                                            )
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            BookingLabeledField(
                                label = "Parcel Description *",
                                value = parcelDescription,
                                onValueChange = { parcelDescription = it },
                                placeholder = "What are you sending?",
                                singleLine = false,
                                maxLines = 2
                            )
                        }
                    }

                    item {
                        BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Weight & Dimensions (Max 60 kg)",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.goldAccentText
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "0–20 kg: ₹14/km • >20–40 kg: ₹50/km • >40–60 kg: ₹58/km",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            BookingLabeledField(
                                label = "Parcel Weight (kg) *",
                                value = weightText,
                                onValueChange = { raw ->
                                    if (raw.length <= 5 && raw.all { it.isDigit() || it == '.' }) {
                                        weightText = raw
                                    }
                                },
                                placeholder = "Enter weight in kg (1 to 60)",
                                keyboardType = KeyboardType.Decimal
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("5", "10", "20", "30", "40", "50", "60").forEach { preset ->
                                    val selected = weightText == preset
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { weightText = preset },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) colors.gold else colors.background,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) colors.gold else colors.border
                                        )
                                    ) {
                                        Text(
                                            text = "$preset kg",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) colors.onGold else colors.textPrimary,
                                            modifier = Modifier.padding(
                                                horizontal = 12.dp,
                                                vertical = 6.dp
                                            )
                                        )
                                    }
                                }
                            }

                            if (parsedWeightKg > FareCalculator.MAX_BIKE_PARCEL_WEIGHT_KG) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.errorContainer)
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Warning,
                                        contentDescription = null,
                                        tint = colors.error
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Parcels above 60 kg cannot be booked via Bike Delivery. Use Auto Delivery or reduce weight to ≤ 60 kg.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.error
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            BookingLabeledField(
                                label = "Dimensions (L × W × H)",
                                value = dimensionsText,
                                onValueChange = { dimensionsText = it },
                                placeholder = "e.g. 30 × 20 × 15 cm"
                            )
                        }
                    }

                    item {
                        BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            ParcelPhotoAttachmentRow(
                                attachedPhotos = attachedPhotos,
                                onAddPhotoUri = { uri ->
                                    attachedPhotos = attachedPhotos + uri
                                },
                                onRemovePhoto = { idx ->
                                    attachedPhotos = attachedPhotos.filterIndexed { i, _ -> i != idx }
                                }
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Fragile Item",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Rider handles with extra care",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                                Switch(
                                    checked = isFragile,
                                    onCheckedChange = { isFragile = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = colors.onGold,
                                        checkedTrackColor = colors.gold
                                    )
                                )
                            }
                        }
                    }
                }

                3 -> {
                    item {
                        JamshedpurMapPreview(
                            selectedLocation = dropAddress,
                            secondaryLocation = pickupAddress,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        )
                    }

                    item {
                        BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Route & Distance Preview",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.goldAccentText
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            BookingSummaryRow(
                                label = "Pickup",
                                value = "${pickupAddress.areaName}, Jamshedpur"
                            )
                            BookingSummaryRow(
                                label = "Drop",
                                value = "${dropAddress.areaName}, Jamshedpur"
                            )
                            BookingSummaryRow(
                                label = "Route Distance",
                                value = "${String.format(Locale.US, "%.1f", routeDistanceKm)} km",
                                highlightValue = true
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Adjust route distance (${String.format(Locale.US, "%.1f", routeDistanceKm)} km)",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted
                            )
                            Slider(
                                value = routeDistanceKm.toFloat(),
                                onValueChange = { raw ->
                                    routeDistanceKm = ((raw * 2f).roundToInt() / 2.0).coerceAtLeast(1.0)
                                },
                                valueRange = 1f..25f,
                                colors = SliderDefaults.colors(
                                    thumbColor = colors.gold,
                                    activeTrackColor = colors.gold,
                                    inactiveTrackColor = colors.surfaceElevated
                                )
                            )
                        }
                    }

                    item {
                        BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Transparent Fare Breakdown",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.goldAccentText
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            when (fareResult) {
                                is BikeFareResult.Valid -> {
                                    BookingSummaryRow(
                                        label = "Estimated Travel Time",
                                        value = "${fareResult.estimatedTravelMinutes} mins"
                                    )
                                    BookingSummaryRow(
                                        label = "Parcel Weight",
                                        value = "${fareResult.weightKg} kg"
                                    )
                                    BookingSummaryRow(
                                        label = "Weight Category",
                                        value = fareResult.weightSlabLabel
                                    )
                                    BookingSummaryRow(
                                        label = "Per km Charge",
                                        value = "₹${fareResult.ratePerKm}/km"
                                    )
                                    BookingSummaryRow(
                                        label = "Calculation",
                                        value = "${fareResult.distanceKm} km × ₹${fareResult.ratePerKm}"
                                    )
                                    HorizontalDivider(
                                        color = colors.border,
                                        modifier = Modifier.padding(vertical = 10.dp)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Total Estimated Fare",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = colors.textPrimary
                                            )
                                            Text(
                                                text = "No extra fees or hidden charges",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.success
                                            )
                                        }
                                        Text(
                                            text = "₹${fareResult.totalFareRupees}",
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = colors.goldAccentText
                                        )
                                    }
                                }

                                is BikeFareResult.Rejected -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(colors.errorContainer)
                                            .padding(14.dp)
                                    ) {
                                        Text(
                                            text = fareResult.reason,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.error
                                        )
                                    }
                                }
                            }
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
    }
}
