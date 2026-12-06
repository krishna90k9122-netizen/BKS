package com.example.bks.location

import com.example.bks.models.BksAddress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class BksLatLng(
    val lat: Double,
    val lng: Double
)

data class RoadRouteResult(
    val distanceKm: Double,
    val durationMinutes: Int,
    val routePoints: List<BksLatLng>
)

/**
 * Provider-agnostic location/routing service backed by OpenStreetMap Nominatim + OSRM driving route.
 * Works across all of India with zero API keys, and can be swapped cleanly to Google Places later.
 */
object BksGeoService {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    /**
     * Exact Haversine road-adjusted distance between two GPS coordinates (offline-safe).
     */
    fun calculateRoadDistanceKm(
        lat1: Double,
        lng1: Double,
        lat2: Double,
        lng2: Double
    ): Double {
        if (lat1 == lat2 && lng1 == lng2) return 1.5
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        val straightKm = earthRadiusKm * c
        val roadKm = (straightKm * 1.25).coerceAtLeast(1.2)
        return (roadKm * 10.0).roundToInt() / 10.0
    }

    private fun extractAreaAndCity(
        addr: JSONObject?,
        displayName: String,
        fallbackArea: String
    ): Pair<String, String> {
        fun cleanField(key: String): String? =
            addr?.optString(key)?.trim()?.takeIf { it.isNotBlank() }

        val area = cleanField("suburb")
            ?: cleanField("neighbourhood")
            ?: cleanField("residential")
            ?: cleanField("village")
            ?: cleanField("town")
            ?: cleanField("city_district")
            ?: cleanField("road")
            ?: cleanField("city")
            ?: displayName.substringBefore(",").trim().ifBlank { fallbackArea }

        val rawDistrict = cleanField("city")
            ?: cleanField("state_district")
            ?: cleanField("county")
            ?: cleanField("town")
            ?: ""
        val cleanedDistrict = rawDistrict.replace(" District", "", ignoreCase = true).trim()
        val state = cleanField("state") ?: ""

        val cityString = when {
            cleanedDistrict.isNotBlank() && state.isNotBlank() -> "$cleanedDistrict, $state"
            cleanedDistrict.isNotBlank() -> cleanedDistrict
            state.isNotBlank() -> state
            else -> "India"
        }

        return area to cityString
    }

