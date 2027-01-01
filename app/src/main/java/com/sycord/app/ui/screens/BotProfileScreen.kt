package com.sycord.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.sycord.app.ui.theme.SyCordTextSecondary
import com.sycord.app.ui.theme.SyCordWhite

@Composable
fun BotProfileScreen(
    state: SyCordUiState,
    viewModel: SyCordViewModel,
    onBack: () -> Unit
) {
    val bot = state.activeBot
    var username by remember(bot?.id) { mutableStateOf(bot?.username.orEmpty()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SyCordBackground)
    ) {
        SyCordTopHeader(
            title = "Bot Profili",
            subtitle = bot?.label ?: "Seçili bot yok",
            onBack = onBack
        )

        StatusBanner(
            errorMessage = state.errorMessage,
            statusMessage = state.statusMessage,
            onDismiss = { viewModel.clearBanner() }
        )

        if (bot == null) {
            EmptyPlaceholder(title = "Bot bulunamadı", description = "Önce çoklu bot ekranından bir bot ekleyin.")
            return@Column
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SyCordCard {
                Text(text = bot.username, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Discord ID: ${bot.discordId}", style = MaterialTheme.typography.bodyMedium, color = SyCordTextSecondary)
                Text(text = "Sunucu Sayısı: ${bot.guildCount} · Ping: ${bot.pingMs?.let { "$it ms" } ?: "-"}", style = MaterialTheme.typography.bodyMedium, color = SyCordTextSecondary)
            }

            SyCordCard {
                Text(text = "Kullanıcı Adını Güncelle", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Bot kullanıcı adı") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.updateBotProfile(username) },
                    enabled = username.length >= 2 && !state.isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = SyCordPrimary, contentColor = SyCordWhite),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Profili Kaydet")
                }
            }
        }
    }
}
