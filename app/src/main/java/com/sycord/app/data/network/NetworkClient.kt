package com.sycord.app.data.network

import com.sycord.app.data.security.EncryptedTokenStore
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class NetworkClient(
    private val tokenStore: EncryptedTokenStore,
    private val onUnauthorized: (() -> Unit)? = null
) {
    private var cachedBaseUrl: String? = null
    private var cachedService: SyCordApiService? = null

    fun createOkHttpClient(): OkHttpClient {
        val authInterceptor = Interceptor { chain ->
            val request = chain.request()
            val requestBuilder = request.newBuilder()
                .addHeader("Accept", "application/json")
            val apiKey = tokenStore.getApiKey()
            if (apiKey.isNotBlank()) {
                requestBuilder.addHeader("x-api-key", apiKey)
            }
            val jwt = tokenStore.getJwtToken()
            if (!jwt.isNullOrBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer $jwt")
            }

            val response = chain.proceed(requestBuilder.build())
            val path = request.url.encodedPath
            val isAuthAttempt = path.endsWith("/api/auth/login") || path.endsWith("/api/auth/setup")
            if (response.code == 401 && !isAuthAttempt && !jwt.isNullOrBlank()) {
                onUnauthorized?.invoke()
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
