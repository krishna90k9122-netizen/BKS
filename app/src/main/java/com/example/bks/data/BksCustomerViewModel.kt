package com.example.bks.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bks.location.BksGeoService
import com.example.bks.location.BksGpsHelper
import com.example.bks.models.BksAddress
import com.example.bks.models.BksNotification
import com.example.bks.models.BookingConfirmationDraft
import com.example.bks.models.CustomerProfile
import com.example.bks.models.DeliveryService
import com.example.bks.models.LocationPickerTarget
import com.example.bks.models.MockOrder
import com.example.bks.models.OfferCoupon
import com.example.bks.models.OrderChatMessage
import com.example.bks.models.OrderHistoryFilter
import com.example.bks.models.OrderStatus
import com.example.bks.models.ParcelCategory
import com.example.bks.models.PaymentMethod
import com.example.bks.models.PromoBanner
import com.example.bks.models.ServiceType
import com.example.bks.models.SupportTicketItem
import com.example.bks.models.WalletTransactionItem
import com.example.bks.network.AddLocationRequest
import com.example.bks.network.BksNetworkClient
import com.example.bks.network.CreateOrderRequest
import com.example.bks.network.CreateSupportTicketRequest
import com.example.bks.network.EstimateOrderRequest
import com.example.bks.network.FcmTokenRequest
import com.example.bks.network.LoginPasswordRequest
import com.example.bks.network.ProfileSetupRequest
import com.example.bks.network.SendOrderMessageRequest
import com.example.bks.network.SendOtpRequest
import com.example.bks.network.SessionPreferences
import com.example.bks.network.SubmitRatingRequest
import com.example.bks.network.TopUpWalletRequest
import com.example.bks.network.UpdateOrderStatusRequest
import com.example.bks.network.UpdateProfileRequest
import com.example.bks.network.VerifyOtpRequest
import com.example.bks.network.toDomain
import com.example.bks.ui.theme.BksThemeMode
import com.example.bks.ui.theme.ThemePreferences
import com.example.bks.utils.InputValidation
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

data class CustomerUiState(
    val isLoggedIn: Boolean = false,
    val isBusy: Boolean = false,
    val apiErrorMessage: String? = null,
    val devOtpHint: String? = null,
    val walletBalance: Int = 0,
    val walletTransactions: List<WalletTransactionItem> = emptyList(),
    val supportTickets: List<SupportTicketItem> = emptyList(),
    val orderMessagesByCode: Map<String, List<OrderChatMessage>> = emptyMap(),
    val couponStatusMessage: String? = null,
    val couponIsError: Boolean = false,
    val remotePlaceResults: List<BksAddress> = emptyList(),
    val isSearchingPlaces: Boolean = false,
    val isDetectingGps: Boolean = false,
    val loginIdentifierInput: String = "",
    val loginPasswordInput: String = "",
    val emailInput: String = "",
    val isEmailSentToInbox: Boolean = false,
    val isOtpPasswordReset: Boolean = false,
    val phoneInput: String = "",
    val otpInput: String = "",
    val customer: CustomerProfile = MockBksRepository.defaultCustomer,
    val savedAddresses: List<BksAddress> = MockBksRepository.jamshedpurLocations,
    val selectedCurrentLocation: BksAddress = MockBksRepository.jamshedpurLocations.first(),
    val pickupAddress: BksAddress = MockBksRepository.jamshedpurLocations[0],
    val dropAddress: BksAddress = MockBksRepository.jamshedpurLocations[1],
    val locationSearchQuery: String = "",
    val services: List<DeliveryService> = MockBksRepository.services,
    val promoBanners: List<PromoBanner> = MockBksRepository.promoBanners,
    val offers: List<OfferCoupon> = MockBksRepository.offerCoupons,
    val notifications: List<BksNotification> = MockBksRepository.initialNotifications,
    val orders: List<MockOrder> = MockBksRepository.initialOrders,
    val selectedOrderFilter: OrderHistoryFilter = OrderHistoryFilter.ALL,
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.UPI,
    val pushNotificationsEnabled: Boolean = true,
    val themeMode: BksThemeMode = BksThemeMode.LIGHT,
    val hasSelectedPickupOnHome: Boolean = false,
    val hasSelectedDropOnHome: Boolean = false,
    val quickParcelCategory: ParcelCategory = ParcelCategory.DOCUMENTS,
    val quickParcelWeightKg: Int = 5,
    val pendingConfirmation: BookingConfirmationDraft? = null,
    val lastConfirmedOrder: MockOrder? = null
) {
    val unreadNotificationCount: Int
        get() = notifications.count { it.isUnread }

    val filteredLocations: List<BksAddress>
        get() {
            val query = locationSearchQuery.trim()
            if (query.isEmpty()) return savedAddresses
            return savedAddresses.filter {
                it.areaName.contains(query, ignoreCase = true) ||
                    it.fullAddress.contains(query, ignoreCase = true) ||
                    it.label.contains(query, ignoreCase = true)
            }
        }

    val filteredOrders: List<MockOrder>
        get() = when (selectedOrderFilter) {
            OrderHistoryFilter.ALL -> orders
            OrderHistoryFilter.ONGOING -> orders.filter { it.status.isOngoing }
            OrderHistoryFilter.COMPLETED -> orders.filter { !it.status.isOngoing && it.status.name == "DELIVERED" }
            OrderHistoryFilter.CANCELLED -> orders.filter { it.status.name == "CANCELLED" }
        }
}

