package com.example.bks.data

import com.example.bks.models.BksAddress
import com.example.bks.models.BksNotification
import com.example.bks.models.CustomerProfile
import com.example.bks.models.DeliveryService
import com.example.bks.models.MockOrder
import com.example.bks.models.OfferCoupon
import com.example.bks.models.OrderStatus
import com.example.bks.models.PaymentMethod
import com.example.bks.models.PromoBanner
import com.example.bks.models.ServiceType

object MockBksRepository {

    val defaultCustomer = CustomerProfile(
        id = "CUST-JSR-101",
        name = "Rohit Sharma",
        phone = "+91 98351 42810",
        email = "rohit.sharma@jamshedpur.in",
        homeCity = "Jamshedpur, Jharkhand",
        defaultArea = "Bistupur",
        memberSince = "Nov 2026"
    )

    val services: List<DeliveryService> = listOf(
        DeliveryService(
            id = "srv_bike",
            type = ServiceType.BIKE_DELIVERY,
            title = "Bike Delivery",
            shortTitle = "Bike",
            subtitle = "Documents, small & medium parcels up to 60 kg",
            isBookable = true,
            badgeText = "INSTANT",
            etaHint = "10–25 mins",
            rateHint = "From ₹14/km"
        ),
        DeliveryService(
            id = "srv_auto",
            type = ServiceType.AUTO_DELIVERY,
            title = "Auto Delivery",
            shortTitle = "Auto",
            subtitle = "Shop stock, hardware & medium cargo loads",
            isBookable = true,
            badgeText = "POPULAR",
            etaHint = "20–35 mins",
            rateHint = "Route based"
        ),
        DeliveryService(
            id = "srv_express",
            type = ServiceType.EXPRESS_DELIVERY,
            title = "Express Delivery",
            shortTitle = "Express",
            subtitle = "Priority urgent parcel drop across Jamshedpur",
            isBookable = true,
            badgeText = "PRIORITY",
            etaHint = "Fastest",
            rateHint = "Fast & Urgent"
        ),
        DeliveryService(
            id = "srv_mini_truck",
            type = ServiceType.MINI_TRUCK,
            title = "Mini Truck",
            shortTitle = "Mini Truck",
            subtitle = "Heavy industrial & commercial goods transport",
            isBookable = false,
            badgeText = "COMING SOON",
            etaHint = "Launching soon",
            rateHint = "Stay tuned"
        ),
        DeliveryService(
            id = "srv_grocery",
            type = ServiceType.GROCERY_DELIVERY,
            title = "Grocery Delivery",
            shortTitle = "Grocery",
            subtitle = "Daily essentials & local kirana doorstep drops",
            isBookable = false,
            badgeText = "COMING SOON",
            etaHint = "Launching soon",
            rateHint = "Stay tuned"
        ),
        DeliveryService(
            id = "srv_food",
            type = ServiceType.FOOD_DELIVERY,
            title = "Food Delivery",
            shortTitle = "Food",
            subtitle = "Hot meals from Jamshedpur restaurants & cafes",
            isBookable = false,
            badgeText = "COMING SOON",
            etaHint = "Launching soon",
            rateHint = "Stay tuned"
        ),
        DeliveryService(
            id = "srv_business",
            type = ServiceType.BUSINESS_DELIVERY,
            title = "Business Delivery",
            shortTitle = "Business",
            subtitle = "D2C sellers, boutiques & B2B recurring dispatches",
            isBookable = false,
            badgeText = "COMING SOON",
            etaHint = "Launching soon",
            rateHint = "Stay tuned"
        )
    )

