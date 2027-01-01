package com.sycord.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.sycord.app.ui.components.StatusBanner
import com.sycord.app.ui.components.SyCordCard
import com.sycord.app.ui.components.SyCordTopHeader
import com.sycord.app.ui.state.SyCordUiState
import com.sycord.app.ui.state.SyCordViewModel
import com.sycord.app.ui.theme.SyCordBackground
import com.sycord.app.ui.theme.SyCordDanger
import com.sycord.app.ui.theme.SyCordPrimary
import com.sycord.app.ui.theme.SyCordSuccess
import com.sycord.app.ui.theme.SyCordTextSecondary
import com.sycord.app.ui.theme.SyCordWhite

@Composable
fun MultiBotScreen(
    state: SyCordUiState,
    viewModel: SyCordViewModel,
    onBack: () -> Unit,
    onOpenWorkspace: () -> Unit
) {
    var label by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    var autoConnect by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SyCordBackground)
    ) {
        SyCordTopHeader(
            title = "Çoklu Bot Yönetimi",
            subtitle = "${state.bots.size} kayıtlı bot",
            onBack = onBack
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SyCordCard {
                    Text(text = "Yeni Bot Ekle", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Bot tokenı sunucuda AES-256-GCM ile şifrelenerek saklanır, loglara yazılmaz.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SyCordTextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text("Bot etiketi") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = token,
                        onValueChange = { token = it },
                        label = { Text("Discord Bot Token") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Otomatik bağlan", modifier = Modifier.weight(1f))
                        Switch(checked = autoConnect, onCheckedChange = { autoConnect = it })
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (token.isNotBlank()) {
                                    viewModel.validateBotToken(token)
                                }
                            },
                            enabled = !state.isLoading && token.length >= 30,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Token Doğrula")
                        }
                        Button(
                            onClick = {
                                if (label.isNotBlank() && token.isNotBlank()) {
                                    viewModel.addBot(label, token, autoConnect)
                                    label = ""
                                    token = ""
                                }
                            },
                            enabled = !state.isLoading && label.isNotBlank() && token.length >= 30,
                            colors = ButtonDefaults.buttonColors(containerColor = SyCordPrimary, contentColor = SyCordWhite),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Botu Ekle")
                        }
                    }
                    state.validatedBotPreview?.let { preview ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Doğrulanan bot: ${preview.username} (ID: ${preview.discordId})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SyCordSuccess
                        )
                    }
                }
            }

            items(state.bots, key = { it.id }) { bot ->
                val isSelected = bot.id == state.activeBotId
                SyCordCard(
                    modifier = Modifier.clickable {
                        viewModel.selectBot(bot.id)
                        onOpenWorkspace()
                    }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${bot.label}${if (isSelected) " · Aktif" else ""}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${bot.username} · ${bot.guildCount} sunucu · ${bot.status}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (bot.status == "connected") SyCordSuccess else SyCordTextSecondary
                            )
                            if (!bot.messageContentEnabled) {
                                Text(
                                    text = "Message Content Intent kapalı (içerikler kısıtlı olabilir)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SyCordTextSecondary
                                )
                            }
                        }
                        IconButton(onClick = { viewModel.deleteBot(bot.id) }) {
                            Icon(imageVector = Icons.Rounded.DeleteOutline, contentDescription = "Botu sil", tint = SyCordDanger)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { viewModel.toggleBotConnection(bot) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (bot.status == "connected") "Bağlantıyı Kes" else "Bağlan")
                    }
                }
            }
        }
    }
}
