package com.example.bks.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bks.models.DeliveryService
import com.example.bks.models.ServiceType
import com.example.bks.models.icon
import com.example.bks.ui.components.BksGlassCard
import com.example.bks.ui.components.BksGlassTone
import com.example.bks.ui.components.BksTopBar
import com.example.bks.ui.components.BksUiTokens
import com.example.bks.ui.theme.BksTheme
import kotlinx.coroutines.launch

@Composable
fun AllServicesScreen(
    services: List<DeliveryService>,
    onBackClick: () -> Unit,
    onServiceSelected: (ServiceType) -> Unit
) {
    val colors = BksTheme.colors
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val bookable = remember(services) { services.filter { it.isBookable } }
    val comingSoon = remember(services) { services.filter { !it.isBookable } }

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            BksTopBar(
                title = "All Services",
                subtitle = "BKS – All-in-One Delivery Solutions",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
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
                Text(
                    text = "Available to Book",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.goldAccentText
                )
            }

            items(bookable, key = { it.id }) { service ->
                ServiceDetailListCard(
                    service = service,
                    onClick = { onServiceSelected(service.type) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Coming Soon to Jamshedpur",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textSecondary
                )
            }

            items(comingSoon, key = { it.id }) { service ->
                ServiceDetailListCard(
                    service = service,
                    onClick = {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "${service.title} booking is disabled until launch."
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ServiceDetailListCard(
    service: DeliveryService,
    onClick: () -> Unit
) {
    val colors = BksTheme.colors

    BksGlassCard(
        modifier = Modifier.fillMaxWidth(),
        tone = if (service.isBookable) BksGlassTone.GOLD else BksGlassTone.NEUTRAL,
        cornerRadius = BksUiTokens.CardCornerRadius,
        contentPadding = PaddingValues(BksUiTokens.CardPadding),
        containerColor = if (service.isBookable) null else colors.surfaceMuted,
        borderColor = if (service.isBookable) null else colors.border.copy(alpha = 0.7f),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        if (service.isBookable) {
                            Brush.linearGradient(
                                listOf(colors.gold, colors.gold.copy(alpha = 0.8f))
                            )
                        } else {
                            Brush.linearGradient(
                                listOf(colors.surfaceElevated, colors.surfaceElevated)
                            )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = service.type.icon(),
                    contentDescription = service.title,
                    tint = if (service.isBookable) colors.onGold else colors.textMuted,
                    modifier = Modifier.size(27.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                val badge = service.badgeText.orEmpty()
                if (service.isBookable && badge.isNotBlank()) {
                    Text(
                        text = "$badge • ${service.etaHint}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        ),
                        color = colors.goldAccentText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = service.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (service.isBookable) FontWeight.ExtraBold else FontWeight.SemiBold
                    ),
                    color = if (service.isBookable) colors.textPrimary else colors.textSecondary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = service.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (service.isBookable) colors.textSecondary else colors.textMuted
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            if (service.isBookable) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.gold
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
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
            } else {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
