package com.example.bks.models

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.ElectricRickshaw
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.ui.graphics.vector.ImageVector

enum class ServiceType {
    BIKE_DELIVERY,
    AUTO_DELIVERY,
    EXPRESS_DELIVERY,
    MINI_TRUCK,
    GROCERY_DELIVERY,
    FOOD_DELIVERY,
    BUSINESS_DELIVERY
}

data class DeliveryService(
    val id: String,
    val type: ServiceType,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val isBookable: Boolean,
    val badgeText: String? = null,
    val etaHint: String,
    val rateHint: String
)

fun ServiceType.icon(): ImageVector = when (this) {
    ServiceType.BIKE_DELIVERY -> Icons.Rounded.TwoWheeler
    ServiceType.AUTO_DELIVERY -> Icons.Rounded.ElectricRickshaw
    ServiceType.EXPRESS_DELIVERY -> Icons.Rounded.Bolt
    ServiceType.MINI_TRUCK -> Icons.Rounded.LocalShipping
    ServiceType.GROCERY_DELIVERY -> Icons.Rounded.ShoppingBasket
    ServiceType.FOOD_DELIVERY -> Icons.Rounded.Restaurant
    ServiceType.BUSINESS_DELIVERY -> Icons.Rounded.BusinessCenter
}
