package com.example.bks.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bks.data.BksCustomerViewModel
import com.example.bks.models.BookingConfirmationDraft
import com.example.bks.models.LocationPickerTarget
import com.example.bks.models.ServiceType
import com.example.bks.ui.components.CustomerBottomTab
import com.example.bks.ui.screens.auth.LoginScreen
import com.example.bks.ui.screens.auth.OtpVerificationScreen
import com.example.bks.ui.screens.auth.ProfileSetupScreen
import com.example.bks.ui.screens.booking.AutoBookingScreen
import com.example.bks.ui.screens.booking.BikeBookingScreen
import com.example.bks.ui.screens.booking.BookingConfirmationScreen
import com.example.bks.ui.screens.booking.BookingEntryPlaceholderScreen
import com.example.bks.ui.screens.booking.ExpressBookingScreen
import com.example.bks.ui.screens.booking.OrderConfirmedScreen
import com.example.bks.ui.screens.home.AllServicesScreen
import com.example.bks.ui.screens.home.HomeScreen
import com.example.bks.ui.screens.home.LocationSelectionScreen
import com.example.bks.ui.screens.home.OrderDetailsScreen
import com.example.bks.ui.screens.home.OrdersScreen
import com.example.bks.ui.screens.onboarding.OnboardingScreen
import com.example.bks.ui.screens.profile.ProfileScreen
import com.example.bks.ui.screens.splash.SplashScreen
import com.example.bks.ui.screens.tracking.DeliveryCompletedScreen
import com.example.bks.ui.screens.tracking.LiveTrackingScreen

