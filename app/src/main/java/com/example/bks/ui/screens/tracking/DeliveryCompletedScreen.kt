package com.example.bks.ui.screens.tracking

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.bks.models.MockOrder
import com.example.bks.ui.components.BksPrimaryButton
import com.example.bks.ui.components.BksSurfaceCard
import com.example.bks.ui.components.BksUiTokens
import com.example.bks.ui.components.BookingSummaryRow
import com.example.bks.ui.theme.BksTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeliveryCompletedScreen(
    order: MockOrder?,
    onSubmitRating: (orderId: String, stars: Int, review: String) -> Unit,
    onDoneWithoutRating: () -> Unit
) {
    val colors = BksTheme.colors
    var selectedStars by remember { mutableIntStateOf(5) }
    var selectedTags by remember { mutableStateOf(setOf("On-time delivery")) }
    var reviewText by remember { mutableStateOf("") }

    val badgeScale = remember { Animatable(0.45f) }
    LaunchedEffect(Unit) {
        badgeScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val ratingCaption = when (selectedStars) {
        1 -> "Needs Improvement"
        2 -> "Below Expectations"
        3 -> "Good Experience"
        4 -> "Very Good Service!"
        else -> "Excellent Delivery!"
    }

    val complimentTags = listOf(
        "On-time delivery",
        "Polite rider",
        "Safe parcel handling",
        "Smooth communication"
    )

    Scaffold(
        containerColor = colors.background,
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
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BksPrimaryButton(
                        text = "Submit Rating & Finish",
                        onClick = {
                            if (order != null) {
                                val combinedReview = buildString {
                                    if (selectedTags.isNotEmpty()) {
                                        append(selectedTags.joinToString(", "))
                                    }
                                    if (reviewText.isNotBlank()) {
                                        if (isNotEmpty()) append(" • ")
                                        append(reviewText.trim())
                                    }
                                }
                                onSubmitRating(order.orderId, selectedStars, combinedReview)
                            } else {
                                onDoneWithoutRating()
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(onClick = onDoneWithoutRating) {
                        Text(
                            text = "Back to Home",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .imePadding(),
            contentPadding = PaddingValues(
                horizontal = BksUiTokens.ScreenHorizontalPadding,
                vertical = 14.dp
            ),
            verticalArrangement = Arrangement.spacedBy(BksUiTokens.CardSpacing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(94.dp)
                            .scale(badgeScale.value)
                            .clip(CircleShape)
                            .background(colors.successContainer)
                            .border(2.dp, colors.success, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Delivered",
                            tint = colors.success,
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Delivered Successfully!",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Thank you for choosing BKS – All-in-One Delivery Solutions.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (order != null) {
                item {
                    BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        BookingSummaryRow(label = "Order ID", value = "#${order.orderId}", highlightValue = true)
                        BookingSummaryRow(label = "Service", value = order.serviceTitle)
                        BookingSummaryRow(label = "Route", value = "${order.pickupArea.substringBefore(",")} → ${order.dropArea.substringBefore(",")}")
                        BookingSummaryRow(label = "Total Fare", value = order.formattedFare, highlightValue = true)
                    }
                }
            }

            item {
                BksSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Rate Your Delivery Partner",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        if (order != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${order.riderName} • ${order.riderVehicle}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.goldAccentText
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            (1..5).forEach { star ->
                                val filled = star <= selectedStars
                                IconButton(
                                    onClick = { selectedStars = star },
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Icon(
                                        imageVector = if (filled) {
                                            Icons.Rounded.Star
                                        } else {
                                            Icons.Rounded.StarBorder
                                        },
                                        contentDescription = "$star Star",
                                        tint = if (filled) colors.gold else colors.textMuted,
                                        modifier = Modifier.size(38.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = ratingCaption,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.goldAccentText
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            complimentTags.forEach { tag ->
                                val active = tag in selectedTags
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            selectedTags = if (active) {
                                                selectedTags - tag
                                            } else {
                                                selectedTags + tag
                                            }
                                        },
                                    shape = RoundedCornerShape(50),
                                    color = if (active) colors.goldContainer else colors.background,
                                    border = BorderStroke(
                                        1.dp,
                                        if (active) colors.gold else colors.border
                                    )
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) colors.goldAccentText else colors.textSecondary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = reviewText,
                            onValueChange = { reviewText = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    text = "Share feedback about your delivery (optional)...",
                                    color = colors.textMuted
                                )
                            },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.gold,
                                unfocusedBorderColor = colors.border,
                                focusedContainerColor = colors.background,
                                unfocusedContainerColor = colors.background,
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary,
                                cursorColor = colors.gold
                            )
                        )
                    }
                }
            }
        }
    }
}