class BksCustomerViewModel(application: Application) : AndroidViewModel(application) {

    private val api
        get() = BksNetworkClient.getApi(getApplication())

    private var placeSearchJob: Job? = null

    private val _uiState = MutableStateFlow(
        CustomerUiState(
            isLoggedIn = SessionPreferences.getToken(application) != null,
            themeMode = ThemePreferences.getThemeMode(application)
        )
    )
    val uiState: StateFlow<CustomerUiState> = _uiState.asStateFlow()

    init {
        refreshHomeFromBackend()
    }

    fun clearApiError() {
        _uiState.update { it.copy(apiErrorMessage = null) }
    }

    fun refreshHomeFromBackend() {
        viewModelScope.launch {
            try {
                val bootstrap = try {
                    api.getHomeBootstrap()
                } catch (_: IOException) {
                    delay(2500)
                    api.getHomeBootstrap()
                }
                val mappedServices = bootstrap.services.map { it.toDomain() }
                val mappedBanners = bootstrap.promoBanners.map { it.toDomain() }
                val mappedOffers = bootstrap.offers.map { it.toDomain() }
                val mappedAddresses = bootstrap.savedAddresses.map { it.toDomain() }

                val hasToken = SessionPreferences.getToken(getApplication()) != null
                if (hasToken && bootstrap.customer == null) {
                    SessionPreferences.clearToken(getApplication())
                }
                val validSession = hasToken && bootstrap.customer != null
                val fullOrders = if (validSession) {
                    runCatching { api.getOrders("ALL").orders.map { it.toDomain() } }
                        .getOrElse { bootstrap.recentOrders.map { it.toDomain() } }
                } else {
                    emptyList()
                }

                val walletResp = if (hasToken && bootstrap.customer != null) {
                    runCatching { api.getWallet().wallet }.getOrNull()
                } else {
                    null
                }

                val supportTickets = if (hasToken && bootstrap.customer != null) {
                    runCatching { api.getSupportTickets().tickets.map { it.toDomain() } }
                        .getOrElse { _uiState.value.supportTickets }
                } else {
                    emptyList()
                }

                _uiState.update { state ->
                    val currentAddresses = mappedAddresses.ifEmpty { state.savedAddresses }
                    val matchedDefaultArea = bootstrap.customer?.defaultArea
                    val preferredCurrent = currentAddresses.find {
                        matchedDefaultArea != null && it.areaName.equals(matchedDefaultArea, ignoreCase = true)
                    } ?: currentAddresses.firstOrNull { it.isCurrentLocation } ?: state.selectedCurrentLocation

                    state.copy(
                        isLoggedIn = hasToken && bootstrap.customer != null,
                        customer = bootstrap.customer?.toDomain() ?: state.customer,
                        pushNotificationsEnabled = bootstrap.customer?.pushNotificationsEnabled
                            ?: state.pushNotificationsEnabled,
                        walletBalance = walletResp?.balance ?: state.walletBalance,
                        walletTransactions = walletResp?.transactions?.map { it.toDomain() }
                            ?: state.walletTransactions,
                        supportTickets = supportTickets,
                        services = mappedServices.ifEmpty { state.services },
                        promoBanners = mappedBanners.ifEmpty { state.promoBanners },
                        offers = mappedOffers.ifEmpty { state.offers },
                        savedAddresses = currentAddresses,
                        selectedCurrentLocation = preferredCurrent,
                        pickupAddress = if (state.hasSelectedPickupOnHome) state.pickupAddress else preferredCurrent,
                        dropAddress = if (state.hasSelectedDropOnHome) {
                            state.dropAddress
                        } else {
                            currentAddresses.getOrNull(1) ?: state.dropAddress
                        },
                        orders = if (hasToken && bootstrap.customer != null) fullOrders else state.orders,
                        notifications = if (hasToken && bootstrap.customer != null) {
                            bootstrap.notifications.map { it.toDomain() }
                        } else {
                            state.notifications
                        }
                    )
                }
            } catch (_: Exception) {
                // Keep cached/fallback UI state if backend is offline
            }
        }
    }

