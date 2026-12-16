package com.example.bks.ui.screens.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.bks.ui.components.BksBrandLockup
import com.example.bks.ui.components.BksPrimaryButton
import com.example.bks.ui.components.BksUiTokens
import com.example.bks.ui.theme.BksTheme
import kotlinx.coroutines.launch

private data class OnboardingPageData(
    val badge: String,
    val title: String,
    val description: String,
    val primaryIcon: ImageVector,
    val secondaryIcon: ImageVector,
    val highlightPill: String
)

private val onboardingPages = listOf(
    OnboardingPageData(
        badge = "FAST & RELIABLE",
        title = "Fast, Safe & Reliable Delivery",
        description = "From urgent documents in Bistupur to parcels in Telco — BKS riders deliver across Jamshedpur on time.",
        primaryIcon = Icons.Rounded.TwoWheeler,
        secondaryIcon = Icons.Rounded.Bolt,
        highlightPill = "10–25 min average pickup"
    ),
    OnboardingPageData(
        badge = "DOOR-TO-DOOR",
        title = "Door-to-Door Parcel Transportation",
        description = "Choose Bike Delivery or Auto Cargo tailored to your exact package needs.",
        primaryIcon = Icons.Rounded.Inventory2,
        secondaryIcon = Icons.Rounded.LocationOn,
        highlightPill = "Live route & status timeline"
    ),
    OnboardingPageData(
        badge = "RIDER APP BILLING",
        title = "Instant Booking & Easy Billing",
        description = "Book directly in seconds with fast parcel pickup and easy bill settlement in the Rider App.",
        primaryIcon = Icons.Rounded.Verified,
        secondaryIcon = Icons.Rounded.TwoWheeler,
        highlightPill = "Fast, simple & reliable"
    )
)

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit
) {
    val colors = BksTheme.colors
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == onboardingPages.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(
                horizontal = BksUiTokens.ScreenHorizontalPadding,
                vertical = 16.dp
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BksBrandLockup(showTagline = false)
            if (!isLastPage) {
                TextButton(onClick = onFinished) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary
                    )
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { pageIndex ->
            OnboardingPageContent(page = onboardingPages[pageIndex])
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(onboardingPages.size) { idx ->
                val selected = pagerState.currentPage == idx
                val width by animateDpAsState(
                    targetValue = if (selected) 28.dp else 8.dp,
                    label = "indicator_width"
                )
                val color by animateColorAsState(
                    targetValue = if (selected) colors.gold else colors.surfaceElevated,
                    label = "indicator_color"
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(8.dp)
                        .width(width)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }

        BksPrimaryButton(
            text = if (isLastPage) "Get Started" else "Next",
            trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
            onClick = {
                if (isLastPage) {
                    onFinished()
                } else {
                    scope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPageData) {
    val colors = BksTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(196.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(colors.surface)
                .border(1.dp, colors.gold.copy(alpha = 0.25f), RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(106.dp)
                    .clip(CircleShape)
                    .background(colors.goldContainer)
                    .border(1.dp, colors.gold.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = page.primaryIcon,
                    contentDescription = null,
                    tint = colors.goldAccentText,
                    modifier = Modifier.size(50.dp)
                )
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                shape = RoundedCornerShape(14.dp),
                color = colors.gold,
                border = BorderStroke(1.dp, colors.gold)
            ) {
                Icon(
                    imageVector = page.secondaryIcon,
                    contentDescription = null,
                    tint = colors.onGold,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(colors.goldContainer)
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = page.badge,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.goldAccentText
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = page.title,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = page.description,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colors.success)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = page.highlightPill,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textPrimary
            )
        }
    }
}
