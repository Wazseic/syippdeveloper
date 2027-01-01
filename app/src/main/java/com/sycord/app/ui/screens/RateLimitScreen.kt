package com.sycord.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sycord.app.ui.components.EmptyPlaceholder
import com.sycord.app.ui.components.StatusBanner
import com.sycord.app.ui.components.SyCordCard
import com.sycord.app.ui.components.SyCordTopHeader
import com.sycord.app.ui.state.SyCordUiState
import com.sycord.app.ui.state.SyCordViewModel
import com.sycord.app.ui.theme.SyCordBackground
import com.sycord.app.ui.theme.SyCordDanger
import com.sycord.app.ui.theme.SyCordSuccess
import com.sycord.app.ui.theme.SyCordTextSecondary
import com.sycord.app.ui.theme.SyCordWarning
import kotlinx.coroutines.delay

@Composable
fun RateLimitScreen(
    state: SyCordUiState,
    viewModel: SyCordViewModel,
    onBack: () -> Unit
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        viewModel.refreshRateLimits()
        while (true) {
            delay(1000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val globalRemainingSec = ((state.globalRateLimitResetAtMs - nowMs).coerceAtLeast(0L) + 999L) / 1000L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SyCordBackground)
    ) {
        SyCordTopHeader(
            title = "Rate Limit Uyarıları",
            subtitle = "Bekleyen kuyruk: ${state.pendingQueueCount}",
            onBack = onBack,
            actions = {
                IconButton(onClick = { viewModel.refreshRateLimits() }) {
                    Icon(imageVector = Icons.Rounded.Refresh, contentDescription = "Yenile")
                }
                IconButton(onClick = { viewModel.clearRateLimitHistory() }) {
                    Icon(imageVector = Icons.Rounded.DeleteSweep, contentDescription = "Geçmişi temizle")
                }
            }
        )

        StatusBanner(
            errorMessage = state.errorMessage,
            statusMessage = state.statusMessage,
            onDismiss = { viewModel.clearBanner() }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SyCordCard {
                    Text(text = "Canlı Durum", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = when {
                            globalRemainingSec > 0L -> "Global Discord 429 bekleme aktif: ${globalRemainingSec} sn kaldı."
                            state.activeRateLimits.isEmpty() -> "Aktif Discord 429 engeli bulunmuyor."
                            else -> "${state.activeRateLimits.size} aktif rota bekleme kuyruğunda."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = when {
                            globalRemainingSec > 0L -> SyCordDanger
                            state.activeRateLimits.isEmpty() -> SyCordSuccess
                            else -> SyCordWarning
                        }
                    )
                }
            }

            if (state.rateLimitHistory.isEmpty()) {
                item {
                    EmptyPlaceholder(
                        title = "Kayıtlı rate limit olayı yok",
                        description = "Discord 429 yanıtları algılandığında bucket ve geri sayım süreleriyle burada listelenir."
                    )
                }
            } else {
                items(state.rateLimitHistory, key = { it.id }) { event ->
                    val remainingSec = if (event.resetAtMs > 0L) {
                        ((event.resetAtMs - nowMs).coerceAtLeast(0L) + 999L) / 1000L
                    } else {
                        0L
                    }
                    val stillActive = event.active && remainingSec > 0L
                    SyCordCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = "${event.method} ${event.route}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (stillActive) "${remainingSec} sn" else "Çözüldü",
                                color = if (stillActive) SyCordDanger else SyCordSuccess,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = buildString {
                                append("Retry-After: ${event.retryAfterMs} ms · Kuyruk: ${event.queuedRequests}")
                                if (!event.discordBucket.isNullOrBlank()) append(" · Bucket: ${event.discordBucket}")
                                if (event.global) append(" · Global")
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = SyCordTextSecondary
                        )
                    }
                }
            }
        }
    }
}
