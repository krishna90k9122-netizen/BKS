package com.example.bks.ui.screens.profile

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.bks.data.CustomerUiState
import com.example.bks.ui.components.BksCustomerBottomBar
import com.example.bks.ui.components.BksSurfaceCard
import com.example.bks.ui.components.BksTopBar
import com.example.bks.ui.components.CustomerBottomTab
import com.example.bks.ui.theme.BksTheme
import com.example.bks.ui.theme.BksThemeMode
import com.example.bks.utils.InputValidation

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    uiState: CustomerUiState,
    onUpdateProfile: (name: String, phone: String, email: String, onResult: (Boolean, String) -> Unit) -> Unit,
    onOpenAddresses: () -> Unit,
    onOpenOrders: () -> Unit,
    onTogglePushNotifications: (Boolean) -> Unit,
    onSelectThemeMode: (BksThemeMode) -> Unit,
    onSubmitSupportTicket: (subject: String, message: String, orderCode: String?, onResult: (Boolean, String) -> Unit) -> Unit = { _, _, _, cb -> cb(true, "") },
    onLogout: () -> Unit,
    onBottomTabSelected: (CustomerBottomTab) -> Unit
) {
    val colors = BksTheme.colors
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    var showEditProfile by remember { mutableStateOf(false) }
    var showWalletDialog by remember { mutableStateOf(false) }
    var showRateCardDialog by remember { mutableStateOf(false) }
    var showBillingInfoDialog by remember { mutableStateOf(false) }
    var showPolicyDialog by remember { mutableStateOf(false) }
    var showOffersDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var referralCopied by remember { mutableStateOf(false) }

    val referralCode = remember(uiState.customer.id) {
        "BKS" + uiState.customer.id.filter { it.isLetterOrDigit() }.takeLast(5).uppercase().ifBlank { "BONUS50" }
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            BksTopBar(
                title = "My Profile",
                subtitle = "BKS Customer Account"
            )
        },
        bottomBar = {
            BksCustomerBottomBar(
                selectedTab = CustomerBottomTab.PROFILE,
                onTabSelected = onBottomTabSelected
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Customer Header Card
            item {
                BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(colors.gold),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.customer.initials,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = colors.onGold
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = uiState.customer.name.ifBlank { "BKS Customer" },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.textPrimary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Verified Account",
                                    tint = colors.success,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (uiState.customer.phone.isNotBlank()) {
                                Text(
                                    text = uiState.customer.phone,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.goldAccentText
                                )
                            }
                            if (uiState.customer.email.isNotBlank()) {
                                Text(
                                    text = uiState.customer.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            Text(
                                text = "${uiState.customer.defaultArea}, ${uiState.customer.homeCity} • Since ${uiState.customer.memberSince}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted
                            )
                        }
                        IconButton(
                            onClick = { showEditProfile = true },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(colors.background)
                                .border(1.dp, colors.border, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit Profile",
                                tint = colors.goldAccentText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Account Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileStatTile(
                        value = "${uiState.orders.size}",
                        label = "Bookings",
                        modifier = Modifier.weight(1f),
                        onClick = onOpenOrders
                    )
                    ProfileStatTile(
                        value = "₹${uiState.walletBalance}",
                        label = "Wallet Bonus",
                        highlight = true,
                        modifier = Modifier.weight(1f),
                        onClick = { showWalletDialog = true }
                    )
                    ProfileStatTile(
                        value = "${uiState.savedAddresses.size}",
                        label = "Saved Places",
                        modifier = Modifier.weight(1f),
                        onClick = onOpenAddresses
                    )
                }
            }

            // Welcome Bonus & Refer Banner
            item {
                BksSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = colors.goldContainer,
                    borderColor = colors.gold.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.gold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = colors.onGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "₹50 Welcome Bonus & Referrals",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.goldAccentText
                            )
                            Text(
                                text = "Bonus auto-deducts from your delivery bill. Share your BKS code with friends:",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                            .clickable {
                                clipboardManager.setText(AnnotatedString(referralCode))
                                referralCopied = true
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Referral Code: $referralCode",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy",
                                tint = colors.goldAccentText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (referralCopied) "Copied!" else "Copy",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (referralCopied) colors.success else colors.goldAccentText
                            )
                        }
                    }
                }
            }

            // 2x2 Quick Shortcuts Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileQuickGridCard(
                            icon = Icons.Rounded.AccountBalanceWallet,
                            title = "BKS Wallet",
                            subtitle = "₹${uiState.walletBalance} bonus • Passbook",
                            modifier = Modifier.weight(1f),
                            onClick = { showWalletDialog = true }
                        )
                        ProfileQuickGridCard(
                            icon = Icons.Rounded.TwoWheeler,
                            title = "Rate Card",
                            subtitle = "Bike • Auto • Express",
                            modifier = Modifier.weight(1f),
                            onClick = { showRateCardDialog = true }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileQuickGridCard(
                            icon = Icons.Rounded.History,
                            title = "My Deliveries",
                            subtitle = "${uiState.orders.size} total orders",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenOrders
                        )
                        ProfileQuickGridCard(
                            icon = Icons.Rounded.SupportAgent,
                            title = "24/7 Support",
                            subtitle = "Raise or view tickets",
                            modifier = Modifier.weight(1f),
                            onClick = { showSupportDialog = true }
                        )
                    }
                }
            }

            // Theme Settings Card (Light / Dark / System Default)
            item {
                BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = colors.goldAccentText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Theme Settings",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Applies immediately across the entire app",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BksThemeMode.entries.forEach { mode ->
                            val selected = mode == uiState.themeMode
                            val modeIcon = when (mode) {
                                BksThemeMode.LIGHT -> Icons.Rounded.LightMode
                                BksThemeMode.DARK -> Icons.Rounded.DarkMode
                                BksThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectThemeMode(mode) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) colors.goldContainer else colors.background,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) colors.gold else colors.border
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = modeIcon,
                                        contentDescription = mode.label,
                                        tint = if (selected) colors.goldAccentText else colors.textSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (mode == BksThemeMode.SYSTEM) "System" else mode.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) colors.goldAccentText else colors.textPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Account Menu Items
            item {
                BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    ProfileMenuItem(
                        icon = Icons.Rounded.LocationOn,
                        title = "Saved Addresses",
                        subtitle = "${uiState.savedAddresses.size} pickup & drop places saved",
                        onClick = onOpenAddresses
                    )
                    ProfileMenuItem(
                        icon = Icons.Rounded.Payments,
                        title = "Rider Billing & Settlement",
                        subtitle = "Direct Book Now • Pay remaining bill in Rider App",
                        onClick = { showBillingInfoDialog = true }
                    )
                    ProfileMenuItem(
                        icon = Icons.Rounded.LocalOffer,
                        title = "Offers & Coupons",
                        subtitle = "${uiState.offers.size} active delivery deals",
                        onClick = { showOffersDialog = true }
                    )
                    ProfileMenuItem(
                        icon = Icons.Rounded.Security,
                        title = "Safety, Privacy & Cancellation",
                        subtitle = "Refund rules, verified riders & parcel care",
                        onClick = { showPolicyDialog = true }
                    )
                    ProfileMenuItem(
                        icon = Icons.Rounded.Settings,
                        title = "Settings",
                        subtitle = "Alerts & preferences",
                        onClick = { showSettingsDialog = true },
                        showBottomSpacing = false
                    )
                }
            }

            // Logout Button
            item {
                BksSurfaceCard(
                    containerColor = colors.errorContainer,
                    borderColor = colors.error.copy(alpha = 0.4f),
                    onClick = onLogout
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = colors.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Logout / Switch Account",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.error
                        )
                    }
                }
            }

            item {
                Text(
                    text = "BKS • All-in-One Delivery Solutions • Jamshedpur • v1.0.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 12.dp)
                )
            }
        }
    }

    if (showEditProfile) {
        EditProfileDialog(
            currentName = uiState.customer.name,
            currentPhone = uiState.customer.phone,
            currentEmail = uiState.customer.email,
            isBusy = uiState.isBusy,
            onDismiss = { showEditProfile = false },
            onSave = onUpdateProfile
        )
    }

    if (showWalletDialog) {
        AlertDialog(
            onDismissRequest = { showWalletDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            title = { Text("BKS Wallet (Welcome Bonus)") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.goldContainer)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "Available Bonus Balance",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary
                        )
                        Text(
                            text = "₹${uiState.walletBalance}",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = colors.goldAccentText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Every new account receives ₹50 Welcome Bonus. Wallet deducts automatically from your delivery bill; remaining amount settles in the Rider App.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }

                    if (uiState.walletTransactions.isNotEmpty()) {
                        Text(
                            text = "Bonus & Bill Passbook",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary
                        )
                        uiState.walletTransactions.take(8).forEach { txn ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.background)
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = txn.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = txn.createdAt,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textMuted
                                    )
                                }
                                val prefix = if (txn.type == "DEBIT") "-" else "+"
                                Text(
                                    text = "${prefix}₹${txn.amount}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (txn.type == "DEBIT") colors.error else colors.success
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "No wallet transactions yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showWalletDialog = false }) {
                    Text("Close", color = colors.goldAccentText)
                }
            }
        )
    }

    if (showRateCardDialog) {
        AlertDialog(
            onDismissRequest = { showRateCardDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            title = { Text("BKS Transparent Rate Card") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RateCardRow("Bike Parcel (≤ 20 kg)", "₹14 / km • Min ₹20")
                    RateCardRow("Bike Heavy (21 – 40 kg)", "₹50 / km • Min ₹50")
                    RateCardRow("3-Wheeler Cargo Auto", "₹60 base + ₹32 / km")
                    RateCardRow("Priority Express", "₹45 base + ₹24 / km")
                    HorizontalDivider(color = colors.border)
                    Text(
                        text = "Your BKS Wallet Bonus deducts automatically from the calculated bill. Remaining balance is paid directly to the rider via the Rider App.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showRateCardDialog = false }) {
                    Text("Got it", color = colors.goldAccentText)
                }
            }
        )
    }

    if (showBillingInfoDialog) {
        AlertDialog(
            onDismissRequest = { showBillingInfoDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            title = { Text("Rider App Billing & Settlement") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "• No online payment gateway is required while booking.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "• Tap Book Now to confirm immediately. Available BKS Wallet Welcome Bonus deducts automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "• Your remaining bill is displayed clearly in the order summary and collected/settled by your assigned rider via the BKS Rider App.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textPrimary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showBillingInfoDialog = false }) {
                    Text("Close", color = colors.goldAccentText)
                }
            }
        )
    }

    if (showPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPolicyDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            title = { Text("Safety, Privacy & Cancellation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "• Verified Riders: All BKS riders are KYC-verified with live order tracking.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "• Wallet Refund Protection: If an ongoing order is cancelled before delivery, any deducted BKS Wallet Bonus is refunded automatically to your wallet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "• Data Privacy: Your email, phone number, and saved addresses are stored securely in BKS servers solely for delivery coordination.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textPrimary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPolicyDialog = false }) {
                    Text("Close", color = colors.goldAccentText)
                }
            }
        )
    }

    if (showOffersDialog) {
        AlertDialog(
            onDismissRequest = { showOffersDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            title = { Text("Offers & Coupons") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.offers.forEach { coupon ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.background)
                                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "${coupon.code} — ${coupon.title}",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.goldAccentText
                            )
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
                TextButton(onClick = { showOffersDialog = false }) {
                    Text("Close", color = colors.goldAccentText)
                }
            }
        )
    }

    if (showSupportDialog) {
        var subject by remember { mutableStateOf("") }
        var orderCode by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }
        var ticketFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            title = { Text("Help & Support") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "BKS Jamshedpur 24/7 Support • Bistupur Main Road",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Issue Subject *") },
                        placeholder = { Text("e.g. Parcel delay / Fare query") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = orderCode,
                        onValueChange = { orderCode = it.uppercase() },
                        label = { Text("Order ID (Optional)") },
                        placeholder = { Text("e.g. BKS24109") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Message *") },
                        placeholder = { Text("Describe how we can help...") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ticketFeedback?.let { (ok, msg) ->
                        if (msg.isNotBlank()) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (ok) colors.success else colors.error
                            )
                        }
                    }

                    if (uiState.supportTickets.isNotEmpty()) {
                        Text(
                            text = "Your Recent Tickets",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary
                        )
                        uiState.supportTickets.take(4).forEach { ticket ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.background)
                                    .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = ticket.subject,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.textPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = ticket.status,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.goldAccentText
                                    )
                                }
                                Text(
                                    text = ticket.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isBusy,
                    onClick = {
                        onSubmitSupportTicket(subject, message, orderCode) { ok, feedback ->
                            ticketFeedback = Pair(ok, feedback)
                            if (ok) {
                                subject = ""
                                orderCode = ""
                                message = ""
                            }
                        }
                    }
                ) {
                    Text(
                        text = if (uiState.isBusy) "Sending..." else "Submit Ticket",
                        color = colors.goldAccentText
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showSupportDialog = false }) {
                    Text("Close", color = colors.textSecondary)
                }
            }
        )
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            title = { Text("Settings") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Order Alerts",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Live order & delivery alerts",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Switch(
                            checked = uiState.pushNotificationsEnabled,
                            onCheckedChange = onTogglePushNotifications,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onGold,
                                checkedTrackColor = colors.gold
                            )
                        )
                    }

                    Text(
                        text = "Appearance",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary
                    )
                    BksThemeMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectThemeMode(mode) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = mode == uiState.themeMode,
                                onClick = { onSelectThemeMode(mode) },
                                colors = RadioButtonDefaults.colors(selectedColor = colors.gold)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = mode.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("Done", color = colors.goldAccentText)
                }
            }
        )
    }
}

