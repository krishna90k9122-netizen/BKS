package com.example.bks.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ElectricRickshaw
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.bks.models.ServiceType
import com.example.bks.ui.theme.BksBlack
import com.example.bks.ui.theme.BksDropOrange
import com.example.bks.ui.theme.BksGold
import com.example.bks.ui.theme.BksGoldBright
import com.example.bks.ui.theme.BksGoldPressed
import com.example.bks.ui.theme.BksTheme

/**
 * Custom vector illustration for the Home Hero section:
 * Subtle city skyline + BKS yellow delivery scooter with rider & parcel box.
 */
@Composable
fun BksHeroScooterIllustration(
    modifier: Modifier = Modifier
) {
    val colors = BksTheme.colors
    val skylineColor = if (colors.isDark) Color(0xFF232836) else Color(0xFFE7EAF2)
    val groundShadow = if (colors.isDark) Color(0xFF0A0B0E) else Color(0xFFE0E4EE)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Subtle background buildings
        drawRect(skylineColor, Offset(w * 0.06f, h * 0.25f), Size(w * 0.14f, h * 0.57f))
        drawRect(skylineColor, Offset(w * 0.24f, h * 0.15f), Size(w * 0.18f, h * 0.67f))
        drawRect(skylineColor, Offset(w * 0.46f, h * 0.30f), Size(w * 0.14f, h * 0.52f))
        drawRect(skylineColor, Offset(w * 0.64f, h * 0.20f), Size(w * 0.20f, h * 0.62f))

        // Road shadow ellipse
        drawOval(
            color = groundShadow,
            topLeft = Offset(w * 0.12f, h * 0.81f),
            size = Size(w * 0.76f, h * 0.10f)
        )

        // Rear & Front wheels
        val wheelRadius = h * 0.115f
        val rearWheelCenter = Offset(w * 0.30f, h * 0.74f)
        val frontWheelCenter = Offset(w * 0.72f, h * 0.74f)

        drawCircle(BksBlack, radius = wheelRadius, center = rearWheelCenter)
        drawCircle(Color(0xFF9CA3AF), radius = wheelRadius * 0.48f, center = rearWheelCenter)
        drawCircle(BksBlack, radius = wheelRadius, center = frontWheelCenter)
        drawCircle(Color(0xFF9CA3AF), radius = wheelRadius * 0.48f, center = frontWheelCenter)

        // Scooter chassis
        val scooterBody = Path().apply {
            moveTo(w * 0.22f, h * 0.66f)
            lineTo(w * 0.42f, h * 0.66f)
            lineTo(w * 0.56f, h * 0.70f)
            lineTo(w * 0.66f, h * 0.44f)
            lineTo(w * 0.73f, h * 0.44f)
            lineTo(w * 0.77f, h * 0.68f)
            lineTo(w * 0.22f, h * 0.72f)
            close()
        }
        drawPath(scooterBody, color = BksGold)

        // Scooter seat
        drawRoundRect(
            color = BksBlack,
            topLeft = Offset(w * 0.34f, h * 0.52f),
            size = Size(w * 0.20f, h * 0.06f),
            cornerRadius = CornerRadius(8f, 8f)
        )

        // Rear BKS parcel box
        drawRoundRect(
            color = BksGoldBright,
            topLeft = Offset(w * 0.14f, h * 0.38f),
            size = Size(w * 0.20f, h * 0.22f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawRoundRect(
            color = BksBlack,
            topLeft = Offset(w * 0.14f, h * 0.38f),
            size = Size(w * 0.20f, h * 0.22f),
            cornerRadius = CornerRadius(10f, 10f),
            style = Stroke(width = 2.5f)
        )

        // Rider legs & torso
        drawLine(
            color = Color(0xFF1F2937),
            start = Offset(w * 0.45f, h * 0.54f),
            end = Offset(w * 0.54f, h * 0.69f),
            strokeWidth = w * 0.065f,
            cap = StrokeCap.Round
        )
        drawRoundRect(
            color = BksGoldPressed,
            topLeft = Offset(w * 0.42f, h * 0.32f),
            size = Size(w * 0.13f, h * 0.22f),
            cornerRadius = CornerRadius(14f, 14f)
        )

        // Rider arm reaching handlebar
        drawLine(
            color = BksBlack,
            start = Offset(w * 0.50f, h * 0.38f),
            end = Offset(w * 0.66f, h * 0.45f),
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round
        )

        // Rider helmet
        drawCircle(
            color = BksGold,
            radius = w * 0.075f,
            center = Offset(w * 0.50f, h * 0.22f)
        )
        drawArc(
            color = BksBlack,
            startAngle = -35f,
            sweepAngle = 80f,
            useCenter = true,
            topLeft = Offset(w * 0.45f, h * 0.16f),
            size = Size(w * 0.11f, h * 0.11f)
        )
    }
}

/**
 * Stylized express motorcycle illustration for the dark Promotional Banner.
 */
@Composable
fun BksPromoBikeIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Motion streaks
        drawLine(
            color = BksGold.copy(alpha = 0.35f),
            start = Offset(0f, h * 0.35f),
            end = Offset(w * 0.28f, h * 0.35f),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = BksGold.copy(alpha = 0.25f),
            start = Offset(w * 0.05f, h * 0.52f),
            end = Offset(w * 0.26f, h * 0.52f),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )

        // Wheels
        val wheelR = h * 0.17f
        drawCircle(Color(0xFF2B3040), wheelR, Offset(w * 0.30f, h * 0.72f))
        drawCircle(BksGold, wheelR * 0.45f, Offset(w * 0.30f, h * 0.72f))
        drawCircle(Color(0xFF2B3040), wheelR, Offset(w * 0.76f, h * 0.72f))
        drawCircle(BksGold, wheelR * 0.45f, Offset(w * 0.76f, h * 0.72f))

        // Sport bike fairing & tank
        val fairing = Path().apply {
            moveTo(w * 0.26f, h * 0.52f)
            lineTo(w * 0.50f, h * 0.36f)
            lineTo(w * 0.72f, h * 0.32f)
            lineTo(w * 0.82f, h * 0.50f)
            lineTo(w * 0.56f, h * 0.68f)
            lineTo(w * 0.32f, h * 0.64f)
            close()
        }
        drawPath(fairing, color = BksGold)

        // Windscreen
        val screen = Path().apply {
            moveTo(w * 0.66f, h * 0.32f)
            lineTo(w * 0.74f, h * 0.20f)
            lineTo(w * 0.78f, h * 0.34f)
            close()
        }
        drawPath(screen, color = BksGoldBright.copy(alpha = 0.7f))
    }
}

