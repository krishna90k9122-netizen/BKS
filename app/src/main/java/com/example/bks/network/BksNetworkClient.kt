package com.example.bks.network

import android.content.Context
import android.os.Build
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object BksNetworkClient {

    const val PRODUCTION_BASE_URL = "https://bks-02dc.onrender.com/"
    private const val EMULATOR_HOST = "10.0.2.2"
    private const val USB_LOCAL_HOST = "127.0.0.1"
    private const val LAN_WIFI_HOST = "192.168.29.40"
    private const val BACKEND_PORT = 5050

    private fun isEmulator(): Boolean {
        val fp = Build.FINGERPRINT.lowercase()
        val model = Build.MODEL.lowercase()
        val product = Build.PRODUCT.lowercase()
        val hardware = Build.HARDWARE.lowercase()
        val device = Build.DEVICE.lowercase()
        return fp.startsWith("generic") ||
            fp.startsWith("unknown") ||
            fp.contains("emulator") ||
            fp.contains("sdk_gphone") ||
            model.contains("google_sdk") ||
            model.contains("emulator") ||
            model.contains("sdk_gphone") ||
            model.contains("android sdk built for") ||
            hardware.contains("goldfish") ||
            hardware.contains("ranchu") ||
            product.contains("sdk") ||
            product.contains("emulator") ||
            device.startsWith("generic") ||
            device.contains("emu")
    }

    fun resolveDefaultBaseUrl(context: Context): String {
        val customUrl = SessionPreferences.getBaseUrl(context)
        if (!customUrl.isNullOrBlank() && customUrl.startsWith("https://")) {
            return customUrl
        }
        return PRODUCTION_BASE_URL
    }

    @Volatile
    private var cachedUrl: String? = null

    @Volatile
    private var cachedService: BksApiService? = null

    fun getApi(context: Context): BksApiService {
        val baseUrl = resolveDefaultBaseUrl(context)
        val existing = cachedService
        if (existing != null && cachedUrl == baseUrl) {
            return existing
        }

        val appContext = context.applicationContext
        val authInterceptor = Interceptor { chain ->
            val token = SessionPreferences.getToken(appContext)
            val requestBuilder = chain.request().newBuilder()
            if (!token.isNullOrBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }
            chain.proceed(requestBuilder.build())
        }

        // Try local/emulator/LAN fallback hosts only when explicitly running against local HTTP dev server.
        val multiHostFallbackInterceptor = Interceptor { chain ->
            val originalRequest = chain.request()
            try {
                chain.proceed(originalRequest)
            } catch (primaryError: IOException) {
                if (originalRequest.url.isHttps) {
                    throw primaryError
                }
                val primaryHost = originalRequest.url.host
                val fallbacks = listOf(EMULATOR_HOST, USB_LOCAL_HOST, LAN_WIFI_HOST)
                    .filter { it != primaryHost }

                var lastError: IOException = primaryError
                for (host in fallbacks) {
                    val altUrl = originalRequest.url.newBuilder()
                        .host(host)
                        .port(BACKEND_PORT)
                        .build()
                    try {
                        return@Interceptor chain.proceed(
                            originalRequest.newBuilder().url(altUrl).build()
                        )
                    } catch (e: IOException) {
                        lastError = e
                    }
                }
                throw lastError
            }
        }

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val okHttp = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(multiHostFallbackInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(45, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        val service = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BksApiService::class.java)

        cachedUrl = baseUrl
        cachedService = service
        return service
    }

    fun resetClient() {
        cachedService = null
        cachedUrl = null
    }
}
