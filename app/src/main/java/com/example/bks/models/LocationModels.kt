package com.example.bks.models

enum class LocationPickerTarget(val screenTitle: String) {
    CURRENT("Select Delivery City / Area"),
    PICKUP("Select Pickup Location"),
    DROP("Select Drop Location")
}

data class BksAddress(
    val id: String,
    val label: String,
    val areaName: String,
    val fullAddress: String,
    val city: String = "Jamshedpur, Jharkhand",
    val landmark: String = "",
    val mapX: Float = 0.5f,
    val mapY: Float = 0.5f,
    val lat: Double = 22.8046,
    val lng: Double = 86.2029,
    val isCurrentLocation: Boolean = false
) {
    val shortCityDisplay: String
        get() {
            val cityPart = city.substringBefore(",").trim()
            return when {
                cityPart.isBlank() || cityPart.equals(areaName, ignoreCase = true) -> areaName
                else -> "$areaName, $cityPart"
            }
        }
}