    val jamshedpurLocations: List<BksAddress> = listOf(
        BksAddress(
            id = "loc_bistupur",
            label = "Current Location",
            areaName = "Bistupur",
            fullAddress = "Main Road, Near Regal Square, Bistupur, Jamshedpur",
            landmark = "Opposite Regal Maidan",
            mapX = 0.38f,
            mapY = 0.56f,
            lat = 22.7925,
            lng = 86.1842,
            isCurrentLocation = true
        ),
        BksAddress(
            id = "loc_sakchi",
            label = "Work",
            areaName = "Sakchi",
            fullAddress = "SNP Area, Sakchi Golchakkar, Jamshedpur",
            landmark = "Near Sakchi Market Gate",
            mapX = 0.55f,
            mapY = 0.48f,
            lat = 22.8046,
            lng = 86.2029
        ),
        BksAddress(
            id = "loc_sonari",
            label = "Home",
            areaName = "Sonari",
            fullAddress = "Airport Road, Khutadih, Sonari, Jamshedpur",
            landmark = "Near Sonari Aerodrome",
            mapX = 0.22f,
            mapY = 0.36f,
            lat = 22.8135,
            lng = 86.1679
        ),
        BksAddress(
            id = "loc_kadma",
            label = "Saved",
            areaName = "Kadma",
            fullAddress = "Uliyan Main Road, Near Bhatia Park, Kadma, Jamshedpur",
            landmark = "Bhatia Park Chowk",
            mapX = 0.26f,
            mapY = 0.52f,
            lat = 22.7962,
            lng = 86.1604
        ),
        BksAddress(
            id = "loc_telco",
            label = "Warehouse",
            areaName = "Telco Colony",
            fullAddress = "Kharangajhar Market, Telco Colony, Jamshedpur",
            landmark = "Near Tata Motors Main Gate",
            mapX = 0.80f,
            mapY = 0.58f,
            lat = 22.7689,
            lng = 86.2454
        ),
        BksAddress(
            id = "loc_adityapur",
            label = "Industrial",
            areaName = "Adityapur",
            fullAddress = "RIT More, Adityapur Industrial Area, Jamshedpur",
            landmark = "Near NIT Jamshedpur Road",
            mapX = 0.14f,
            mapY = 0.72f,
            lat = 22.7858,
            lng = 86.1436
        ),
        BksAddress(
            id = "loc_mango",
            label = "Saved",
            areaName = "Mango",
            fullAddress = "Dimna Road, Near Sankosai Chowk, Mango, Jamshedpur",
            landmark = "Dimna Lake Road",
            mapX = 0.62f,
            mapY = 0.24f,
            lat = 22.8331,
            lng = 86.2165
        ),
        BksAddress(
            id = "loc_jugsalai",
            label = "Saved",
            areaName = "Jugsalai",
            fullAddress = "Station Road, Near Goushala Chowk, Jugsalai, Jamshedpur",
            landmark = "Near Tatanagar Railway Crossing",
            mapX = 0.36f,
            mapY = 0.76f,
            lat = 22.7712,
            lng = 86.1783
        ),
        BksAddress(
            id = "loc_golmuri",
            label = "Saved",
            areaName = "Golmuri",
            fullAddress = "Circus Maidan Road, Golmuri, Jamshedpur",
            landmark = "Near Golmuri Police Line",
            mapX = 0.68f,
            mapY = 0.50f,
            lat = 22.7995,
            lng = 86.2244
        )
    )

    val promoBanners: List<PromoBanner> = listOf(
        PromoBanner(
            id = "promo_1",
            badge = "JAMSHEDPUR EXPRESS",
            title = "Deliver Anything, Anywhere in JSR",
            subtitle = "Bike parcels starting at ₹14/km with transparent weight-based pricing.",
            ctaText = "Book Bike Parcel",
            targetService = ServiceType.BIKE_DELIVERY
        ),
        PromoBanner(
            id = "promo_2",
            badge = "HEAVY & BULK LOADS",
            title = "Need an Auto in Jamshedpur?",
            subtitle = "Book a spacious 3-wheeler cargo auto for boxes, appliances & store loads.",
            ctaText = "Book Auto Delivery",
            targetService = ServiceType.AUTO_DELIVERY
        ),
        PromoBanner(
            id = "promo_3",
            badge = "PRIORITY LANE",
            title = "Urgent Documents or Parcels?",
            subtitle = "Choose Express Delivery for dedicated point-to-point priority dispatch.",
            ctaText = "Book Express",
            targetService = ServiceType.EXPRESS_DELIVERY
        )
    )

    val offerCoupons: List<OfferCoupon> = listOf(
        OfferCoupon(
            id = "cpn_1",
            code = "BKS50",
            title = "Flat ₹50 OFF",
            description = "on your first Auto or Express Delivery",
            validUntil = "Valid all month"
        ),
        OfferCoupon(
            id = "cpn_2",
            code = "BKSJSR",
            title = "Zero Convenience Fee",
            description = "Pay only Distance × ₹/km on all Bike Parcel orders across Jamshedpur.",
            validUntil = "Valid all month"
        ),
        OfferCoupon(
            id = "cpn_4",
            code = "AUTOBIZ",
            title = "Shopkeepers Auto Pass",
            description = "Fast pickup priority for Jugsalai & Sakchi market shipments.",
            validUntil = "Limited period"
        )
    )