@Composable
private fun ProfileStatTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    val colors = BksTheme.colors
    BksSurfaceCard(
        modifier = modifier,
        containerColor = if (highlight) colors.goldContainer else colors.surface,
        borderColor = if (highlight) colors.gold else colors.border,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = if (highlight) colors.goldAccentText else colors.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ProfileQuickGridCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = BksTheme.colors
    BksSurfaceCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.goldContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.goldAccentText,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
        )
    }
}

@Composable
private fun RateCardRow(service: String, tariff: String) {
    val colors = BksTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = service,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textPrimary
        )
        Text(
            text = tariff,
            style = MaterialTheme.typography.labelMedium,
            color = colors.goldAccentText
        )
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    showBottomSpacing: Boolean = true
) {
    val colors = BksTheme.colors

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.goldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.goldAccentText,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colors.textMuted
            )
        }
        if (showBottomSpacing) {
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun EditProfileDialog(
    currentName: String,
    currentPhone: String,
    currentEmail: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, email: String, onResult: (Boolean, String) -> Unit) -> Unit
) {
    val colors = BksTheme.colors
    var name by remember { mutableStateOf(if (currentName == "BKS Customer") "" else currentName) }
    var phone by remember {
        mutableStateOf(InputValidation.extractIndianMobileDigits(currentPhone).take(10))
    }
    var email by remember { mutableStateOf(currentEmail) }
    var validationMessage by remember { mutableStateOf<String?>(null) }

    val nameError = if (name.isNotEmpty()) InputValidation.nameError(name) else null
    val phoneError = if (phone.isNotEmpty()) InputValidation.mobileError(phone) else null
    val emailError = if (email.isNotEmpty()) InputValidation.emailError(email) else null

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.textPrimary,
        title = { Text("Edit Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { raw ->
                        if (raw.length <= 60 && raw.none { it.isDigit() }) {
                            name = raw
                            validationMessage = null
                        }
                    },
                    label = { Text("Full Name *") },
                    isError = nameError != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { raw ->
                        phone = raw.filter { it.isDigit() }.take(10)
                        validationMessage = null
                    },
                    label = { Text("10-Digit Mobile Number *") },
                    isError = phoneError != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        validationMessage = null
                    },
                    label = { Text("Email Address *") },
                    isError = emailError != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                val shownError = validationMessage ?: nameError ?: phoneError ?: emailError
                if (!shownError.isNullOrBlank()) {
                    Text(
                        text = shownError,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isBusy,
                onClick = {
                    val checkErr = InputValidation.nameError(name)
                        ?: InputValidation.mobileError(phone)
                        ?: InputValidation.emailError(email)
                    if (checkErr != null) {
                        validationMessage = checkErr
                        return@TextButton
                    }
                    onSave(InputValidation.normalizeName(name), phone.trim(), email.trim().lowercase()) { ok, msg ->
                        if (ok) onDismiss() else validationMessage = msg
                    }
                }
            ) {
                Text(if (isBusy) "Saving..." else "Save", color = colors.goldAccentText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = colors.textSecondary)
            }
        }
    )
}
