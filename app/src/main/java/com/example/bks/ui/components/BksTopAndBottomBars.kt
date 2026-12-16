package com.example.bks.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bks.ui.theme.BksTheme

@Composable
fun BksTopBar(
    title: String,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val colors = BksTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BksUiTokens.ScreenHorizontalPadding, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBackClick != null) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(1.dp, colors.border, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                content = actions
            )
        }
        HorizontalDivider(color = colors.border.copy(alpha = 0.7f))
    }
}

enum class CustomerBottomTab(
    val label: String,
    val icon: ImageVector
) {
    HOME("Home", Icons.Rounded.Home),
    ORDERS("Orders", Icons.Rounded.History),
    BOOK("Book", Icons.Rounded.TwoWheeler),
    TRACK("Track", Icons.Rounded.MyLocation),
    PROFILE("Profile", Icons.Rounded.Person)
}

/**
 * Floating bottom navigation bar with a prominent central circular yellow Book button.
 * Respects system navigation bar insets cleanly.
 */
@Composable
fun BksCustomerBottomBar(
    selectedTab: CustomerBottomTab,
    onTabSelected: (CustomerBottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BksTheme.colors
    val bookInteraction = remember { MutableInteractionSource() }
    val isBookPressed by bookInteraction.collectIsPressedAsState()
    val bookScale by animateFloatAsState(
        targetValue = if (isBookPressed) 0.92f else 1f,
        animationSpec = tween(100),
        label = "book_fab_scale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .navigationBarsPadding()
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp),
            color = colors.surface,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            shadowElevation = if (colors.isDark) 0.dp else 12.dp
        ) {
            Column {
                HorizontalDivider(color = colors.border.copy(alpha = 0.65f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomNavItem(
                            tab = CustomerBottomTab.HOME,
                            isSelected = selectedTab == CustomerBottomTab.HOME,
                            onClick = { onTabSelected(CustomerBottomTab.HOME) }
                        )
                        BottomNavItem(
                            tab = CustomerBottomTab.ORDERS,
                            isSelected = selectedTab == CustomerBottomTab.ORDERS,
                            onClick = { onTabSelected(CustomerBottomTab.ORDERS) }
                        )
                    }

                    // Dead-center label under the floating Book circle
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(64.dp)
                            .padding(top = 26.dp)
                    ) {
                        Text(
                            text = "Book",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.textPrimary
                        )
                    }

                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomNavItem(
                            tab = CustomerBottomTab.TRACK,
                            isSelected = selectedTab == CustomerBottomTab.TRACK,
                            onClick = { onTabSelected(CustomerBottomTab.TRACK) }
                        )
                        BottomNavItem(
                            tab = CustomerBottomTab.PROFILE,
                            isSelected = selectedTab == CustomerBottomTab.PROFILE,
                            onClick = { onTabSelected(CustomerBottomTab.PROFILE) }
                        )
                    }
                }
            }
        }

        // Floating central circular yellow Book CTA
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 0.dp)
                .size(54.dp)
                .graphicsLayer {
                    scaleX = bookScale
                    scaleY = bookScale
                }
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    ambientColor = colors.gold,
                    spotColor = colors.gold
                )
                .clip(CircleShape)
                .background(colors.gold)
                .border(3.dp, colors.surface, CircleShape)
                .clickable(
                    interactionSource = bookInteraction,
                    indication = null,
                    onClick = { onTabSelected(CustomerBottomTab.BOOK) }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.TwoWheeler,
                contentDescription = "Book Delivery",
                tint = colors.onGold,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    tab: CustomerBottomTab,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = BksTheme.colors
    val tint by animateColorAsState(
        targetValue = if (isSelected) colors.textPrimary else colors.textMuted,
        animationSpec = tween(160),
        label = "nav_item_tint"
    )
    val iconPillBg by animateColorAsState(
        targetValue = if (isSelected) colors.gold else Color.Transparent,
        animationSpec = tween(160),
        label = "nav_pill_bg"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(iconPillBg)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = tab.icon,
                contentDescription = tab.label,
                tint = if (isSelected) colors.onGold else tint,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            ),
            color = tint,
            maxLines = 1,
            softWrap = false
        )
    }
}