    val initialNotifications: List<BksNotification> = listOf(
        BksNotification(
            id = "notif_1",
            title = "Rider In Transit — #BKS24109",
            message = "Rahul Kumar is 4 mins away from Bistupur Regal Square.",
            timeAgo = "2m ago",
            isUnread = true
        ),
        BksNotification(
            id = "notif_2",
            title = "BKS Transparent Bike Pricing",
            message = "0–20 kg at ₹14/km • 20–40 kg at ₹50/km • 40–60 kg at ₹58/km.",
            timeAgo = "1h ago",
            isUnread = true
        ),
        BksNotification(
            id = "notif_3",
            title = "Upcoming Services in Jamshedpur",
            message = "Mini Truck, Grocery, Food & Business Delivery launching soon!",
            timeAgo = "Yesterday",
            isUnread = false
        )
    )

    val initialOrders: List<MockOrder> = listOf(
        MockOrder(
            orderId = "BKS24109",
            serviceType = ServiceType.BIKE_DELIVERY,
            serviceTitle = "Bike Delivery",
            pickupArea = "Sonari, Jamshedpur",
            pickupFullAddress = "Airport Road, Khutadih, Sonari, Jamshedpur",
            dropArea = "Bistupur, Jamshedpur",
            dropFullAddress = "Main Road, Near Regal Square, Bistupur, Jamshedpur",
            parcelSummary = "Office Legal Documents (3 kg)",
            weightKg = 3.0,
            distanceKm = 6.0,
            ratePerKm = 14,
            fareAmount = 84,
            paymentMethod = PaymentMethod.UPI,
            status = OrderStatus.IN_TRANSIT,
            createdAtLabel = "Today, 10:05 AM",
            etaLabel = "8 mins away",
            riderName = "Rahul Kumar",
            riderVehicle = "JH05 DQ 4821 • Hero Splendor+",
            riderPhone = "+91 91234 55120",
            riderRating = 4.9f
        ),
        MockOrder(
            orderId = "BKS24087",
            serviceType = ServiceType.BIKE_DELIVERY,
            serviceTitle = "Bike Delivery",
            pickupArea = "Sakchi, Jamshedpur",
            pickupFullAddress = "SNP Area, Sakchi Golchakkar, Jamshedpur",
            dropArea = "Telco Colony, Jamshedpur",
            dropFullAddress = "Kharangajhar Market, Telco Colony, Jamshedpur",
            parcelSummary = "Electronics Spare Box (10 kg)",
            weightKg = 10.0,
            distanceKm = 10.0,
            ratePerKm = 14,
            fareAmount = 140,
            paymentMethod = PaymentMethod.CASH,
            status = OrderStatus.DELIVERED,
            createdAtLabel = "Yesterday, 4:30 PM",
            etaLabel = "Delivered in 26 mins",
            riderName = "Vikash Mahato",
            riderVehicle = "JH05 CK 1904 • Honda Shine",
            riderPhone = "+91 98012 33410",
            riderRating = 4.8f
        ),
        MockOrder(
            orderId = "BKS24041",
            serviceType = ServiceType.AUTO_DELIVERY,
            serviceTitle = "Auto Delivery",
            pickupArea = "Jugsalai, Jamshedpur",
            pickupFullAddress = "Station Road, Jugsalai, Jamshedpur",
            dropArea = "Adityapur, Jamshedpur",
            dropFullAddress = "RIT More, Adityapur Industrial Area, Jamshedpur",
            parcelSummary = "Hardware Cartons (45 kg)",
            weightKg = 45.0,
            distanceKm = 7.5,
            ratePerKm = 0,
            fareAmount = 320,
            paymentMethod = PaymentMethod.CASH,
            status = OrderStatus.DELIVERED,
            createdAtLabel = "28 Nov, 11:15 AM",
            etaLabel = "Completed",
            riderName = "Santosh Yadav",
            riderVehicle = "JH05 AB 7742 • Piaggio Ape",
            riderPhone = "+91 94311 88920",
            riderRating = 4.7f
        ),
        MockOrder(
            orderId = "BKS23992",
            serviceType = ServiceType.EXPRESS_DELIVERY,
            serviceTitle = "Express Delivery",
            pickupArea = "Kadma, Jamshedpur",
            pickupFullAddress = "Uliyan Main Road, Kadma, Jamshedpur",
            dropArea = "Mango, Jamshedpur",
            dropFullAddress = "Dimna Road, Mango, Jamshedpur",
            parcelSummary = "Medical Report Envelope (1 kg)",
            weightKg = 1.0,
            distanceKm = 9.0,
            ratePerKm = 0,
            fareAmount = 190,
            paymentMethod = PaymentMethod.UPI,
            status = OrderStatus.CANCELLED,
            createdAtLabel = "25 Nov, 6:40 PM",
            etaLabel = "Cancelled by user",
            riderName = "Not Assigned",
            riderVehicle = "-",
            riderPhone = "-",
            riderRating = 0f
        )
    )
}