@Composable
fun CustomerNavGraph(
    viewModel: BksCustomerViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val navController = rememberNavController()

    fun navigateToBottomTab(tab: CustomerBottomTab) {
        when (tab) {
            CustomerBottomTab.HOME -> {
                navController.navigate(CustomerRoutes.HOME) {
                    popUpTo(CustomerRoutes.HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            CustomerBottomTab.ORDERS -> {
                navController.navigate(CustomerRoutes.ORDERS) {
                    popUpTo(CustomerRoutes.HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            CustomerBottomTab.BOOK -> {
                navController.navigate(CustomerRoutes.bookingEntry(ServiceType.BIKE_DELIVERY))
            }

            CustomerBottomTab.TRACK -> {
                val trackOrder = uiState.orders.firstOrNull { it.status.isOngoing }
                    ?: uiState.orders.firstOrNull()
                if (trackOrder != null) {
                    navController.navigate(CustomerRoutes.tracking(trackOrder.orderId))
                } else {
                    navController.navigate(CustomerRoutes.ORDERS) {
                        popUpTo(CustomerRoutes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }

            CustomerBottomTab.PROFILE -> {
                navController.navigate(CustomerRoutes.PROFILE) {
                    popUpTo(CustomerRoutes.HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = CustomerRoutes.SPLASH,
        enterTransition = { fadeIn(animationSpec = tween(220)) },
        exitTransition = { fadeOut(animationSpec = tween(180)) },
        popEnterTransition = { fadeIn(animationSpec = tween(220)) },
        popExitTransition = { fadeOut(animationSpec = tween(180)) }
    ) {
        composable(CustomerRoutes.SPLASH) {
            SplashScreen(
                onSplashFinished = {
                    val destination = if (uiState.isLoggedIn) {
                        CustomerRoutes.HOME
                    } else {
                        CustomerRoutes.LOGIN
                    }
                    navController.navigate(destination) {
                        popUpTo(CustomerRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(CustomerRoutes.ONBOARDING) {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(CustomerRoutes.LOGIN) {
                        popUpTo(CustomerRoutes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(CustomerRoutes.LOGIN) {
            LoginScreen(
                identifierInput = uiState.loginIdentifierInput,
                passwordInput = uiState.loginPasswordInput,
                emailInput = uiState.emailInput,
                onIdentifierChange = viewModel::updateLoginIdentifier,
                onPasswordChange = viewModel::updateLoginPassword,
                onEmailChange = viewModel::updateEmailInput,
                onClearError = viewModel::clearApiError,
                isLoading = uiState.isBusy,
                errorMessage = uiState.apiErrorMessage,
                onPasswordLogin = {
                    viewModel.loginWithPassword {
                        navController.navigate(CustomerRoutes.HOME) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                onSendOtp = { isPasswordReset ->
                    viewModel.sendOtp(isPasswordReset = isPasswordReset) {
                        navController.navigate(CustomerRoutes.OTP)
                    }
                }
            )
        }

        composable(CustomerRoutes.OTP) {
            OtpVerificationScreen(
                emailAddress = uiState.emailInput,
                otpInput = uiState.otpInput,
                onOtpChange = viewModel::updateOtpInput,
                isLoading = uiState.isBusy,
                errorMessage = uiState.apiErrorMessage,
                isEmailSentToInbox = uiState.isEmailSentToInbox,
                devOtpHint = uiState.devOtpHint,
                onResendOtp = { viewModel.sendOtp(isPasswordReset = uiState.isOtpPasswordReset) {} },
                onBackClick = {
                    viewModel.clearApiError()
                    navController.popBackStack()
                },
                onVerifySuccess = {
                    viewModel.verifyOtpAndLogin { needsProfileSetup ->
                        if (needsProfileSetup) {
                            navController.navigate(CustomerRoutes.PROFILE_SETUP) {
                                popUpTo(CustomerRoutes.LOGIN) { inclusive = true }
                            }
                        } else {
                            navController.navigate(CustomerRoutes.HOME) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                }
            )
        }

        composable(CustomerRoutes.PROFILE_SETUP) {
            ProfileSetupScreen(
                initialName = uiState.customer.name,
                initialPhone = uiState.customer.phone,
                initialEmail = uiState.customer.email.ifBlank { uiState.emailInput },
                initialArea = uiState.customer.defaultArea,
                isLoading = uiState.isBusy,
                errorMessage = uiState.apiErrorMessage,
                onCompleteSetup = { name, phone, email, password, area ->
                    viewModel.saveProfileSetup(name, phone, email, password, area) {
                        navController.navigate(CustomerRoutes.locationPicker(fromHome = false)) {
                            popUpTo(CustomerRoutes.PROFILE_SETUP) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(
            route = CustomerRoutes.LOCATION_PICKER,
            arguments = listOf(
                navArgument("fromHome") { type = NavType.BoolType },
                navArgument("target") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val fromHome = backStackEntry.arguments?.getBoolean("fromHome") ?: false
            val targetName = backStackEntry.arguments?.getString("target")
            val target = LocationPickerTarget.entries.find { it.name == targetName }
                ?: LocationPickerTarget.CURRENT

            val currentSelected = when (target) {
                LocationPickerTarget.CURRENT -> uiState.selectedCurrentLocation
                LocationPickerTarget.PICKUP -> uiState.pickupAddress
                LocationPickerTarget.DROP -> uiState.dropAddress
            }

            LocationSelectionScreen(
                title = target.screenTitle,
                searchQuery = uiState.locationSearchQuery,
                locations = uiState.filteredLocations,
                selectedLocation = currentSelected,
                showBackButton = fromHome,
                remotePlaces = uiState.remotePlaceResults,
                isSearchingPlaces = uiState.isSearchingPlaces,
                isDetectingGps = uiState.isDetectingGps,
                onDetectGpsLocation = {
                    viewModel.detectLiveGpsLocation(target)
                },
                onSelectRemotePlace = { place ->
                    viewModel.selectRemoteSearchPlace(place, target)
                },
                onSearchQueryChange = viewModel::updateLocationSearchQuery,
                onSelectLocation = { chosen ->
                    when (target) {
                        LocationPickerTarget.CURRENT -> viewModel.selectCurrentLocation(chosen)
                        LocationPickerTarget.PICKUP -> viewModel.selectBookingPickup(chosen)
                        LocationPickerTarget.DROP -> viewModel.selectBookingDrop(chosen)
                    }
                },
                onAddCustomAddress = viewModel::addCustomAddress,
                onConfirmLocation = {
                    if (fromHome) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(CustomerRoutes.HOME) {
                            popUpTo(CustomerRoutes.LOCATION_PICKER) {
                                inclusive = true
                            }
                        }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(CustomerRoutes.HOME) {
            HomeScreen(
                uiState = uiState,
                onHeaderLocationClick = {
                    navController.navigate(
                        CustomerRoutes.locationPicker(
                            fromHome = true,
                            target = LocationPickerTarget.CURRENT
                        )
                    )
                },
                onPickupLocationClick = {
                    navController.navigate(
                        CustomerRoutes.locationPicker(
                            fromHome = true,
                            target = LocationPickerTarget.PICKUP
                        )
                    )
                },
                onDropLocationClick = {
                    navController.navigate(
                        CustomerRoutes.locationPicker(
                            fromHome = true,
                            target = LocationPickerTarget.DROP
                        )
                    )
                },
                onDetectCurrentPickup = {
                    viewModel.detectLiveGpsLocation(LocationPickerTarget.PICKUP)
                    viewModel.detectCurrentLocationForPickup().shortCityDisplay
                },
                onSwapBookingLocations = viewModel::swapBookingLocations,
                onBookDeliveryClick = {
                    navController.navigate(CustomerRoutes.bookingEntry(ServiceType.BIKE_DELIVERY))
                },
                onServiceSelected = { serviceType ->
                    navController.navigate(CustomerRoutes.bookingEntry(serviceType))
                },
                onViewAllServices = {
                    navController.navigate(CustomerRoutes.ALL_SERVICES)
                },
                onOrderClick = { orderId ->
                    navController.navigate(CustomerRoutes.orderDetails(orderId))
                },
                onTrackOrderClick = { orderId ->
                    navController.navigate(CustomerRoutes.tracking(orderId))
                },
                onViewAllOrders = {
                    navigateToBottomTab(CustomerBottomTab.ORDERS)
                },
                onMarkNotificationsRead = viewModel::markAllNotificationsRead,
                onBottomTabSelected = ::navigateToBottomTab
            )
        }

        composable(CustomerRoutes.ALL_SERVICES) {
            AllServicesScreen(
                services = uiState.services,
                onBackClick = { navController.popBackStack() },
                onServiceSelected = { serviceType ->
                    navController.navigate(CustomerRoutes.bookingEntry(serviceType))
                }
            )
        }

        composable(CustomerRoutes.ORDERS) {
            OrdersScreen(
                uiState = uiState,
                onFilterSelected = viewModel::selectOrderFilter,
                onOrderClick = { orderId ->
                    navController.navigate(CustomerRoutes.orderDetails(orderId))
                },
                onTrackOrderClick = { orderId ->
                    navController.navigate(CustomerRoutes.tracking(orderId))
                },
                onReorderClick = { serviceType ->
                    navController.navigate(CustomerRoutes.bookingEntry(serviceType))
                },
                onBottomTabSelected = ::navigateToBottomTab
            )
        }

        composable(
            route = CustomerRoutes.ORDER_DETAILS,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            val order = uiState.orders.find { it.orderId == orderId }
            OrderDetailsScreen(
                order = order,
                onBackClick = { navController.popBackStack() },
                onTrackOrder = { id ->
                    navController.navigate(CustomerRoutes.tracking(id))
                },
                onReorder = { serviceType ->
                    navController.navigate(CustomerRoutes.bookingEntry(serviceType))
                },
                onCancelOrder = { id, reason ->
                    viewModel.cancelOrder(id, reason)
                }
            )
        }

        composable(CustomerRoutes.PROFILE) {
            ProfileScreen(
                uiState = uiState,
                onUpdateProfile = viewModel::updateProfileDetails,
                onOpenAddresses = {
                    navController.navigate(CustomerRoutes.locationPicker(fromHome = true))
                },
                onOpenOrders = {
                    navigateToBottomTab(CustomerBottomTab.ORDERS)
                },
                onTogglePushNotifications = viewModel::togglePushNotifications,
                onSelectThemeMode = viewModel::setThemeMode,
                onSubmitSupportTicket = viewModel::submitSupportTicket,
                onLogout = {
                    viewModel.logout()
                    navController.navigate(CustomerRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBottomTabSelected = ::navigateToBottomTab
            )
        }

        composable(
            route = CustomerRoutes.BOOKING_ENTRY,
            arguments = listOf(navArgument("serviceType") { type = NavType.StringType })
        ) { backStackEntry ->
            val serviceName = backStackEntry.arguments?.getString("serviceType")
            val serviceType = ServiceType.entries.find { it.name == serviceName }
                ?: ServiceType.BIKE_DELIVERY
            val service = uiState.services.firstOrNull { it.type == serviceType }
                ?: uiState.services.first()

            val goToConfirmation: (BookingConfirmationDraft) -> Unit = { draft ->
                viewModel.prepareBookingConfirmation(draft)
                navController.navigate(CustomerRoutes.BOOKING_CONFIRMATION)
            }

            when (serviceType) {
                ServiceType.BIKE_DELIVERY -> BikeBookingScreen(
                    uiState = uiState,
                    onBackClick = { navController.popBackStack() },
                    onProceedToConfirmation = goToConfirmation
                )

                ServiceType.AUTO_DELIVERY -> AutoBookingScreen(
                    uiState = uiState,
                    onBackClick = { navController.popBackStack() },
                    onProceedToConfirmation = goToConfirmation
                )

                ServiceType.EXPRESS_DELIVERY -> ExpressBookingScreen(
                    uiState = uiState,
                    onBackClick = { navController.popBackStack() },
                    onProceedToConfirmation = goToConfirmation
                )

                else -> BookingEntryPlaceholderScreen(
                    service = service,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(CustomerRoutes.BOOKING_CONFIRMATION) {
            BookingConfirmationScreen(
                draft = uiState.pendingConfirmation,
                walletBalance = uiState.walletBalance,
                onToggleWalletBonus = viewModel::toggleWalletBonusOnPendingDraft,
                availableCoupons = uiState.offers,
                couponStatusMessage = uiState.couponStatusMessage,
                couponIsError = uiState.couponIsError,
                onApplyCoupon = viewModel::applyCouponToPendingDraft,
                onRemoveCoupon = viewModel::removeCouponFromPendingDraft,
                isSubmitting = uiState.isBusy,
                errorMessage = uiState.apiErrorMessage,
                onBackClick = {
                    viewModel.clearApiError()
                    navController.popBackStack()
                },
                onConfirmBooking = {
                    viewModel.confirmPendingBooking {
                        navController.navigate(CustomerRoutes.ORDER_CONFIRMED) {
                            popUpTo(CustomerRoutes.BOOKING_CONFIRMATION) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(CustomerRoutes.ORDER_CONFIRMED) {
            OrderConfirmedScreen(
                order = uiState.lastConfirmedOrder,
                onTrackOrderClick = { orderId ->
                    navController.navigate(CustomerRoutes.tracking(orderId)) {
                        popUpTo(CustomerRoutes.HOME) { inclusive = false }
                    }
                },
                onBackToHomeClick = {
                    navController.popBackStack(CustomerRoutes.HOME, inclusive = false)
                }
            )
        }

        composable(
            route = CustomerRoutes.TRACKING,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            val liveOrder = uiState.orders.find { it.orderId == orderId }
            val chatMessages = uiState.orderMessagesByCode[orderId].orEmpty()
            LiveTrackingScreen(
                order = liveOrder,
                savedAddresses = uiState.savedAddresses,
                chatMessages = chatMessages,
                onRefreshOrder = { viewModel.refreshOrderTracking(orderId) },
                onSendMessage = { msg -> viewModel.sendOrderChatMessage(orderId, msg) },
                onUpdateStatus = viewModel::updateOrderTrackingStatus,
                onCancelOrder = { id, reason ->
                    viewModel.cancelOrder(id, reason)
                },
                onProceedToRating = { id ->
                    navController.navigate(CustomerRoutes.deliveryCompleted(id))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = CustomerRoutes.DELIVERY_COMPLETED,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            val completedOrder = uiState.orders.find { it.orderId == orderId }
            DeliveryCompletedScreen(
                order = completedOrder,
                onSubmitRating = { id, stars, review ->
                    viewModel.submitDeliveryRating(id, stars, review)
                    navController.popBackStack(CustomerRoutes.HOME, inclusive = false)
                },
                onDoneWithoutRating = {
                    navController.popBackStack(CustomerRoutes.HOME, inclusive = false)
                }
            )
        }
    }
}