/**
 * Clean service illustration container for the Choose-a-Service cards.
 */
@Composable
fun BksServiceIllustrationBadge(
    serviceType: ServiceType,
    modifier: Modifier = Modifier
) {
    val colors = BksTheme.colors
    val iconVector = when (serviceType) {
        ServiceType.BIKE_DELIVERY -> Icons.Rounded.TwoWheeler
        ServiceType.AUTO_DELIVERY -> Icons.Rounded.ElectricRickshaw
        ServiceType.EXPRESS_DELIVERY -> Icons.Rounded.Inventory2
        else -> Icons.Rounded.Bolt
    }

    Box(
        modifier = modifier
            .size(44.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(colors.goldContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = iconVector,
            contentDescription = null,
            tint = colors.goldAccentText,
            modifier = Modifier.size(25.dp)
        )
    }
}

/**
 * Compact route thumbnail for the Active Order card on Home.
 */
@Composable
fun BksMiniRouteThumbnail(
    modifier: Modifier = Modifier
) {
    val colors = BksTheme.colors

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.mapBackground)
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawLine(colors.mapGrid, Offset(0f, h * 0.35f), Offset(w, h * 0.35f), 2f)
            drawLine(colors.mapGrid, Offset(0f, h * 0.70f), Offset(w, h * 0.70f), 2f)
            drawLine(colors.mapGrid, Offset(w * 0.42f, 0f), Offset(w * 0.42f, h), 2f)

            val route = Path().apply {
                moveTo(w * 0.24f, h * 0.72f)
                lineTo(w * 0.56f, h * 0.72f)
                lineTo(w * 0.56f, h * 0.28f)
                lineTo(w * 0.76f, h * 0.28f)
            }
            drawPath(
                path = route,
                color = colors.info,
                style = Stroke(
                    width = 5f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                )
            )

            // Rider green/gold dot
            drawCircle(colors.pickupGreen, radius = 8f, center = Offset(w * 0.24f, h * 0.72f))
            drawCircle(Color.White, radius = 3.5f, center = Offset(w * 0.24f, h * 0.72f))

            // Destination orange/gold dot
            drawCircle(BksDropOrange, radius = 8f, center = Offset(w * 0.76f, h * 0.28f))
            drawCircle(Color.White, radius = 3.5f, center = Offset(w * 0.76f, h * 0.28f))
        }
    }
}
