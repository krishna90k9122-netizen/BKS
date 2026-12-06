package com.example.bks.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface BksApiService {

    @POST("api/auth/send-otp")
    suspend fun sendOtp(@Body body: SendOtpRequest): SendOtpResponse

    @POST("api/auth/verify-otp")
    suspend fun verifyOtp(@Body body: VerifyOtpRequest): VerifyOtpResponse

    @POST("api/auth/login-password")
    suspend fun loginWithPassword(@Body body: LoginPasswordRequest): LoginPasswordResponse

    @POST("api/auth/profile-setup")
    suspend fun saveProfileSetup(@Body body: ProfileSetupRequest): UserResponse

    @GET("api/home")
    suspend fun getHomeBootstrap(): HomeBootstrapResponse

    @POST("api/locations")
    suspend fun addLocation(@Body body: AddLocationRequest): AddressResponse

    @GET("api/orders")
    suspend fun getOrders(@Query("filter") filter: String = "ALL"): OrdersListResponse

    @POST("api/orders")
    suspend fun createOrder(@Body body: CreateOrderRequest): OrderResponse

    @POST("api/orders/estimate")
    suspend fun estimateOrder(@Body body: EstimateOrderRequest): EstimateOrderResponse

    @GET("api/orders/{orderCode}")
    suspend fun getOrderByCode(@Path("orderCode") orderCode: String): OrderResponse

    @GET("api/orders/{orderCode}/messages")
    suspend fun getOrderMessages(@Path("orderCode") orderCode: String): OrderMessagesListResponse

    @POST("api/orders/{orderCode}/messages")
    suspend fun sendOrderMessage(
        @Path("orderCode") orderCode: String,
        @Body body: SendOrderMessageRequest
    ): SendOrderMessageResponse

    @PATCH("api/orders/{orderCode}/status")
    suspend fun updateOrderStatus(
        @Path("orderCode") orderCode: String,
        @Body body: UpdateOrderStatusRequest
    ): OrderResponse

    @POST("api/orders/{orderCode}/rating")
    suspend fun submitOrderRating(
        @Path("orderCode") orderCode: String,
        @Body body: SubmitRatingRequest
    ): OrderResponse

    @GET("api/profile")
    suspend fun getProfile(): UserResponse

    @PATCH("api/profile")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): UserResponse

    @PATCH("api/profile/notifications/read-all")
    suspend fun markAllNotificationsRead(): GenericSuccessResponse

    @POST("api/profile/fcm-token")
    suspend fun saveFcmToken(@Body body: FcmTokenRequest): GenericSuccessResponse

    @GET("api/wallet")
    suspend fun getWallet(): WalletResponse

    @POST("api/wallet/topup")
    suspend fun topUpWallet(@Body body: TopUpWalletRequest): WalletResponse

    @GET("api/support")
    suspend fun getSupportTickets(): SupportTicketsListResponse

    @POST("api/support")
    suspend fun createSupportTicket(@Body body: CreateSupportTicketRequest): CreateSupportTicketResponse
}