    /**
     * Searches real towns, streets, and landmarks across India via OpenStreetMap Nominatim.
     */
    suspend fun searchPlaces(query: String): List<BksAddress> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.length < 3) return@withContext emptyList()

        val encoded = URLEncoder.encode(clean, "UTF-8")
        val url = "https://nominatim.openstreetmap.org/search" +
            "?q=$encoded&format=json&addressdetails=1&limit=7&countrycodes=in"

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "BKSDeliveryCustomerApp/1.0")
            .build()

        runCatching {
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use emptyList()
                val raw = response.body?.string().orEmpty()
                val arr = JSONArray(raw)
                val results = ArrayList<BksAddress>(arr.length())
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val lat = obj.optString("lat").toDoubleOrNull() ?: continue
                    val lng = obj.optString("lon").toDoubleOrNull() ?: continue
                    val displayName = obj.optString("display_name")
                    val addrObj = obj.optJSONObject("address")
                    val (area, cityStr) = extractAreaAndCity(addrObj, displayName, clean)

                    results.add(
                        BksAddress(
                            id = "osm_${obj.optLong("place_id", System.currentTimeMillis() + i)}",
                            label = "Map Search",
                            areaName = area,
                            fullAddress = displayName.take(120),
                            city = cityStr,
                            landmark = addrObj?.optString("road").orEmpty(),
                            lat = lat,
                            lng = lng,
                            isCurrentLocation = false
                        )
                    )
                }
                results
            }
        }.getOrDefault(emptyList())
    }

    /**
     * Reverse-geocodes live GPS or map-tapped coordinates at zoom=18 street precision.
     */
    suspend fun reverseGeocode(lat: Double, lng: Double): BksAddress = withContext(Dispatchers.IO) {
        val fallback = BksAddress(
            id = "gps_${lat.toString().take(7)}_${lng.toString().take(7)}",
            label = "Pinned Location",
            areaName = "Selected Pin",
            fullAddress = "GPS (${String.format("%.4f", lat)}, ${String.format("%.4f", lng)})",
            city = "Jharkhand",
            lat = lat,
            lng = lng,
            isCurrentLocation = true
        )

        val url = "https://nominatim.openstreetmap.org/reverse" +
            "?lat=$lat&lon=$lng&zoom=18&format=json&addressdetails=1"

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "BKSDeliveryCustomerApp/1.0")
            .build()

        runCatching {
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use fallback
                val obj = JSONObject(response.body?.string().orEmpty())
                val addr = obj.optJSONObject("address")
                val displayName = obj.optString("display_name").ifBlank { fallback.fullAddress }
                val (area, cityStr) = extractAreaAndCity(addr, displayName, "Current Area")

                BksAddress(
                    id = "gps_live",
                    label = "Current GPS Location",
                    areaName = area,
                    fullAddress = displayName.take(120),
                    city = cityStr,
                    landmark = addr?.optString("road").orEmpty(),
                    lat = lat,
                    lng = lng,
                    isCurrentLocation = true
                )
            }
        }.getOrDefault(fallback)
    }

    /**
     * Fetches real driving road route geometry & road km distance via OSRM,
     * falling back cleanly to road-adjusted Haversine distance offline.
     */
    suspend fun getDrivingRoute(
        pickup: BksAddress,
        drop: BksAddress
    ): RoadRouteResult = withContext(Dispatchers.IO) {
        val fallbackKm = calculateRoadDistanceKm(pickup.lat, pickup.lng, drop.lat, drop.lng)
        val fallbackPoints = listOf(
            BksLatLng(pickup.lat, pickup.lng),
            BksLatLng(drop.lat, drop.lng)
        )
        val fallback = RoadRouteResult(
            distanceKm = fallbackKm,
            durationMinutes = (fallbackKm * 3.0).roundToInt().coerceAtLeast(8),
            routePoints = fallbackPoints
        )

        if (pickup.lat == drop.lat && pickup.lng == drop.lng) {
            return@withContext fallback
        }

        val url = "https://router.project-osrm.org/route/v1/driving/" +
            "${pickup.lng},${pickup.lat};${drop.lng},${drop.lat}" +
            "?overview=full&geometries=geojson"

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "BKSDeliveryCustomerApp/1.0")
            .build()

        runCatching {
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use fallback
                val root = JSONObject(response.body?.string().orEmpty())
                val routes = root.optJSONArray("routes") ?: return@use fallback
                if (routes.length() == 0) return@use fallback

                val route0 = routes.getJSONObject(0)
                val meters = route0.optDouble("distance", fallbackKm * 1000.0)
                val seconds = route0.optDouble("duration", fallback.durationMinutes * 60.0)
                val coords = route0.optJSONObject("geometry")?.optJSONArray("coordinates")

                val points = ArrayList<BksLatLng>()
                if (coords != null) {
                    for (i in 0 until coords.length()) {
                        val pt = coords.getJSONArray(i)
                        val lon = pt.getDouble(0)
                        val lat = pt.getDouble(1)
                        points.add(BksLatLng(lat, lon))
                    }
                }

                val km = ((meters / 1000.0) * 10.0).roundToInt() / 10.0
                RoadRouteResult(
                    distanceKm = km.coerceAtLeast(1.0),
                    durationMinutes = (seconds / 60.0).roundToInt().coerceAtLeast(6),
                    routePoints = points.ifEmpty { fallbackPoints }
                )
            }
        }.getOrDefault(fallback)
    }
}
