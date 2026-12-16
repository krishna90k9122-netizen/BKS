package com.example.bks.ui.screens.booking

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.bks.models.MockOrder
import com.example.bks.ui.components.BksPrimaryButton
import com.example.bks.ui.components.BksSecondaryButton
import com.example.bks.ui.components.BksSurfaceCard
import com.example.bks.ui.components.BksUiTokens
import com.example.bks.ui.components.BookingSummaryRow
import com.example.bks.ui.theme.BksTheme

@Composable
fun OrderConfirmedScreen(
    order: MockOrder?,
    onTrackOrderClick: (String) -> Unit,
    onBackToHomeClick: () -> Unit
) {
    val colors = BksTheme.colors
    val badgeScale = remember { Animatable(0.4f) }

    LaunchedEffect(Unit) {
        badgeScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(BksUiTokens.ScreenHorizontalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(110.dp)
                .scale(badgeScale.value)
                .clip(CircleShape)
                .background(colors.successContainer)
                .border(2.dp, colors.success, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Order Confirmed",
                tint = colors.success,
                modifier = Modifier.size(56.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Order Confirmed!",
            style = MaterialTheme.typography.headlineLarge,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Your BKS delivery request has been registered in Jamshedpur.",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (order != null) {
            BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "ORDER ID",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "#${order.orderId}",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = colors.goldAccentText
                )

                Spacer(modifier = Modifier.height(14.dp))

                BookingSummaryRow(label = "Service", value = order.serviceTitle)
                BookingSummaryRow(label = "Pickup", value = order.pickupArea)
                BookingSummaryRow(label = "Drop", value = order.dropArea)
                BookingSummaryRow(label = "Total Bill", value = order.formattedFare)
                if (order.walletUsed > 0) {
                    BookingSummaryRow(
                        label = "Wallet Used",
                        value = "-₹${order.walletUsed}",
                        highlightValue = true
                    )
                }
                BookingSummaryRow(
                    label = "Payable in Rider App",
                    value = "₹${order.riderPayableAmount}",
                    highlightValue = true
                )
                if (!order.deliveryPin.isNullOrBlank()) {
                    BookingSummaryRow(
                        label = "Delivery PIN (Share with Rider)",
                        value = order.deliveryPin,
                        highlightValue = true
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        if (order != null) {
            BksPrimaryButton(
                text = "Track Order",
                leadingIcon = Icons.Rounded.LocalShipping,
                onClick = { onTrackOrderClick(order.orderId) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        BksSecondaryButton(
            text = "Back to Home",
            onClick = onBackToHomeClick
        )
    }
}