    fun setThemeMode(mode: BksThemeMode) {
        ThemePreferences.saveThemeMode(getApplication(), mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun toggleLightDarkQuick(isCurrentlyDark: Boolean) {
        val next = if (isCurrentlyDark) BksThemeMode.LIGHT else BksThemeMode.DARK
        setThemeMode(next)
    }

    fun selectBookingPickup(address: BksAddress) {
        _uiState.update {
            it.copy(
                pickupAddress = address,
                hasSelectedPickupOnHome = true,
                locationSearchQuery = ""
            )
        }
    }

    fun selectBookingDrop(address: BksAddress) {
        _uiState.update {
            it.copy(
                dropAddress = address,
                hasSelectedDropOnHome = true,
                locationSearchQuery = ""
            )
        }
    }

    fun detectCurrentLocationForPickup(): BksAddress {
        val current = _uiState.value.savedAddresses.firstOrNull { it.isCurrentLocation }
            ?: _uiState.value.selectedCurrentLocation
        _uiState.update {
            it.copy(
                selectedCurrentLocation = current,
                pickupAddress = current,
                hasSelectedPickupOnHome = true
            )
        }
        return current
    }

    fun swapBookingLocations() {
        _uiState.update { state ->
            state.copy(
                pickupAddress = state.dropAddress,
                dropAddress = state.pickupAddress,
                hasSelectedPickupOnHome = state.hasSelectedDropOnHome,
                hasSelectedDropOnHome = state.hasSelectedPickupOnHome
            )
        }
    }

    fun updateQuickParcel(category: ParcelCategory, weightKg: Int) {
        _uiState.update {
            it.copy(
                quickParcelCategory = category,
                quickParcelWeightKg = weightKg
            )
        }
    }

    fun updateLoginIdentifier(raw: String) {
        _uiState.update { it.copy(loginIdentifierInput = raw.trimStart(), apiErrorMessage = null) }
    }

    fun updateLoginPassword(raw: String) {
        _uiState.update { it.copy(loginPasswordInput = raw, apiErrorMessage = null) }
    }

    fun updateEmailInput(raw: String) {
        _uiState.update { it.copy(emailInput = raw.trimStart(), apiErrorMessage = null) }
    }

    fun updatePhoneInput(raw: String) {
        val digitsOnly = raw.filter { it.isDigit() }.take(10)
        _uiState.update { it.copy(phoneInput = digitsOnly, apiErrorMessage = null) }
    }

    fun updateOtpInput(raw: String) {
        val digitsOnly = raw.filter { it.isDigit() }.take(4)
        _uiState.update { it.copy(otpInput = digitsOnly, apiErrorMessage = null) }
    }

    private fun syncFcmToken() {
        runCatching {
            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                if (!token.isNullOrBlank()) {
                    viewModelScope.launch {
                        runCatching { api.saveFcmToken(FcmTokenRequest(token)) }
                    }
                }
            }
        }
    }

    fun loginWithPassword(onSuccess: () -> Unit) {
        val identifier = _uiState.value.loginIdentifierInput.trim()
        val password = _uiState.value.loginPasswordInput

        InputValidation.identifierError(identifier)?.let { errMsg ->
            _uiState.update { it.copy(apiErrorMessage = errMsg) }
            return
        }
        InputValidation.passwordError(password)?.let { errMsg ->
            _uiState.update { it.copy(apiErrorMessage = errMsg) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, apiErrorMessage = null) }
            try {
                val resp = api.loginWithPassword(
                    LoginPasswordRequest(
                        identifier = identifier,
                        password = password
                    )
                )
                SessionPreferences.saveToken(getApplication(), resp.token)
                _uiState.update { state ->
                    state.copy(
                        isBusy = false,
                        isLoggedIn = true,
                        loginPasswordInput = "",
                        isOtpPasswordReset = false,
                        devOtpHint = null,
                        customer = resp.user.toDomain(),
                        pushNotificationsEnabled = resp.user.pushNotificationsEnabled
                    )
                }
                syncFcmToken()
                refreshHomeFromBackend()
                onSuccess()
            } catch (err: Exception) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        apiErrorMessage = parseApiError(err, "Unable to login. Check credentials and backend server.")
                    )
                }
            }
        }
    }

    fun sendOtp(isPasswordReset: Boolean = false, onSuccess: () -> Unit) {
        val email = _uiState.value.emailInput.trim().lowercase()
        InputValidation.emailError(email)?.let { errMsg ->
            _uiState.update { it.copy(apiErrorMessage = errMsg) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, apiErrorMessage = null) }
            try {
                val resp = api.sendOtp(SendOtpRequest(email = email))
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        emailInput = email,
                        isEmailSentToInbox = resp.emailSent,
                        isOtpPasswordReset = isPasswordReset,
                        devOtpHint = resp.devOtp,
                        otpInput = ""
                    )
                }
                onSuccess()
            } catch (err: Exception) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        apiErrorMessage = parseApiError(err, "Unable to send OTP to email. Ensure backend server is running.")
                    )
                }
            }
        }
    }

    fun verifyOtpAndLogin(onSuccess: (needsProfileSetup: Boolean) -> Unit) {
        val email = _uiState.value.emailInput.trim().lowercase()
        val otp = _uiState.value.otpInput.trim()

        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, apiErrorMessage = null) }
            try {
                val resp = api.verifyOtp(VerifyOtpRequest(email = email, otp = otp))
                SessionPreferences.saveToken(getApplication(), resp.token)
                val requireSetup = resp.needsProfileSetup || resp.isNewUser || _uiState.value.isOtpPasswordReset
                _uiState.update { state ->
                    state.copy(
                        isBusy = false,
                        isLoggedIn = true,
                        devOtpHint = null,
                        customer = resp.user.toDomain(),
                        pushNotificationsEnabled = resp.user.pushNotificationsEnabled
                    )
                }
                syncFcmToken()
                refreshHomeFromBackend()
                onSuccess(requireSetup)
            } catch (err: Exception) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        apiErrorMessage = parseApiError(err, "Invalid OTP or server unreachable.")
                    )
                }
            }
        }
    }

    fun saveProfileSetup(
        name: String,
        phone: String,
        email: String,
        password: String,
        defaultArea: String,
        onDone: () -> Unit = {}
    ) {
        val cleanedName = InputValidation.normalizeName(name)
        InputValidation.nameError(cleanedName)?.let { errMsg ->
            _uiState.update { it.copy(apiErrorMessage = errMsg) }
            return
        }
        val cleanDigits = InputValidation.extractIndianMobileDigits(phone)
        InputValidation.mobileError(cleanDigits)?.let { errMsg ->
            _uiState.update { it.copy(apiErrorMessage = errMsg) }
            return
        }
        InputValidation.passwordError(password)?.let { errMsg ->
            _uiState.update { it.copy(apiErrorMessage = errMsg) }
            return
        }
        val trimmedEmail = email.trim().ifBlank { _uiState.value.emailInput.trim().lowercase() }
        if (trimmedEmail.isNotBlank()) {
            InputValidation.emailError(trimmedEmail)?.let { errMsg ->
                _uiState.update { it.copy(apiErrorMessage = errMsg) }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, apiErrorMessage = null) }
            try {
                val resp = api.saveProfileSetup(
                    ProfileSetupRequest(
                        name = cleanedName,
                        phone = cleanDigits,
                        email = trimmedEmail,
                        password = password,
                        defaultArea = defaultArea
                    )
                )
                val updatedDomain = resp.user.toDomain()
                _uiState.update { state ->
                    val matchedLocation = state.savedAddresses.find {
                        it.areaName.equals(updatedDomain.defaultArea, ignoreCase = true)
                    } ?: state.selectedCurrentLocation
                    state.copy(
                        isBusy = false,
                        isOtpPasswordReset = false,
                        customer = updatedDomain,
                        selectedCurrentLocation = matchedLocation
                    )
                }
                refreshHomeFromBackend()
                onDone()
            } catch (err: Exception) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        apiErrorMessage = parseApiError(err, "Unable to save account details to PostgreSQL server.")
                    )
                }
            }
        }
    }

    fun updateProfileDetails(
        name: String,
        phone: String,
        email: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val cleanedName = InputValidation.normalizeName(name)
        InputValidation.nameError(cleanedName)?.let { errMsg ->
            onResult(false, errMsg)
            return
        }
        val cleanDigits = InputValidation.extractIndianMobileDigits(phone)
        InputValidation.mobileError(cleanDigits)?.let { errMsg ->
            onResult(false, errMsg)
            return
        }
        val trimmedEmail = email.trim().lowercase()
        InputValidation.emailError(trimmedEmail)?.let { errMsg ->
            onResult(false, errMsg)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            try {
                val resp = api.updateProfile(
                    UpdateProfileRequest(
                        name = cleanedName,
                        phone = cleanDigits,
                        email = trimmedEmail
                    )
                )
                _uiState.update { it.copy(isBusy = false, customer = resp.user.toDomain()) }
                onResult(true, "Profile updated successfully")
            } catch (err: Exception) {
                _uiState.update { it.copy(isBusy = false) }
                onResult(false, parseApiError(err, "Unable to update profile"))
            }
        }
    }

    fun updateLocationSearchQuery(query: String) {
        _uiState.update { it.copy(locationSearchQuery = query) }
        placeSearchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < 3) {
            _uiState.update { it.copy(remotePlaceResults = emptyList(), isSearchingPlaces = false) }
            return
        }
        placeSearchJob = viewModelScope.launch {
            delay(380)
            _uiState.update { it.copy(isSearchingPlaces = true) }
            val results = BksGeoService.searchPlaces(trimmed)
            _uiState.update {
                it.copy(
                    remotePlaceResults = results,
                    isSearchingPlaces = false
                )
            }
        }
    }

    fun detectLiveGpsLocation(
        target: LocationPickerTarget? = null,
        onResult: (BksAddress) -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDetectingGps = true) }
            val coords = BksGpsHelper.getCurrentCoordinates(getApplication())
            val resolved = if (coords != null) {
                BksGeoService.reverseGeocode(coords.first, coords.second)
            } else {
                _uiState.value.savedAddresses.firstOrNull { it.isCurrentLocation }
                    ?: _uiState.value.selectedCurrentLocation
            }

            _uiState.update { state ->
                val updatedSaved = listOf(resolved) + state.savedAddresses.filterNot { it.id == resolved.id }
                when (target) {
                    LocationPickerTarget.PICKUP -> state.copy(
                        isDetectingGps = false,
                        savedAddresses = updatedSaved,
                        pickupAddress = resolved,
                        hasSelectedPickupOnHome = true
                    )
                    LocationPickerTarget.DROP -> state.copy(
                        isDetectingGps = false,
                        savedAddresses = updatedSaved,
                        dropAddress = resolved,
                        hasSelectedDropOnHome = true
                    )
                    else -> state.copy(
                        isDetectingGps = false,
                        savedAddresses = updatedSaved,
                        selectedCurrentLocation = resolved,
                        pickupAddress = resolved,
                        hasSelectedPickupOnHome = true
                    )
                }
            }
            onResult(resolved)
        }
    }

    fun selectRemoteSearchPlace(place: BksAddress, target: LocationPickerTarget) {
        _uiState.update { state ->
            val updatedSaved = listOf(place) + state.savedAddresses.filterNot { it.id == place.id }
            when (target) {
                LocationPickerTarget.CURRENT -> state.copy(
                    savedAddresses = updatedSaved,
                    selectedCurrentLocation = place,
                    pickupAddress = place,
                    locationSearchQuery = "",
                    remotePlaceResults = emptyList()
                )
                LocationPickerTarget.PICKUP -> state.copy(
                    savedAddresses = updatedSaved,
                    pickupAddress = place,
                    hasSelectedPickupOnHome = true,
                    locationSearchQuery = "",
                    remotePlaceResults = emptyList()
                )
                LocationPickerTarget.DROP -> state.copy(
                    savedAddresses = updatedSaved,
                    dropAddress = place,
                    hasSelectedDropOnHome = true,
                    locationSearchQuery = "",
                    remotePlaceResults = emptyList()
                )
            }
        }
        viewModelScope.launch {
            runCatching {
                api.addLocation(
                    AddLocationRequest(
                        label = place.label,
                        areaName = place.areaName,
                        fullAddress = place.fullAddress,
                        landmark = place.landmark,
                        lat = place.lat,
                        lng = place.lng
                    )
                )
            }
        }
    }

    fun selectCurrentLocation(address: BksAddress) {
        _uiState.update {
            it.copy(
                selectedCurrentLocation = address,
                pickupAddress = address,
                locationSearchQuery = ""
            )
        }
        viewModelScope.launch {
            runCatching {
                api.updateProfile(UpdateProfileRequest(defaultArea = address.areaName))
            }
        }
    }

    fun addCustomAddress(label: String, areaName: String, fullAddress: String, landmark: String) {
        val cleanLabel = label.ifBlank { "Saved" }
        val cleanArea = areaName.ifBlank { "Jamshedpur" }
        val cleanFull = fullAddress.ifBlank { "$cleanArea, Jharkhand" }
        val tempId = "loc_custom_${System.currentTimeMillis()}"

        val newAddress = BksAddress(
            id = tempId,
            label = cleanLabel,
            areaName = cleanArea,
            fullAddress = cleanFull,
            landmark = landmark,
            mapX = 0.48f,
            mapY = 0.50f
        )
        _uiState.update { state ->
            state.copy(
                savedAddresses = listOf(newAddress) + state.savedAddresses,
                selectedCurrentLocation = newAddress
            )
        }

        viewModelScope.launch {
            runCatching {
                val resp = api.addLocation(
                    AddLocationRequest(
                        label = cleanLabel,
                        areaName = cleanArea,
                        fullAddress = cleanFull,
                        landmark = landmark,
                        lat = newAddress.lat,
                        lng = newAddress.lng
                    )
                )
                val persisted = resp.address.toDomain()
                _uiState.update { state ->
                    state.copy(
                        savedAddresses = state.savedAddresses.map {
                            if (it.id == tempId) persisted else it
                        },
                        selectedCurrentLocation = if (state.selectedCurrentLocation.id == tempId) {
                            persisted
                        } else {
                            state.selectedCurrentLocation
                        }
                    )
                }
            }
        }
    }

    fun selectOrderFilter(filter: OrderHistoryFilter) {
        _uiState.update { it.copy(selectedOrderFilter = filter) }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { it.copy(isUnread = false) }
            )
        }
        viewModelScope.launch {
            runCatching { api.markAllNotificationsRead() }
        }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _uiState.update { it.copy(selectedPaymentMethod = method) }
    }

    fun togglePushNotifications(enabled: Boolean) {
        _uiState.update { it.copy(pushNotificationsEnabled = enabled) }
        viewModelScope.launch {
            runCatching {
                api.updateProfile(UpdateProfileRequest(pushNotificationsEnabled = enabled))
            }
        }
    }

    fun logout() {
        SessionPreferences.clearToken(getApplication())
        _uiState.update { state ->
            state.copy(
                isLoggedIn = false,
                loginPasswordInput = "",
                otpInput = "",
                isOtpPasswordReset = false,
                devOtpHint = null,
                apiErrorMessage = null
            )
        }
    }

    fun getOrderById(orderId: String): MockOrder? {
        return _uiState.value.orders.find { it.orderId == orderId }
    }

    fun cancelOrder(
        orderId: String,
        reason: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val cleanReason = reason.trim().ifBlank { "Cancelled by customer" }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, apiErrorMessage = null) }
            try {
                val resp = api.updateOrderStatus(
                    orderCode = orderId,
                    body = UpdateOrderStatusRequest(status = OrderStatus.CANCELLED.name, note = cleanReason)
                )
                val updatedOrder = resp.order.toDomain()
                _uiState.update { state ->
                    state.copy(
                        isBusy = false,
                        orders = state.orders.map { if (it.orderId == orderId) updatedOrder else it }
                    )
                }
                refreshHomeFromBackend()
                onResult(
                    true,
                    if (updatedOrder.walletUsed > 0) {
                        "Order cancelled. ₹${updatedOrder.walletUsed} wallet balance refunded!"
                    } else {
                        "Order #$orderId cancelled"
                    }
                )
            } catch (err: Exception) {
                _uiState.update { it.copy(isBusy = false) }
                onResult(false, parseApiError(err, "Unable to cancel order right now"))
            }
        }
    }

    fun updateOrderTrackingStatus(orderId: String, status: OrderStatus) {
        _uiState.update { state ->
            state.copy(
                orders = state.orders.map { order ->
                    if (order.orderId == orderId) {
                        val updatedEta = when (status) {
                            OrderStatus.BOOKING_CONFIRMED -> "Confirming rider..."
                            OrderStatus.RIDER_ASSIGNED -> "Rider heading to pickup (6 mins)"
                            OrderStatus.RIDER_REACHED_PICKUP -> "Rider at pickup gate"
                            OrderStatus.PARCEL_PICKED_UP -> "Parcel picked up • Starting trip"
                            OrderStatus.IN_TRANSIT -> "In transit • 8 mins away"
                            OrderStatus.NEAR_DESTINATION -> "Arriving in 2 mins"
                            OrderStatus.DELIVERED -> "Delivered"
                            OrderStatus.CANCELLED -> "Cancelled"
                        }
                        order.copy(status = status, etaLabel = updatedEta)
                    } else {
                        order
                    }
                }
            )
        }

        viewModelScope.launch {
            runCatching {
                val resp = api.updateOrderStatus(
                    orderCode = orderId,
                    body = UpdateOrderStatusRequest(status = status.name)
                )
                val updatedOrder = resp.order.toDomain()
                _uiState.update { state ->
                    state.copy(
                        orders = state.orders.map { if (it.orderId == orderId) updatedOrder else it }
                    )
                }
            }
        }
    }

    fun submitDeliveryRating(orderId: String, stars: Int, review: String) {
        _uiState.update { state ->
            state.copy(
                orders = state.orders.map { order ->
                    if (order.orderId == orderId) {
                        order.copy(
                            status = OrderStatus.DELIVERED,
                            etaLabel = "Delivered & Rated $stars★",
                            customerRating = stars,
                            customerReview = review.trim().ifBlank { null }
                        )
                    } else {
                        order
                    }
                }
            )
        }

        viewModelScope.launch {
            runCatching {
                val resp = api.submitOrderRating(
                    orderCode = orderId,
                    body = SubmitRatingRequest(rating = stars, review = review.trim())
                )
                val updatedOrder = resp.order.toDomain()
                _uiState.update { state ->
                    state.copy(
                        orders = state.orders.map { if (it.orderId == orderId) updatedOrder else it }
                    )
                }
            }
        }
    }

    fun prepareBookingConfirmation(draft: BookingConfirmationDraft) {
        val normalizedDraft = draft.copy(
            paymentMethod = PaymentMethod.CASH,
            useWalletBonus = _uiState.value.walletBalance > 0 && draft.useWalletBonus
        )
        _uiState.update {
            it.copy(
                pendingConfirmation = normalizedDraft,
                apiErrorMessage = null,
                couponStatusMessage = null,
                couponIsError = false
            )
        }
        viewModelScope.launch {
            runCatching {
                val est = api.estimateOrder(
                    EstimateOrderRequest(
                        serviceType = normalizedDraft.serviceType.name,
                        weightKg = normalizedDraft.weightKg,
                        distanceKm = normalizedDraft.distanceKm,
                        couponCode = normalizedDraft.couponCode
                    )
                )
                _uiState.update { state ->
                    val current = state.pendingConfirmation ?: return@update state
                    state.copy(
                        pendingConfirmation = current.copy(
                            ratePerKm = est.ratePerKm,
                            totalFareRupees = est.fareAmount,
                            pricingHeadline = "₹${est.fareAmount}",
                            pricingSubtext = "Total Bill • Remaining balance payable in Rider App"
                        )
                    )
                }
            }
        }
    }

    fun toggleWalletBonusOnPendingDraft(useWallet: Boolean) {
        _uiState.update { state ->
            val current = state.pendingConfirmation ?: return@update state
            state.copy(
                pendingConfirmation = current.copy(useWalletBonus = useWallet)
            )
        }
    }

    fun applyCouponToPendingDraft(rawCode: String) {
        val draft = _uiState.value.pendingConfirmation ?: return
        val code = rawCode.trim().uppercase()
        if (code.isBlank()) {
            _uiState.update {
                it.copy(couponStatusMessage = "Enter a coupon code", couponIsError = true)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, couponStatusMessage = null, couponIsError = false) }
            try {
                val est = api.estimateOrder(
                    EstimateOrderRequest(
                        serviceType = draft.serviceType.name,
                        weightKg = draft.weightKg,
                        distanceKm = draft.distanceKm,
                        couponCode = code
                    )
                )
                if (!est.couponError.isNullOrBlank()) {
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            couponStatusMessage = est.couponError,
                            couponIsError = true
                        )
                    }
                    return@launch
                }

                val discount = est.discountAmount
                val subtext = if (discount > 0) {
                    "Coupon ${est.appliedCoupon ?: code} applied (₹$discount OFF)"
                } else {
                    "Zero convenience fee applied (${est.appliedCoupon ?: code})"
                }
                _uiState.update { state ->
                    state.copy(
                        isBusy = false,
                        pendingConfirmation = draft.copy(
                            ratePerKm = est.ratePerKm,
                            totalFareRupees = est.fareAmount,
                            pricingHeadline = "₹${est.fareAmount}",
                            pricingSubtext = subtext,
                            couponCode = est.appliedCoupon ?: code,
                            discountRupees = discount
                        ),
                        couponStatusMessage = subtext,
                        couponIsError = false
                    )
                }
            } catch (err: Exception) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        couponStatusMessage = parseApiError(err, "Unable to verify coupon right now."),
                        couponIsError = true
                    )
                }
            }
        }
    }

    fun removeCouponFromPendingDraft() {
        val draft = _uiState.value.pendingConfirmation ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, couponStatusMessage = null, couponIsError = false) }
            try {
                val est = api.estimateOrder(
                    EstimateOrderRequest(
                        serviceType = draft.serviceType.name,
                        weightKg = draft.weightKg,
                        distanceKm = draft.distanceKm,
                        couponCode = null
                    )
                )
                _uiState.update { state ->
                    state.copy(
                        isBusy = false,
                        pendingConfirmation = draft.copy(
                            ratePerKm = est.ratePerKm,
                            totalFareRupees = est.fareAmount,
                            pricingHeadline = "₹${est.fareAmount}",
                            pricingSubtext = "Standard BKS Jamshedpur rate",
                            couponCode = null,
                            discountRupees = 0
                        ),
                        couponStatusMessage = null,
                        couponIsError = false
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        pendingConfirmation = draft.copy(
                            couponCode = null,
                            discountRupees = 0
                        ),
                        couponStatusMessage = null,
                        couponIsError = false
                    )
                }
            }
        }
    }

    fun refreshOrderTracking(orderId: String) {
        viewModelScope.launch {
            runCatching {
                val orderResp = api.getOrderByCode(orderId)
                val updatedOrder = orderResp.order.toDomain()
                val msgs = api.getOrderMessages(orderId).messages.map { it.toDomain() }
                _uiState.update { state ->
                    state.copy(
                        orders = state.orders.map { if (it.orderId == orderId) updatedOrder else it },
                        orderMessagesByCode = state.orderMessagesByCode + (orderId to msgs)
                    )
                }
            }
        }
    }

    fun sendOrderChatMessage(orderId: String, text: String) {
        val cleanText = text.trim()
        if (cleanText.isBlank()) return

        val tempMsg = OrderChatMessage(
            id = "tmp_${System.currentTimeMillis()}",
            isFromCustomer = true,
            message = cleanText,
            timeLabel = "Sending..."
        )
        _uiState.update { state ->
            val currentList = state.orderMessagesByCode[orderId].orEmpty()
            state.copy(orderMessagesByCode = state.orderMessagesByCode + (orderId to (currentList + tempMsg)))
        }

        viewModelScope.launch {
            runCatching {
                val resp = api.sendOrderMessage(orderId, SendOrderMessageRequest(cleanText))
                val savedMsg = resp.message.toDomain()
                _uiState.update { state ->
                    val currentList = state.orderMessagesByCode[orderId].orEmpty()
                    val replaced = currentList.map { if (it.id == tempMsg.id) savedMsg else it }
                    state.copy(orderMessagesByCode = state.orderMessagesByCode + (orderId to replaced))
                }
            }
        }
    }

    fun topUpWallet(amount: Int, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            try {
                val resp = api.topUpWallet(TopUpWalletRequest(amount))
                _uiState.update { state ->
                    state.copy(
                        isBusy = false,
                        walletBalance = resp.wallet.balance,
                        walletTransactions = resp.wallet.transactions.map { it.toDomain() }
                    )
                }
                onResult(true, "₹$amount added to BKS Wallet")
            } catch (err: Exception) {
                _uiState.update { it.copy(isBusy = false) }
                onResult(false, parseApiError(err, "Unable to top up BKS Wallet"))
            }
        }
    }

    fun submitSupportTicket(
        subject: String,
        message: String,
        orderCode: String?,
        onResult: (Boolean, String) -> Unit
    ) {
        val cleanSubject = subject.trim()
        val cleanMsg = message.trim()
        if (cleanSubject.isBlank() || cleanMsg.isBlank()) {
            onResult(false, "Please enter subject and message")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            try {
                val resp = api.createSupportTicket(
                    CreateSupportTicketRequest(
                        subject = cleanSubject,
                        message = cleanMsg,
                        orderCode = orderCode?.trim()?.ifBlank { null }
                    )
                )
                val ticket = resp.ticket.toDomain()
                _uiState.update { state ->
                    state.copy(
                        isBusy = false,
                        supportTickets = listOf(ticket) + state.supportTickets
                    )
                }
                onResult(true, "Support ticket raised (#${ticket.id.take(6).uppercase()})")
            } catch (err: Exception) {
                _uiState.update { it.copy(isBusy = false) }
                onResult(false, parseApiError(err, "Unable to submit support ticket"))
            }
        }
    }

    fun confirmPendingBooking(onConfirmed: (MockOrder) -> Unit) {
        val draft = _uiState.value.pendingConfirmation ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, apiErrorMessage = null) }
            try {
                val resp = api.createOrder(
                    CreateOrderRequest(
                        serviceType = draft.serviceType.name,
                        pickupArea = draft.pickupAddress.shortCityDisplay,
                        pickupFullAddress = draft.pickupAddress.fullAddress,
                        pickupLat = draft.pickupAddress.lat,
                        pickupLng = draft.pickupAddress.lng,
                        dropArea = draft.dropAddress.shortCityDisplay,
                        dropFullAddress = draft.dropAddress.fullAddress,
                        dropLat = draft.dropAddress.lat,
                        dropLng = draft.dropAddress.lng,
                        parcelSummary = draft.itemTitle,
                        parcelPhotoLabels = draft.photoUris,
                        weightKg = draft.weightKg,
                        distanceKm = draft.distanceKm,
                        paymentMethod = draft.paymentMethod.name,
                        useWalletBonus = draft.useWalletBonus,
                        couponCode = draft.couponCode
                    )
                )
                val createdOrder = resp.order.toDomain()
                _uiState.update { state ->
                    state.copy(
                        isBusy = false,
                        orders = listOf(createdOrder) + state.orders,
                        lastConfirmedOrder = createdOrder,
                        pendingConfirmation = null,
                        selectedPaymentMethod = draft.paymentMethod
                    )
                }
                refreshHomeFromBackend()
                onConfirmed(createdOrder)
            } catch (err: Exception) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        apiErrorMessage = parseApiError(err, "Unable to place order on server. Check connection.")
                    )
                }
            }
        }
    }

    private fun parseApiError(err: Exception, fallback: String): String {
        return when (err) {
            is HttpException -> {
                val raw = err.response()?.errorBody()?.string()
                runCatching { JSONObject(raw ?: "").optString("error").ifBlank { fallback } }
                    .getOrDefault(fallback)
            }
            is IOException -> fallback
            else -> err.message ?: fallback
        }
    }
}
