package com.example.bks.ui.screens.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bks.R
import com.example.bks.data.CustomerUiState
import com.example.bks.models.BksNotification
import com.example.bks.models.DeliveryService
import com.example.bks.models.MockOrder
import com.example.bks.models.OfferCoupon
import com.example.bks.models.ServiceType
import com.example.bks.models.icon
import com.example.bks.ui.components.BksCustomerBottomBar
import com.example.bks.ui.components.BksMiniRouteThumbnail
import com.example.bks.ui.components.BksOrderStatusPill
import com.example.bks.ui.components.BksPromoBikeIllustration
import com.example.bks.ui.components.BksServiceIllustrationBadge
import com.example.bks.ui.components.BksWingEmblem
import com.example.bks.ui.components.CustomerBottomTab
import com.example.bks.ui.theme.BksBlack
import com.example.bks.ui.theme.BksGold
import com.example.bks.ui.theme.BksTheme
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    uiState: CustomerUiState,
    onHeaderLocationClick: () -> Unit,
    onPickupLocationClick: () -> Unit,
    onDropLocationClick: () -> Unit,
    onDetectCurrentPickup: () -> String,
    onSwapBookingLocations: () -> Unit,
    onBookDeliveryClick: () -> Unit,
    onServiceSelected: (ServiceType) -> Unit,
    onViewAllServices: () -> Unit,
    onOrderClick: (String) -> Unit,
    onTrackOrderClick: (String) -> Unit,
    onViewAllOrders: () -> Unit,
    onMarkNotificationsRead: () -> Unit,
    onBottomTabSelected: (CustomerBottomTab) -> Unit
) {
    val colors = BksTheme.colors
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current

    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showAllOffersDialog by remember { mutableStateOf(false) }

    val bookableServices = remember(uiState.services) {
        uiState.services.filter { it.isBookable }.take(4)
    }
    val comingSoonServices = remember(uiState.services) {
        uiState.services.filter { !it.isBookable }.take(4)
    }
    val ongoingOrder = remember(uiState.orders) {
        uiState.orders.firstOrNull { it.status.isOngoing }
    }
    val featuredOffer = remember(uiState.offers) {
        uiState.offers.firstOrNull()
    }
    val highlightOffers = remember(uiState.offers) {
        uiState.offers.filter { it.code == "BKSJSR" || it.code == "AUTOBIZ" }
    }
    val recentBookings = remember(uiState.orders) {
        val ongoing = uiState.orders.firstOrNull { it.status.isOngoing }
        val delivered = uiState.orders.firstOrNull { it.status.name == "DELIVERED" }
        listOfNotNull(ongoing, delivered)
            .ifEmpty { uiState.orders.take(2) }
    }

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            BksCustomerBottomBar(
                selectedTab = CustomerBottomTab.HOME,
                onTabSelected = onBottomTabSelected
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // A. UNIFIED HD HEADER BANNER
            item {
                HomeTopHeader(
                    areaName = uiState.selectedCurrentLocation.areaName,
                    unreadCount = uiState.unreadNotificationCount,
                    onLocationClick = onHeaderLocationClick,
                    onNotificationClick = {
                        showNotificationsDialog = true
                        onMarkNotificationsRead()
                    }
                )
            }

            // B. PICKUP & DROP BOOKING CARD
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    PickupDropBookingCard(
                        pickupText = if (uiState.hasSelectedPickupOnHome) {
                            uiState.pickupAddress.shortCityDisplay
                        } else {
                            "Enter pickup address"
                        },
                        isPickupSelected = uiState.hasSelectedPickupOnHome,
                        dropText = if (uiState.hasSelectedDropOnHome) {
                            uiState.dropAddress.shortCityDisplay
                        } else {
                            "Enter delivery address"
                        },
                        isDropSelected = uiState.hasSelectedDropOnHome,
                        onPickupClick = onPickupLocationClick,
                        onDropClick = onDropLocationClick,
                        onDetectLocationClick = {
                            val detectedArea = onDetectCurrentPickup()
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Pickup set to $detectedArea"
                                )
                            }
                        },
                        onSwapClick = onSwapBookingLocations,
                        onBookDeliveryClick = onBookDeliveryClick
                    )
                }
            }

            // D. PROMOTIONAL BANNER
            item {
                JamshedpurExpressPromoBanner(
                    onBookNowClick = { onServiceSelected(ServiceType.BIKE_DELIVERY) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // E. CHOOSE A SERVICE
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HomeSectionHeader(
                        title = "Choose a Service",
                        actionText = "View All",
                        onActionClick = onViewAllServices
                    )
                    ChooseServiceResponsiveGrid(
                        services = bookableServices,
                        onServiceClick = { onServiceSelected(it.type) }
                    )
                }
            }

            // F. ACTIVE ORDER (Shown before Launching Soon when an active order exists)
            if (ongoingOrder != null) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeSectionHeader(
                            leadingIcon = Icons.Rounded.Timeline,
                            title = "Your Active Order",
                            actionText = "Track Order",
                            onActionClick = { onTrackOrderClick(ongoingOrder.orderId) }
                        )
                        ActiveOrderHighlightCard(
                            order = ongoingOrder,
                            onTrackClick = { onTrackOrderClick(ongoingOrder.orderId) }
                        )
                    }
                }
            }

            // G. LAUNCHING SOON (4 disabled services)
            if (comingSoonServices.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LaunchingSoonHeader()
                        LaunchingSoonGrid(
                            services = comingSoonServices,
                            onDisabledClick = { service ->
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "${service.title} is launching soon in Jamshedpur"
                                    )
                                }
                            }
                        )
                    }
                }
            }

            // H. SPECIAL OFFERS
            if (featuredOffer != null) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeSectionHeader(
                            leadingIcon = Icons.Rounded.CardGiftcard,
                            title = "Special Offers",
                            actionText = "View All",
                            onActionClick = { showAllOffersDialog = true }
                        )
                        SpecialOfferBannerCard(
                            offer = featuredOffer,
                            onCopyCode = { code ->
                                clipboardManager.setText(AnnotatedString(code))
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Coupon code $code copied to clipboard"
                                    )
                                }
                            }
                        )
                    }
                }
            }

            // I. OFFERS & HIGHLIGHTS (BKSJSR & AUTOBIZ)
            if (highlightOffers.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OffersHighlightsHeader()
                        OffersHighlightsRow(
                            offers = highlightOffers,
                            onOfferClick = { coupon ->
                                clipboardManager.setText(AnnotatedString(coupon.code))
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Offer ${coupon.code} applied & copied: ${coupon.title}"
                                    )
                                }
                            }
                        )
                    }
                }
            }

            // J. RECENT BOOKINGS (Ongoing + Delivered with See History)
            if (recentBookings.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeSectionHeader(
                            leadingIcon = Icons.Rounded.EventNote,
                            title = "Recent Bookings",
                            actionText = "See History",
                            onActionClick = onViewAllOrders
                        )
                        recentBookings.forEach { order ->
                            RecentBookingHomeCard(
                                order = order,
                                onClick = { onOrderClick(order.orderId) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNotificationsDialog) {
        NotificationsDialog(
            notifications = uiState.notifications,
            onDismiss = { showNotificationsDialog = false }
        )
    }

    if (showAllOffersDialog) {
        AllOffersDialog(
            offers = uiState.offers,
            onCopyCode = { code ->
                clipboardManager.setText(AnnotatedString(code))
                showAllOffersDialog = false
                scope.launch {
                    snackbarHostState.showSnackbar("Coupon code $code copied to clipboard")
                }
            },
            onDismiss = { showAllOffersDialog = false }
        )
    }
}

@Composable
private fun HomeTopHeader(
    areaName: String,
    unreadCount: Int,
    onLocationClick: () -> Unit,
    onNotificationClick: () -> Unit
) {
    val colors = BksTheme.colors
    val bannerSurface = Color(0xFFFCFAFB)
    val bannerWaveGold = Color(0xFFFCC000)
    val bannerTextGold = Color(0xFFF2AC00)
    val bannerInk = Color(0xFF111216)
    val bannerSubInk = Color(0xFF4B5563)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .statusBarsPadding()
            .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 2.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = bannerSurface,
            shadowElevation = 6.dp,
            border = BorderStroke(
                width = 1.dp,
                color = if (colors.isDark) colors.border else Color(0xFFE9ECF2)
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(158.dp)
            ) {
                // Continuous bottom golden wave matching left edge of HD scooter asset
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val leftWaveTopY = h - 9.dp.toPx()
                    val rightJoinTopY = h - 7.dp.toPx()
                    val wavePath = Path().apply {
                        moveTo(0f, leftWaveTopY)
                        quadraticTo(
                            w * 0.25f,
                            h - 11.dp.toPx(),
                            w * 0.55f,
                            rightJoinTopY
                        )
                        lineTo(w, rightJoinTopY)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(path = wavePath, color = bannerWaveGold)
                }

                // HD delivery scooter + city skyline + green bushes artwork on right
                Image(
                    painter = painterResource(id = R.drawable.bks_home_header_bg),
                    contentDescription = "BKS delivery rider banner",
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.BottomEnd,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .width(232.dp)
                        .height(130.dp)
                )

                // Top Utility Row: Wing + BKS lockup (left), Location pill + Bell (right)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(start = 12.dp, end = 10.dp, top = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        BksWingEmblem(size = 32.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(verticalArrangement = Arrangement.Center) {
                            Text(
                                text = "BKS",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp,
                                    fontSize = 18.sp,
                                    lineHeight = 19.sp
                                ),
                                color = bannerInk
                            )
                            Text(
                                text = "All-in-One Delivery Solutions",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 10.sp
                                ),
                                color = bannerSubInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = onLocationClick,
                            shape = RoundedCornerShape(50),
                            color = Color.White,
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.dp, Color(0xFFE6E8EE))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = bannerTextGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = areaName,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = bannerInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 100.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Change Location",
                                    tint = bannerSubInk,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Box {
                            IconButton(
                                onClick = onNotificationClick,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = "Notifications",
                                    tint = bannerInk,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            if (unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 2.dp, end = 2.dp)
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(colors.error),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = unreadCount.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom-Left Hero Copy integrated directly inside the top banner
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 13.dp, bottom = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height(50.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(bannerWaveGold)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        val heading = buildAnnotatedString {
                            withStyle(SpanStyle(color = bannerInk)) {
                                append("What would you\nlike to ")
                            }
                            withStyle(SpanStyle(color = bannerTextGold)) {
                                append("send?")
                            }
                        }
                        Text(
                            text = heading,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 20.sp
                            )
                        )
                        Canvas(
                            modifier = Modifier
                                .padding(start = 52.dp, top = 2.dp)
                                .width(52.dp)
                                .height(4.dp)
                        ) {
                            val underlinePath = Path().apply {
                                moveTo(0f, size.height * 0.75f)
                                quadraticTo(size.width * 0.5f, 0f, size.width, size.height * 0.65f)
                            }
                            drawPath(
                                path = underlinePath,
                                color = bannerWaveGold,
                                style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        val tagline = buildAnnotatedString {
                            withStyle(SpanStyle(color = bannerInk)) { append("Fast ") }
                            withStyle(SpanStyle(color = bannerTextGold)) { append("• ") }
                            withStyle(SpanStyle(color = bannerInk)) { append("Safe ") }
                            withStyle(SpanStyle(color = bannerTextGold)) { append("• ") }
                            withStyle(SpanStyle(color = bannerInk)) { append("Reliable") }
                        }
                        Text(
                            text = tagline,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PickupDropBookingCard(
    pickupText: String,
    isPickupSelected: Boolean,
    dropText: String,
    isDropSelected: Boolean,
    onPickupClick: () -> Unit,
    onDropClick: () -> Unit,
    onDetectLocationClick: () -> Unit,
    onSwapClick: () -> Unit,
    onBookDeliveryClick: () -> Unit
) {
    val colors = BksTheme.colors
    val ctaInteraction = remember { MutableInteractionSource() }
    val isPressed by ctaInteraction.collectIsPressedAsState()
    val ctaScale by animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = tween(100),
        label = "book_delivery_scale"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surface,
        border = if (colors.isDark) BorderStroke(1.dp, colors.border) else null,
        shadowElevation = if (colors.isDark) 0.dp else 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Pickup Location Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onPickupClick)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = colors.pickupGreen,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .size(3.5.dp)
                            .clip(CircleShape)
                            .background(colors.pickupGreen.copy(alpha = 0.65f))
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .size(3.5.dp)
                            .clip(CircleShape)
                            .background(colors.pickupGreen.copy(alpha = 0.45f))
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PICKUP LOCATION",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            letterSpacing = 0.6.sp
                        ),
                        color = colors.textMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = pickupText,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (isPickupSelected) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        color = if (isPickupSelected) colors.textPrimary else colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onDetectLocationClick,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceElevated)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = "Detect Current Location",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            HorizontalDivider(color = colors.border.copy(alpha = 0.7f))

            // Drop Location Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onDropClick)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = colors.dropOrange,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .size(3.5.dp)
                            .clip(CircleShape)
                            .background(colors.dropOrange.copy(alpha = 0.65f))
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .size(3.5.dp)
                            .clip(CircleShape)
                            .background(colors.dropOrange.copy(alpha = 0.45f))
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DROP LOCATION",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            letterSpacing = 0.6.sp
                        ),
                        color = colors.textMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dropText,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (isDropSelected) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        color = if (isDropSelected) colors.textPrimary else colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onSwapClick,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceElevated)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = "Swap Pickup and Drop",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Primary Yellow CTA with Motorcycle Icon + Right Arrow Circle
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .graphicsLayer {
                        scaleX = ctaScale
                        scaleY = ctaScale
                    }
                    .clip(RoundedCornerShape(26.dp))
                    .clickable(
                        interactionSource = ctaInteraction,
                        indication = null,
                        onClick = onBookDeliveryClick
                    ),
                shape = RoundedCornerShape(26.dp),
                color = colors.gold
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TwoWheeler,
                            contentDescription = null,
                            tint = colors.onGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Book Delivery",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.onGold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(BksBlack),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = colors.gold,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JamshedpurExpressPromoBanner(
    onBookNowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BksTheme.colors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        colors.promoDarkSurface,
                        Color(0xFF221B0A)
                    )
                )
            )
            .clickable(onClick = onBookNowClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.gold)
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = colors.onGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "Fast Bike Delivery",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = colors.onGold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Instant City Delivery",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )

                Text(
                    text = "Fast Bike & Auto",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp
                    ),
                    color = colors.gold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Book Now",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            BksPromoBikeIllustration(
                modifier = Modifier
                    .width(122.dp)
                    .height(92.dp)
            )
        }
    }
}

