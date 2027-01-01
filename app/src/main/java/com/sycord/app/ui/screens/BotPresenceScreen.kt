package com.sycord.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.sycord.app.ui.theme.SyCordPrimary
import com.sycord.app.ui.theme.SyCordWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BotPresenceScreen(
    state: SyCordUiState,
    viewModel: SyCordViewModel,
    onBack: () -> Unit
) {
    val bot = state.activeBot
    var status by remember(bot?.id) { mutableStateOf(bot?.presenceStatus ?: "online") }
    var activityType by remember(bot?.id) { mutableStateOf(bot?.activityType ?: "Watching") }
    var activityName by remember(bot?.id) { mutableStateOf(bot?.activityName ?: "") }

    val statusOptions = listOf("online" to "Çevrimiçi", "idle" to "Boşta", "dnd" to "Rahatsız Etmeyin", "invisible" to "Görünmez")
    val activityOptions = listOf(
        "Playing" to "Oynuyor",
        "Streaming" to "Yayında",
        "Watching" to "İzliyor",
        "Listening" to "Dinliyor",
        "Competing" to "Yarışıyor"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SyCordBackground)
    ) {
        SyCordTopHeader(
            title = "Aktivite ve Durum",
            subtitle = bot?.username ?: "Bot seçilmedi",
            onBack = onBack
        )

        StatusBanner(
            errorMessage = state.errorMessage,
            statusMessage = state.statusMessage,
            onDismiss = { viewModel.clearBanner() }
        )

        if (bot == null) {
            EmptyPlaceholder(title = "Bot seçilmedi", description = "Durum ayarlamak için aktif bir bot seçin.")
            return@Column
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SyCordCard {
                Text(text = "Çevrimiçi Durumu", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    statusOptions.forEach { (value, label) ->
                        FilterChip(
                            selected = status == value,
                            onClick = { status = value },
                            label = { Text(label) }
                        )
                    }
                }
            }

            SyCordCard {
                Text(text = "Aktivite Türü ve Metni", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    activityOptions.forEach { (value, label) ->
                        FilterChip(
                            selected = activityType == value,
                            onClick = { activityType = value },
                            label = { Text(label) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = activityName,
                    onValueChange = { activityName = it },
                    label = { Text("Aktivite metni") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { viewModel.updateBotPresence(status, activityType, activityName) },
                    colors = ButtonDefaults.buttonColors(containerColor = SyCordPrimary, contentColor = SyCordWhite),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Durumu Güncelle")
                }
            }
        }
    }
}
