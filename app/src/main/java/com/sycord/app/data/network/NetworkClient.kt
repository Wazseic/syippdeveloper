package com.sycord.app.data.network

import com.google.gson.Gson
import com.sycord.app.data.security.EncryptedTokenStore
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

private data class UnauthorizedBody(val error: String?)

class NetworkClient(
    private val tokenStore: EncryptedTokenStore,
    private val onUnauthorized: ((String) -> Unit)? = null
) {
    private val gson = Gson()
    private var cachedBaseUrl: String? = null
    private var cachedService: SyCordApiService? = null

    private fun buildClient(notifyUnauthorized: Boolean): OkHttpClient {
        val authInterceptor = Interceptor { chain ->
            val request = chain.request()
            val requestBuilder = request.newBuilder()
                .header("Accept", "application/json")
            val apiKey = tokenStore.getApiKey().trim()
            if (apiKey.isNotBlank()) {
                requestBuilder.header("x-api-key", apiKey)
            }
            val jwt = tokenStore.getJwtToken()
            if (!jwt.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $jwt")
            }

            val response = chain.proceed(requestBuilder.build())
            val path = request.url.encodedPath
            val isAuthAttempt = path.endsWith("/api/auth/login") || path.endsWith("/api/auth/setup")
            val isWsUpgrade = path.endsWith("/ws")
            if (notifyUnauthorized && response.code == 401 && !isAuthAttempt && !isWsUpgrade && !jwt.isNullOrBlank()) {
                val serverMessage = runCatching {
                    val raw = response.peekBody(1024).string()
                    gson.fromJson(raw, UnauthorizedBody::class.java)?.error
                }.getOrNull()
                onUnauthorized?.invoke(serverMessage ?: "Oturum süresi doldu. Lütfen yeniden giriş yapın.")
            }
            response
        }

        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    fun createOkHttpClient(): OkHttpClient = buildClient(notifyUnauthorized = true)

    fun createWebSocketOkHttpClient(): OkHttpClient = buildClient(notifyUnauthorized = false)

    fun getApiService(): SyCordApiService {
        val rawUrl = tokenStore.getServerUrl().ifBlank { "https://localhost:4000" }
        val normalizedBase = if (rawUrl.endsWith("/")) rawUrl else "$rawUrl/"

        if (cachedService == null || cachedBaseUrl != normalizedBase) {
            val retrofit = Retrofit.Builder()
                .baseUrl(normalizedBase)
                .client(createOkHttpClient())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            cachedBaseUrl = normalizedBase
            cachedService = retrofit.create(SyCordApiService::class.java)
        }
        return cachedService!!
    }

    fun invalidate() {
        cachedBaseUrl = null
        cachedService = null
    }
}