@Composable
private fun HomeSectionHeader(
    title: String,
    actionText: String,
    onActionClick: () -> Unit,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    val colors = BksTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leadingIcon != null) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.goldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = colors.goldAccentText,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onActionClick)
                .padding(horizontal = 6.dp, vertical = 4.dp)
        ) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge,
                color = colors.goldAccentText
            )
            Spacer(modifier = Modifier.width(3.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = colors.goldAccentText,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun ChooseServiceResponsiveGrid(
    services: List<DeliveryService>,
    onServiceClick: (DeliveryService) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        services.forEach { service ->
            PremierServiceCard(
                service = service,
                onClick = { onServiceClick(service) }
            )
        }
    }
}

@Composable
private fun PremierServiceCard(
    service: DeliveryService,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BksTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = tween(120),
        label = "premier_service_scale"
    )

    val isBike = service.type == ServiceType.BIKE_DELIVERY
    val cardGradient = when {
        colors.isDark && isBike -> Brush.horizontalGradient(
            listOf(Color(0xFF1D170B), Color(0xFF2B210B))
        )
        colors.isDark -> Brush.horizontalGradient(
            listOf(Color(0xFF151822), Color(0xFF231E12))
        )
        isBike -> Brush.horizontalGradient(
            listOf(Color(0xFFFFFCF2), Color(0xFFFFF1C7))
        )
        else -> Brush.horizontalGradient(
            listOf(Color(0xFFFCF9F0), Color(0xFFF7E9C4))
        )
    }

    val badgeLabel = if (isBike) "INSTANT • ${service.etaHint}" else "POPULAR CARGO • ${service.etaHint}"
    val featureTags = if (isBike) {
        listOf("Up to 60 kg", "Live GPS Route")
    } else {
        listOf("3-Wheeler Cargo", "Boxes & Bulk")
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.4.dp,
            color = colors.gold.copy(alpha = if (colors.isDark) 0.45f else 0.65f)
        ),
        shadowElevation = if (colors.isDark) 0.dp else 5.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardGradient)
                .padding(horizontal = 16.dp, vertical = 15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.gold.copy(alpha = 0.18f))
                        .border(1.dp, colors.gold.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(colors.gold, colors.gold.copy(alpha = 0.82f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = service.type.icon(),
                            contentDescription = service.title,
                            tint = colors.onGold,
                            modifier = Modifier.size(29.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colors.gold.copy(alpha = if (colors.isDark) 0.20f else 0.22f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isBike) Icons.Rounded.Bolt else Icons.Rounded.Star,
                            contentDescription = null,
                            tint = colors.goldAccentText,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            ),
                            color = colors.goldAccentText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = service.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = service.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        featureTags.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.surface.copy(alpha = if (colors.isDark) 0.65f else 0.85f))
                                    .border(
                                        0.8.dp,
                                        colors.border,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = colors.textPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.gold,
                    shadowElevation = if (colors.isDark) 0.dp else 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Book",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = colors.onGold
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = colors.onGold,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveOrderHighlightCard(
    order: MockOrder,
    onTrackClick: () -> Unit
) {
    val colors = BksTheme.colors
    val cardBg = if (colors.isDark) colors.surface else Color(0xFFFFF9E6)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onTrackClick),
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.35f)),
        shadowElevation = if (colors.isDark) 0.dp else 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BksMiniRouteThumbnail(
                modifier = Modifier
                    .width(88.dp)
                    .height(82.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "#${order.orderId}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.textPrimary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = colors.pickupGreen,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = order.pickupArea,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = null,
                        tint = colors.dropOrange,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = order.dropArea,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = order.etaLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onTrackClick),
                shape = RoundedCornerShape(50),
                color = colors.gold
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = colors.onGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Track Live",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.onGold
                    )
                }
            }
        }
    }
}

