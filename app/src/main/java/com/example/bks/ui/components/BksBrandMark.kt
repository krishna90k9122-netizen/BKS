package com.example.bks.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bks.ui.theme.BksGold
import com.example.bks.ui.theme.BksGoldBright
import com.example.bks.ui.theme.BksGoldPressed
import com.example.bks.ui.theme.BksTheme

/**
 * Clean golden BKS winged emblem rendered crisply via Compose Canvas.
 */
@Composable
fun BksWingEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val wingBrush = Brush.linearGradient(
            colors = listOf(BksGoldBright, BksGold, BksGoldPressed),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )

        // Top wing feather
        val topWing = Path().apply {
            moveTo(w * 0.06f, h * 0.14f)
            lineTo(w * 0.96f, h * 0.24f)
            lineTo(w * 0.86f, h * 0.40f)
            lineTo(w * 0.14f, h * 0.34f)
            close()
        }
        drawPath(topWing, brush = wingBrush)

        // Middle wing feather
        val midWing = Path().apply {
            moveTo(w * 0.16f, h * 0.44f)
            lineTo(w * 0.94f, h * 0.48f)
            lineTo(w * 0.84f, h * 0.64f)
            lineTo(w * 0.24f, h * 0.62f)
            close()
        }
        drawPath(midWing, brush = wingBrush)

        // Bottom wing feather
        val bottomWing = Path().apply {
            moveTo(w * 0.30f, h * 0.70f)
            lineTo(w * 0.90f, h * 0.72f)
            lineTo(w * 0.78f, h * 0.88f)
            lineTo(w * 0.40f, h * 0.86f)
            close()
        }
        drawPath(bottomWing, brush = wingBrush)
    }
}

@Composable
fun BksBrandLockup(
    modifier: Modifier = Modifier,
    showTagline: Boolean = false
) {
    val colors = BksTheme.colors

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BksWingEmblem(size = if (showTagline) 42.dp else 32.dp)
        Spacer(modifier = Modifier.width(8.dp))
        Column(verticalArrangement = Arrangement.Center) {
            Text(
                text = "BKS",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp,
                    fontSize = if (showTagline) 24.sp else 20.sp
                ),
                color = colors.textPrimary
            )
            if (showTagline) {
                Text(
                    text = "All-in-One Delivery Solutions",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
fun BksCityPill(
    text: String,
    modifier: Modifier = Modifier
) {
    val colors = BksTheme.colors

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = colors.goldAccentText
        )
    }
}
