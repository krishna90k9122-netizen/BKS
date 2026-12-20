const {
  PrismaClient,
  ServiceType,
  OrderStatus,
  PaymentMethod,
  PaymentStatus,
  WalletTxnType,
  SenderRole,
} = require("@prisma/client");

const prisma = new PrismaClient();

async function main() {
  console.log("Seeding complete BKS Jamshedpur production database...");

  // 1. Delivery Services (2 bookable + 4 coming soon)
  const services = [
    {
      id: "srv_bike",
      type: ServiceType.BIKE_DELIVERY,
      title: "Bike Delivery",
      shortTitle: "Bike",
      subtitle: "Documents, small & medium parcels up to 60 kg",
      isBookable: true,
      badgeText: "INSTANT",
      etaHint: "10–25 mins",
      rateHint: "Up to 60 kg",
      sortOrder: 1,
    },
    {
      id: "srv_auto",
      type: ServiceType.AUTO_DELIVERY,
      title: "Auto Delivery",
      shortTitle: "Auto",
      subtitle: "Shop stock, hardware & medium cargo loads",
      isBookable: true,
      badgeText: "POPULAR",
      etaHint: "20–35 mins",
      rateHint: "3-Wheeler Cargo",
      sortOrder: 2,
    },
    {
      id: "srv_mini_truck",
      type: ServiceType.MINI_TRUCK,
      title: "Mini Truck",
      shortTitle: "Mini Truck",
      subtitle: "Heavy industrial & commercial goods transport",
      isBookable: false,
      badgeText: "COMING SOON",
      etaHint: "Launching soon",
      rateHint: "Stay tuned",
      sortOrder: 4,
    },
    {
      id: "srv_grocery",
      type: ServiceType.GROCERY_DELIVERY,
      title: "Grocery Delivery",
      shortTitle: "Grocery",
      subtitle: "Daily essentials & local kirana doorstep drops",
      isBookable: false,
      badgeText: "COMING SOON",
      etaHint: "Launching soon",
      rateHint: "Stay tuned",
      sortOrder: 5,
    },
    {
      id: "srv_food",
      type: ServiceType.FOOD_DELIVERY,
      title: "Food Delivery",
      shortTitle: "Food",
      subtitle: "Hot meals from Jamshedpur restaurants & cafes",
      isBookable: false,
      badgeText: "COMING SOON",
      etaHint: "Launching soon",
      rateHint: "Stay tuned",
      sortOrder: 6,
    },
    {
      id: "srv_business",
      type: ServiceType.BUSINESS_DELIVERY,
      title: "Business Delivery",
      shortTitle: "Business",
      subtitle: "D2C sellers, boutiques & B2B recurring dispatches",
      isBookable: false,
      badgeText: "COMING SOON",
      etaHint: "Launching soon",
      rateHint: "Stay tuned",
      sortOrder: 7,
    },
  ];

  for (const s of services) {
    await prisma.service.upsert({
      where: { id: s.id },
      update: s,
      create: s,
    });
  }

  // 2. Database-Driven Pricing Rules
  const pricingRules = [
    {
      id: "rule_bike_0_20",
      serviceType: ServiceType.BIKE_DELIVERY,
      label: "0–20 kg",
      minWeightKg: 0,
      maxWeightKg: 20,
      baseFare: 0,
      ratePerKm: 14,
      minFare: 20,
      isActive: true,
    },
    {
      id: "rule_bike_20_40",
      serviceType: ServiceType.BIKE_DELIVERY,
      label: "20–40 kg",
      minWeightKg: 20.01,
      maxWeightKg: 40,
      baseFare: 0,
      ratePerKm: 50,
      minFare: 50,
      isActive: true,
    },
    {
      id: "rule_bike_40_60",
      serviceType: ServiceType.BIKE_DELIVERY,
      label: "40–60 kg",
      minWeightKg: 40.01,
      maxWeightKg: 60,
      baseFare: 0,
      ratePerKm: 58,
      minFare: 58,
      isActive: true,
    },
    {
      id: "rule_auto_std",
      serviceType: ServiceType.AUTO_DELIVERY,
      label: "Auto Cargo (up to 300 kg)",
      minWeightKg: 0,
      maxWeightKg: 300,
      baseFare: 60,
      ratePerKm: 32,
      minFare: 120,
      isActive: true,
    },
  ];

  for (const r of pricingRules) {
    await prisma.pricingRule.upsert({
      where: { id: r.id },
      update: r,
      create: r,
    });
  }

  // 3. Promo Banners
  const promoBanners = [
    {
      id: "promo_1",
      badge: "JAMSHEDPUR EXPRESS",
      title: "Deliver Anything, Anywhere in JSR",
      subtitle: "Fast point-to-point parcel pickup and drop across the city.",
      ctaText: "Book Bike Parcel",
      targetService: ServiceType.BIKE_DELIVERY,
    },
    {
      id: "promo_2",
      badge: "HEAVY & BULK LOADS",
      title: "Need an Auto in Jamshedpur?",
      subtitle: "Book a spacious 3-wheeler cargo auto for boxes, appliances & store loads.",
      ctaText: "Book Auto Delivery",
      targetService: ServiceType.AUTO_DELIVERY,
    },
  ];

  for (const p of promoBanners) {
    await prisma.promoBanner.upsert({
      where: { id: p.id },
      update: p,
      create: p,
    });
  }

  // Remove legacy Express Delivery catalog items cleanly
  await prisma.promoBanner.deleteMany({
    where: { targetService: ServiceType.EXPRESS_DELIVERY },
  });
  await prisma.pricingRule.deleteMany({
    where: { serviceType: ServiceType.EXPRESS_DELIVERY },
  });
  await prisma.service.deleteMany({
    where: { type: ServiceType.EXPRESS_DELIVERY },
  });

  // 4. Offer Coupons
  const coupons = [
    {
      id: "cpn_2",
      code: "BKSJSR",
      title: "Zero Convenience Fee",
      description: "Valid on all Bike & Auto parcel orders across the city.",
      discountAmount: 0,
      minOrderAmount: 0,
      maxUsesPerUser: 10,
      validUntil: "Valid all month",
      isActive: true,
    },
    {
      id: "cpn_4",
      code: "AUTOBIZ",
      title: "Shopkeepers Auto Pass",
      description: "Fast pickup priority for Jugsalai & Sakchi market shipments.",
      discountAmount: 40,
      minOrderAmount: 120,
      maxUsesPerUser: 5,
      validUntil: "Limited period",
      isActive: true,
    },
  ];

  for (const c of coupons) {
    await prisma.coupon.upsert({
      where: { id: c.id },
      update: c,
      create: c,
    });
  }

  await prisma.coupon.updateMany({
    where: { code: "BKS50" },
    data: { isActive: false },
  });

  // 5. Default Customer & Wallet
  const demoUser = await prisma.user.upsert({
    where: { phone: "+91 98351 42810" },
    update: {},
    create: {
      customerCode: "CUST-JSR-101",
      name: "Rohit Sharma",
      phone: "+91 98351 42810",
      email: "rohit.sharma@jamshedpur.in",
      homeCity: "Jamshedpur, Jharkhand",
      defaultArea: "Bistupur",
      memberSince: "Nov 2026",
    },
  });

  const existingWallet = await prisma.wallet.findUnique({ where: { userId: demoUser.id } });
  if (!existingWallet) {
    await prisma.wallet.create({
      data: {
        userId: demoUser.id,
        balance: 250,
        transactions: {
          create: {
            type: WalletTxnType.CASHBACK,
            amount: 250,
            balanceAfter: 250,
            description: "Welcome BKS Wallet balance",
          },
        },
      },
    });
  }

  // 6. Jamshedpur City Hubs & Saved Locations
  const hubs = [
    {
      id: "loc_bistupur",
      label: "Current Location",
      areaName: "Bistupur",
      fullAddress: "Main Road, Near Regal Square, Bistupur, Jamshedpur",
      landmark: "Opposite Regal Maidan",
      mapX: 0.38,
      mapY: 0.56,
      lat: 22.7925,
      lng: 86.1842,
      isCurrentLocation: true,
      isCityHub: true,
    },
    {
      id: "loc_sakchi",
      label: "Work",
      areaName: "Sakchi",
      fullAddress: "SNP Area, Sakchi Golchakkar, Jamshedpur",
      landmark: "Near Sakchi Market Gate",
      mapX: 0.55,
      mapY: 0.48,
      lat: 22.8046,
      lng: 86.2029,
      isCurrentLocation: false,
      isCityHub: true,
    },
    {
      id: "loc_sonari",
      label: "Home",
      areaName: "Sonari",
      fullAddress: "Airport Road, Khutadih, Sonari, Jamshedpur",
      landmark: "Near Sonari Aerodrome",
      mapX: 0.22,
      mapY: 0.36,
      lat: 22.8135,
      lng: 86.1679,
      isCurrentLocation: false,
      isCityHub: true,
    },
    {
      id: "loc_kadma",
      label: "Saved",
      areaName: "Kadma",
      fullAddress: "Uliyan Main Road, Near Bhatia Park, Kadma, Jamshedpur",
      landmark: "Bhatia Park Chowk",
      mapX: 0.26,
      mapY: 0.52,
      lat: 22.7962,
      lng: 86.1604,
      isCurrentLocation: false,
      isCityHub: true,
    },
    {
      id: "loc_telco",
      label: "Warehouse",
      areaName: "Telco Colony",
      fullAddress: "Kharangajhar Market, Telco Colony, Jamshedpur",
      landmark: "Near Tata Motors Main Gate",
      mapX: 0.8,
      mapY: 0.58,
      lat: 22.7689,
      lng: 86.2454,
      isCurrentLocation: false,
      isCityHub: true,
    },
    {
      id: "loc_adityapur",
      label: "Industrial",
      areaName: "Adityapur",
      fullAddress: "RIT More, Adityapur Industrial Area, Jamshedpur",
      landmark: "Near NIT Jamshedpur Road",
      mapX: 0.14,
      mapY: 0.72,
      lat: 22.7858,
      lng: 86.1436,
      isCurrentLocation: false,
      isCityHub: true,
    },
    {
      id: "loc_mango",
      label: "Saved",
      areaName: "Mango",
      fullAddress: "Dimna Road, Near Sankosai Chowk, Mango, Jamshedpur",
      landmark: "Dimna Lake Road",
      mapX: 0.62,
      mapY: 0.24,
      lat: 22.8331,
      lng: 86.2165,
      isCurrentLocation: false,
      isCityHub: true,
    },
    {
      id: "loc_jugsalai",
      label: "Saved",
      areaName: "Jugsalai",
      fullAddress: "Station Road, Near Goushala Chowk, Jugsalai, Jamshedpur",
      landmark: "Near Tatanagar Railway Crossing",
      mapX: 0.36,
      mapY: 0.76,
      lat: 22.7712,
      lng: 86.1783,
      isCurrentLocation: false,
      isCityHub: true,
    },
    {
      id: "loc_golmuri",
      label: "Saved",
      areaName: "Golmuri",
      fullAddress: "Circus Maidan Road, Golmuri, Jamshedpur",
      landmark: "Near Golmuri Police Line",
      mapX: 0.68,
      mapY: 0.5,
      lat: 22.7995,
      lng: 86.2244,
      isCurrentLocation: false,
      isCityHub: true,
    },
  ];

  for (const h of hubs) {
    await prisma.address.upsert({
      where: { id: h.id },
      update: h,
      create: { ...h, userId: demoUser.id },
    });
  }

  // 7. Riders (including Rider App default demo rider Krishna Gupta BKS12345)
  const rahul = await prisma.rider.upsert({
    where: { phone: "+91 91234 55120" },
    update: {
      riderCode: "BKS10001",
      vehiclePlate: "JH05 DQ 4821",
      vehicleModel: "Hero Splendor+",
      kycStatus: "VERIFIED",
      isVerified: true,
      isOnline: true,
    },
    create: {
      riderCode: "BKS10001",
      name: "Rahul Kumar",
      phone: "+91 91234 55120",
      vehicleInfo: "JH05 DQ 4821 • Hero Splendor+",
      vehiclePlate: "JH05 DQ 4821",
      vehicleModel: "Hero Splendor+",
      serviceType: ServiceType.BIKE_DELIVERY,
      dlNumber: "JH05 2021 0010001",
      rcNumber: "JH05RC100001",
      kycStatus: "VERIFIED",
      isVerified: true,
      isAvailable: true,
      isOnline: true,
      currentLat: 22.8012,
      currentLng: 86.1755,
      rating: 4.9,
    },
  });

  const santosh = await prisma.rider.upsert({
    where: { phone: "+91 94311 88920" },
    update: {
      riderCode: "BKS10002",
      vehiclePlate: "JH05 AB 7742",
      vehicleModel: "Piaggio Ape Cargo",
      kycStatus: "VERIFIED",
      isVerified: true,
      isOnline: true,
    },
    create: {
      riderCode: "BKS10002",
      name: "Santosh Yadav",
      phone: "+91 94311 88920",
      vehicleInfo: "JH05 AB 7742 • Piaggio Ape Cargo",
      vehiclePlate: "JH05 AB 7742",
      vehicleModel: "Piaggio Ape Cargo",
      serviceType: ServiceType.AUTO_DELIVERY,
      dlNumber: "JH05 2020 0010002",
      rcNumber: "JH05RC100002",
      kycStatus: "VERIFIED",
      isVerified: true,
      isAvailable: true,
      isOnline: true,
      currentLat: 22.7795,
      currentLng: 86.165,
      rating: 4.8,
    },
  });

  await prisma.rider.upsert({
    where: { phone: "+91 90975 43210" },
    update: {
      riderCode: "BKS12345",
      kycStatus: "VERIFIED",
      isVerified: true,
      isOnline: true,
    },
    create: {
      riderCode: "BKS12345",
      name: "Krishna Gupta",
      phone: "+91 90975 43210",
      email: "krishna.bksrider@gmail.com",
      vehicleInfo: "JH05 DQ 4821 • Hero Splendor Plus",
      vehiclePlate: "JH05 DQ 4821",
      vehicleModel: "Hero Splendor Plus",
      serviceType: ServiceType.BIKE_DELIVERY,
      dlNumber: "JH05 2022 0014821",
      rcNumber: "JH05RC998812",
      aadhaarLast4: "4821",
      bankAccountMasked: "HDFC •••• 4592",
      bankIfsc: "HDFC0001824",
      kycStatus: "VERIFIED",
      isVerified: true,
      isAvailable: true,
      isOnline: true,
      currentLat: 22.8046,
      currentLng: 86.2029,
      walletBalance: 842,
      cashInHand: 240,
      totalTrips: 12,
      rating: 4.8,
    },
  });

  const expressOrderCount = await prisma.order.count({
    where: { serviceType: ServiceType.EXPRESS_DELIVERY },
  });
  if (expressOrderCount === 0) {
    await prisma.rider.deleteMany({
      where: { serviceType: ServiceType.EXPRESS_DELIVERY },
    });
  }

  // 8. Sample Orders + Payments + Messages
  const activeOrder = await prisma.order.upsert({
    where: { orderCode: "BKS24109" },
    update: {},
    create: {
      orderCode: "BKS24109",
      userId: demoUser.id,
      riderId: rahul.id,
      serviceType: ServiceType.BIKE_DELIVERY,
      serviceTitle: "Bike Delivery",
      pickupArea: "Sonari, Jamshedpur",
      pickupFullAddress: "Airport Road, Khutadih, Sonari, Jamshedpur",
      dropArea: "Bistupur, Jamshedpur",
      dropFullAddress: "Regal Square, Main Road, Bistupur, Jamshedpur",
      parcelSummary: "Electronics Box (2.5 kg)",
      weightKg: 2.5,
      distanceKm: 6.0,
      ratePerKm: 14,
      discountAmount: 0,
      fareAmount: 84,
      paymentMethod: PaymentMethod.UPI,
      paymentStatus: PaymentStatus.PAID,
      status: OrderStatus.IN_TRANSIT,
      etaLabel: "8 mins away",
      statusLogs: {
        create: [
          { status: OrderStatus.BOOKING_CONFIRMED, note: "Order placed from Sonari" },
          { status: OrderStatus.RIDER_ASSIGNED, note: "Rahul Kumar assigned" },
          { status: OrderStatus.PARCEL_PICKED_UP, note: "Parcel picked up at Sonari" },
          { status: OrderStatus.IN_TRANSIT, note: "En route to Bistupur" },
        ],
      },
      payments: {
        create: {
          paymentMethod: PaymentMethod.UPI,
          status: PaymentStatus.PAID,
          amount: 84,
          gatewayName: "UPI",
          gatewayTxnId: "TXN_BKS24109_INIT",
          paidAt: new Date(),
        },
      },
      messages: {
        create: [
          {
            senderRole: SenderRole.RIDER,
            message: "Parcel picked up safely from Sonari. Reaching Bistupur in 8 mins.",
            isRead: false,
          },
        ],
      },
    },
  });

  await prisma.order.upsert({
    where: { orderCode: "BKS24041" },
    update: {},
    create: {
      orderCode: "BKS24041",
      userId: demoUser.id,
      riderId: santosh.id,
      serviceType: ServiceType.AUTO_DELIVERY,
      serviceTitle: "Auto Delivery",
      pickupArea: "Jugsalai, Jamshedpur",
      pickupFullAddress: "Station Road, Jugsalai, Jamshedpur",
      dropArea: "Adityapur, Jamshedpur",
      dropFullAddress: "RIT More, Adityapur Industrial Area, Jamshedpur",
      parcelSummary: "Hardware Cartons (45 kg)",
      weightKg: 45.0,
      distanceKm: 7.5,
      ratePerKm: 32,
      discountAmount: 0,
      fareAmount: 320,
      paymentMethod: PaymentMethod.CASH,
      paymentStatus: PaymentStatus.PAID,
      status: OrderStatus.DELIVERED,
      etaLabel: "Completed",
      customerRating: 5,
      customerReview: "On-time safe delivery!",
      payments: {
        create: {
          paymentMethod: PaymentMethod.CASH,
          status: PaymentStatus.PAID,
          amount: 320,
          gatewayTxnId: "TXN_BKS24041_CASH",
          paidAt: new Date(),
        },
      },
    },
  });

  // 9. Notifications
  const notifCount = await prisma.notification.count({
    where: { userId: demoUser.id },
  });
  if (notifCount === 0 && activeOrder) {
    await prisma.notification.createMany({
      data: [
        {
          userId: demoUser.id,
          title: "Rider In Transit — #BKS24109",
          message: "Rahul Kumar is 4 mins away from Bistupur Regal Square.",
          isUnread: true,
        },
        {
          userId: demoUser.id,
          title: "Welcome to BKS Delivery",
          message: "Book Bike or Auto delivery in seconds and settle your bill in the Rider App.",
          isUnread: true,
        },
        {
          userId: demoUser.id,
          title: "Upcoming Services in Jamshedpur",
          message: "Mini Truck, Grocery, Food & Business Delivery launching soon!",
          isUnread: false,
        },
      ],
    });
  }

  console.log("Complete BKS production database seed finished.");
}

main()
  .catch((err) => {
    console.error("Seed error:", err);
    process.exit(1);
  })
  .finally(async () => {
    await prisma.$disconnect();
  });
