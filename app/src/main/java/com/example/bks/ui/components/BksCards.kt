package com.example.bks.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bks.models.DeliveryService
import com.example.bks.models.MockOrder
import com.example.bks.models.OrderStatus
import com.example.bks.models.icon
import com.example.bks.ui.theme.BksTheme

/**
 * Shared layout and visual tokens so every screen & card across BKS uses consistent margins,
 * corner radii, internal padding, and card-to-card spacing.
 */
object BksUiTokens {
    val ScreenHorizontalPadding = 16.dp
    val CardCornerRadius = 20.dp
    val CompactCornerRadius = 14.dp
    val CardPadding = 16.dp
    val CompactCardPadding = 14.dp
    val CardSpacing = 12.dp
    val SectionSpacing = 18.dp
}

enum class BksGlassTone {
    NEUTRAL,
    GOLD,
    DARK
}

@Composable
fun BksGlassCard(
    modifier: Modifier = Modifier,
    tone: BksGlassTone = BksGlassTone.NEUTRAL,
    cornerRadius: Dp = BksUiTokens.CardCornerRadius,
    contentPadding: PaddingValues = PaddingValues(BksUiTokens.CardPadding),
    containerColor: Color? = null,
    borderColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = BksTheme.colors
    val shape = RoundedCornerShape(cornerRadius)

    val baseColor = when {
        containerColor != null -> containerColor
        tone == BksGlassTone.DARK -> Color(0xFF141720)
        tone == BksGlassTone.GOLD && colors.isDark -> Color(0xE6261E0B)
        tone == BksGlassTone.GOLD -> Color(0xF5FFF9E8)
        colors.isDark -> Color(0xE6171A23)
        else -> Color(0xF5FFFFFF)
    }

    val sheenBrush = when {
        tone == BksGlassTone.DARK -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.08f),
                Color.Transparent,
                colors.gold.copy(alpha = 0.10f)
            )
        )
        tone == BksGlassTone.GOLD && colors.isDark -> Brush.linearGradient(
            colors = listOf(
                colors.gold.copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.03f),
                colors.gold.copy(alpha = 0.06f)
            )
        )
        tone == BksGlassTone.GOLD -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.72f),
                colors.gold.copy(alpha = 0.08f),
                colors.gold.copy(alpha = 0.14f)
            )
        )
        colors.isDark -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = 0.02f),
                colors.gold.copy(alpha = 0.04f)
            )
        )
        else -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.75f),
                Color.White.copy(alpha = 0.25f),
                colors.gold.copy(alpha = 0.04f)
            )
        )
    }

    val borderBrush = when {
        borderColor != null -> Brush.linearGradient(
            listOf(borderColor, borderColor.copy(alpha = 0.55f))
        )
        tone == BksGlassTone.DARK -> Brush.linearGradient(
            listOf(colors.gold.copy(alpha = 0.50f), Color.White.copy(alpha = 0.14f))
        )
        tone == BksGlassTone.GOLD -> Brush.linearGradient(
            listOf(
                colors.gold.copy(alpha = if (colors.isDark) 0.58f else 0.70f),
                colors.gold.copy(alpha = 0.24f)
            )
        )
        colors.isDark -> Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.16f),
                colors.border.copy(alpha = 0.85f),
                colors.gold.copy(alpha = 0.18f)
            )
        )
        else -> Brush.linearGradient(
            listOf(
                Color.White,
                Color(0xFFDCE1EC),
                colors.gold.copy(alpha = 0.22f)
            )
        )
    }

    val elevation = when {
        tone == BksGlassTone.DARK -> 8.dp
        colors.isDark -> 4.dp
        else -> 5.dp
    }
    val shadowTint = if (colors.isDark || tone == BksGlassTone.DARK) {
        Color(0x70000000)
    } else {
        Color(0x1C111216)
    }

    Surface(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                clip = false,
                ambientColor = shadowTint,
                spotColor = shadowTint
            )
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = baseColor,
        border = BorderStroke(1.dp, borderBrush),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(sheenBrush)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content
            )
        }
    }
}

@Composable
fun BksSurfaceCard(
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(BksUiTokens.CardPadding),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    BksGlassCard(
        modifier = modifier,
        tone = BksGlassTone.NEUTRAL,
        cornerRadius = BksUiTokens.CardCornerRadius,
        contentPadding = contentPadding,
        containerColor = containerColor,
        borderColor = borderColor,
        onClick = onClick,
        content = content
    )
}

/**
 * Clean, balanced, consistent-dimension card for active BKS delivery services.
 */
@Composable
fun BksBookableServiceCard(
    service: DeliveryService,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BksTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "service_card_scale"
    )

    BksGlassCard(
        modifier = modifier
            .heightIn(min = 136.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        tone = BksGlassTone.NEUTRAL,
        contentPadding = PaddingValues(BksUiTokens.CompactCardPadding),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.goldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = service.type.icon(),
                        contentDescription = service.title,
                        tint = colors.goldAccentText,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = service.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = service.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = service.rateHint,
                style = MaterialTheme.typography.labelMedium,
                color = colors.goldAccentText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Visually secondary, compact glass card for Coming Soon services.
 */
@Composable
fun BksComingSoonServiceCard(
    service: DeliveryService,
    onDisabledClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BksTheme.colors

    BksGlassCard(
        modifier = modifier,
        tone = BksGlassTone.NEUTRAL,
        cornerRadius = BksUiTokens.CardCornerRadius,
        contentPadding = PaddingValues(12.dp),
        containerColor = if (colors.isDark) Color(0xCC13161E) else Color(0xEEF0F3F8),
        borderColor = colors.border.copy(alpha = 0.75f),
        onClick = onDisabledClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceElevated)
                    .alpha(0.8f),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = service.type.icon(),
                    contentDescription = service.title,
                    tint = colors.textMuted,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = service.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Coming Soon",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = colors.textMuted
                    )
                }
            }
        }
    }
}

@Composable
fun BksOrderStatusPill(
    status: OrderStatus,
    modifier: Modifier = Modifier
) {
    val colors = BksTheme.colors
    val (bgColor, textColor) = when (status) {
        OrderStatus.DELIVERED -> colors.successContainer to colors.success
        OrderStatus.CANCELLED -> colors.errorContainer to colors.error
        OrderStatus.IN_TRANSIT, OrderStatus.NEAR_DESTINATION -> colors.goldContainer to colors.goldAccentText
        else -> colors.infoContainer to colors.info
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.displayLabel,
            style = MaterialTheme.typography.labelSmall,
            color = textColor
        )
    }
}

/**
 * Compact, clean order summary card used on Home Recent Bookings and Orders History.
 */
@Composable
fun BksOrderSummaryCard(
    order: MockOrder,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BksTheme.colors

    BksSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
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
                        imageVector = order.serviceType.icon(),
                        contentDescription = order.serviceTitle,
                        tint = colors.goldAccentText,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.serviceTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "#${order.orderId} • ${order.createdAtLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            BksOrderStatusPill(status = order.status)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(colors.pickupGreen)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = order.pickupArea.substringBefore(","),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .size(13.dp)
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(colors.dropOrange)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = order.dropArea.substringBefore(","),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = order.etaLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
            Text(
                text = order.formattedFare,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = colors.goldAccentText
            )
        }
    }
}