@Composable
private fun SpecialOfferBannerCard(
    offer: OfferCoupon,
    onCopyCode: (String) -> Unit
) {
    val colors = BksTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.promoDarkSurface,
        shadowElevation = if (colors.isDark) 0.dp else 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.gold),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalOffer,
                    contentDescription = null,
                    tint = colors.onGold,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = offer.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = colors.gold
                )
                Text(
                    text = offer.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onCopyCode(offer.code) },
                shape = RoundedCornerShape(50),
                color = colors.gold
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Use Code: ${offer.code}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = colors.onGold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy Code",
                        tint = colors.onGold,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LaunchingSoonHeader() {
    val colors = BksTheme.colors

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Campaign,
                contentDescription = null,
                tint = colors.gold,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Launching Soon",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.width(12.dp))
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = colors.gold.copy(alpha = 0.45f)
            )
        }
        Text(
            text = "Expanding BKS logistics in Jamshedpur",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
        )
    }
}

@Composable
private fun LaunchingSoonGrid(
    services: List<DeliveryService>,
    onDisabledClick: (DeliveryService) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        services.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { service ->
                    LaunchingSoonCard(
                        service = service,
                        onClick = { onDisabledClick(service) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun LaunchingSoonCard(
    service: DeliveryService,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BksTheme.colors

    Surface(
        modifier = modifier
            .height(130.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border.copy(alpha = 0.75f)),
        shadowElevation = if (colors.isDark) 0.dp else 2.5.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = service.type.icon(),
                        contentDescription = service.title,
                        tint = colors.textPrimary.copy(alpha = 0.78f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.goldContainer)
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = colors.goldAccentText,
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "COMING SOON",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.goldAccentText
                    )
                }
            }

            Column {
                Text(
                    text = service.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = service.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp
                    ),
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun OffersHighlightsHeader() {
    val colors = BksTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = colors.gold,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Offers & Highlights",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.width(12.dp))
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = colors.gold.copy(alpha = 0.45f)
        )
    }
}

@Composable
private fun OffersHighlightsRow(
    offers: List<OfferCoupon>,
    onOfferClick: (OfferCoupon) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        offers.take(2).forEach { offer ->
            OfferHighlightCard(
                offer = offer,
                onClick = { onOfferClick(offer) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun OfferHighlightCard(
    offer: OfferCoupon,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BksTheme.colors
    val cardBg = if (colors.isDark) colors.goldContainer else Color(0xFFFFF9E8)

    Surface(
        modifier = modifier
            .height(166.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.35f)),
        shadowElevation = if (colors.isDark) 0.dp else 2.5.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocalOffer,
                            contentDescription = null,
                            tint = colors.gold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(colors.gold)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = offer.code,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = colors.onGold
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(colors.gold.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (offer.code == "BKSJSR") {
                                Icons.Rounded.LocalOffer
                            } else {
                                Icons.Rounded.Campaign
                            },
                            contentDescription = null,
                            tint = colors.goldAccentText,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = offer.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = offer.description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp
                    ),
                    color = colors.textSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = offer.validUntil,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(colors.gold),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = colors.onGold,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentBookingHomeCard(
    order: MockOrder,
    onClick: () -> Unit
) {
    val colors = BksTheme.colors

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = if (colors.isDark) BorderStroke(1.dp, colors.border) else null,
        shadowElevation = if (colors.isDark) 0.dp else 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.goldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = order.serviceType.icon(),
                    contentDescription = order.serviceTitle,
                    tint = colors.goldAccentText,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = order.serviceTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
                Text(
                    text = "#${order.orderId} • ${order.createdAtLabel}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(colors.pickupGreen)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = order.pickupArea,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(11.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(colors.dropOrange)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = order.dropArea,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = order.etaLabel,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BksOrderStatusPill(status = order.status)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.gold)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = order.formattedFare,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = colors.onGold
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationsDialog(
    notifications: List<BksNotification>,
    onDismiss: () -> Unit
) {
    val colors = BksTheme.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.textPrimary,
        title = { Text("BKS Notifications") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                notifications.forEach { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.background)
                            .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = item.timeAgo,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.goldAccentText
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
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

@Composable
private fun AllOffersDialog(
    offers: List<OfferCoupon>,
    onCopyCode: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = BksTheme.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.textPrimary,
        title = { Text("Special Offers") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                offers.forEach { coupon ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.background)
                            .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                            .clickable { onCopyCode(coupon.code) }
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${coupon.code} — ${coupon.title}",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.goldAccentText
                            )
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy",
                                tint = colors.goldAccentText,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = coupon.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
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
