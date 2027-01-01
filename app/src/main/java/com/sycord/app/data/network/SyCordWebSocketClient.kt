package com.sycord.app.data.network

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.sycord.app.data.security.EncryptedTokenStore
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

data class SyCordWsEvent(
    val event: String,
    val timestamp: String,
    val payload: JsonObject?
)

class SyCordWebSocketClient(
    private val tokenStore: EncryptedTokenStore,
    private val okHttpClient: OkHttpClient
) {
    private val gson = Gson()
    private val scheduler = Executors.newSingleThreadScheduledExecutor()
    private val manuallyClosed = AtomicBoolean(true)
    private val reconnectAttempt = AtomicInteger(0)

    private var activeSocket: WebSocket? = null
    private var pendingReconnect: ScheduledFuture<*>? = null
    private var currentOnEvent: ((SyCordWsEvent) -> Unit)? = null
    private var currentOnStateChange: ((Boolean, Boolean) -> Unit)? = null

    fun connect(
        onEvent: (SyCordWsEvent) -> Unit,
        onStateChange: (connected: Boolean, reconnecting: Boolean) -> Unit
    ) {
        currentOnEvent = onEvent
        currentOnStateChange = onStateChange
        manuallyClosed.set(false)
        reconnectAttempt.set(0)
        cancelPendingReconnect()
        openSocket()
    }

    private fun openSocket() {
        closeActiveSocketSilently()
        val serverUrl = tokenStore.getServerUrl().trim()
        val jwt = tokenStore.getJwtToken()
        val apiKey = tokenStore.getApiKey().trim()

        if (serverUrl.isBlank() || jwt.isNullOrBlank()) {
            currentOnStateChange?.invoke(false, false)
            return
        }

        val wsScheme = if (serverUrl.startsWith("https://", ignoreCase = true)) "wss://" else "ws://"
        val withoutScheme = serverUrl
            .replaceFirst(Regex("^https?://", RegexOption.IGNORE_CASE), "")
            .trimEnd('/')

        val requestBuilder = Request.Builder()
            .url("$wsScheme$withoutScheme/ws")
            .header("Authorization", "Bearer $jwt")

        if (apiKey.isNotBlank()) {
            requestBuilder.header("x-api-key", apiKey)
        }

        activeSocket = okHttpClient.newWebSocket(requestBuilder.build(), object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                reconnectAttempt.set(0)
                currentOnStateChange?.invoke(true, false)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val json = gson.fromJson(text, JsonObject::class.java)
                    val event = json.get("event")?.asString ?: return
                    val timestamp = json.get("timestamp")?.asString.orEmpty()
                    val payload = json.getAsJsonObject("payload")
                    currentOnEvent?.invoke(SyCordWsEvent(event, timestamp, payload))
                } catch (_: Exception) {
                    // Geçersiz olay çerçevesi yoksayılır.
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (manuallyClosed.get()) {
                    currentOnStateChange?.invoke(false, false)
                    return
                }
                if (response?.code == 401 || response?.code == 403) {
                    manuallyClosed.set(true)
                    currentOnStateChange?.invoke(false, false)
                    return
                }
                scheduleReconnect()
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (manuallyClosed.get() || code == 1000) {
                    currentOnStateChange?.invoke(false, false)
                    return
                }
                scheduleReconnect()
            }
        })
    }

    private fun scheduleReconnect() {
        cancelPendingReconnect()
        val attempt = reconnectAttempt.incrementAndGet()
        val delaySeconds = minOf(30L, 1L shl minOf(attempt, 5))
        currentOnStateChange?.invoke(false, true)
        pendingReconnect = scheduler.schedule({
            if (!manuallyClosed.get()) {
                openSocket()
            }
        }, delaySeconds, TimeUnit.SECONDS)
    }

    private fun cancelPendingReconnect() {
        pendingReconnect?.cancel(false)
        pendingReconnect = null
    }

    private fun closeActiveSocketSilently() {
        activeSocket?.cancel()
        activeSocket = null
    }

    fun disconnect() {
        manuallyClosed.set(true)
        cancelPendingReconnect()
        activeSocket?.close(1000, "Kapatıldı")
        activeSocket = null
        currentOnStateChange?.invoke(false, false)
    }
}
