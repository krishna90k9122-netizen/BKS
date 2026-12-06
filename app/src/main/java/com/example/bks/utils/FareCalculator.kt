package com.example.bks.utils

import com.example.bks.location.BksGeoService
import com.example.bks.models.BksAddress
import kotlin.math.roundToInt

sealed interface BikeFareResult {
    data class Valid(
        val distanceKm: Double,
        val weightKg: Double,
        val weightSlabLabel: String,
        val ratePerKm: Int,
        val totalFareRupees: Int,
        val estimatedTravelMinutes: Int
    ) : BikeFareResult

    data class Rejected(
        val reason: String
    ) : BikeFareResult
}

object FareCalculator {

    const val MAX_BIKE_PARCEL_WEIGHT_KG = 60.0

    /**
     * Exact BKS Bike Parcel weight-based rate rules:
     * - 0 kg to 20 kg: ₹14/km
     * - Above 20 kg to 40 kg: ₹50/km
     * - Above 40 kg to 60 kg: ₹58/km
     * - Above 60 kg: rejected for bike flow
     * Formula: Total fare = distanceKm * ratePerKm (no extra hidden fees or taxes).
     */
    fun calculateBikeParcelFare(
        distanceKm: Double,
        weightKg: Double
    ): BikeFareResult {
        if (distanceKm <= 0.0) {
            return BikeFareResult.Rejected("Select valid pickup and drop locations.")
        }
        if (weightKg <= 0.0) {
            return BikeFareResult.Rejected("Enter a parcel weight greater than 0 kg.")
        }
        if (weightKg > MAX_BIKE_PARCEL_WEIGHT_KG) {
            return BikeFareResult.Rejected(
                "Parcels above 60 kg cannot be booked via Bike Delivery until a separate vehicle rate is configured."
            )
        }

        val (slabLabel, ratePerKm) = when {
            weightKg <= 20.0 -> "0–20 kg" to 14
            weightKg <= 40.0 -> "Above 20–40 kg" to 50
            else -> "Above 40–60 kg" to 58
        }

        val totalFare = (distanceKm * ratePerKm).roundToInt()
        val estimatedMinutes = (distanceKm * 3.2).roundToInt().coerceAtLeast(8)

        return BikeFareResult.Valid(
            distanceKm = distanceKm,
            weightKg = weightKg,
            weightSlabLabel = slabLabel,
            ratePerKm = ratePerKm,
            totalFareRupees = totalFare,
            estimatedTravelMinutes = estimatedMinutes
        )
    }

    /**
     * Road-adjusted Jamshedpur GPS distance estimator between pickup and drop coordinates.
     */
    fun estimateMockJamshedpurDistanceKm(
        pickup: BksAddress,
        drop: BksAddress
    ): Double {
        if (pickup.id == drop.id) return 1.5
        return BksGeoService.calculateRoadDistanceKm(
            pickup.lat,
            pickup.lng,
            drop.lat,
            drop.lng
        )
    }
}
