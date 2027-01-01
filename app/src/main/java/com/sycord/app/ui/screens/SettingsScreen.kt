package com.sycord.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.sycord.app.ui.theme.SyCordTextSecondary
import com.sycord.app.ui.theme.SyCordWhite

@Composable
fun SettingsScreen(
    state: SyCordUiState,
    viewModel: SyCordViewModel,
    onBack: () -> Unit,
    onLoggedOut: () -> Unit
) {
    var serverUrl by remember { mutableStateOf(state.serverUrl) }
    var apiKey by remember { mutableStateOf(state.apiKey) }

    LaunchedEffect(state.currentUser?.role) {
        if (state.currentUser?.role == "admin") {
            viewModel.loadBackups()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SyCordBackground)
    ) {
        SyCordTopHeader(
            title = "Uygulama Ayarları",
            subtitle = state.currentUser?.let { "${it.username} (${it.role})" },
            onBack = onBack
        )

        StatusBanner(
            errorMessage = state.errorMessage,
            statusMessage = state.statusMessage,
            onDismiss = { viewModel.clearBanner() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SyCordCard {
                Text(text = "Sunucu Bağlantısı", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = serverUrl,
                    onValueChange = { serverUrl = it },
                    label = { Text("HTTPS Sunucu Adresi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("API Anahtarı") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.saveConnectionSettings(serverUrl, apiKey) },
                    colors = ButtonDefaults.buttonColors(containerColor = SyCordPrimary, contentColor = SyCordWhite),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ayarları Kaydet")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { viewModel.testServerHealth() },
                    enabled = !state.isLoading,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sunucu Bağlantısını Test Et")
                }
            }

            SyCordCard {
                Text(text = "Güvenlik ve Canlı Bağlantı", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Depolama: Android Keystore (AES-256-GCM)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SyCordTextSecondary
                )
                Text(
                    text = when {
                        state.wsConnected -> "WebSocket: Bağlı (başlık doğrulamalı)"
                        state.wsReconnecting -> "WebSocket: Yeniden bağlanılıyor..."
                        else -> "WebSocket: Kapalı"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = SyCordTextSecondary
                )
            }

            if (state.currentUser?.role == "admin") {
                SyCordCard {
                    Text(text = "Sunucu Yedekleme", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Kayıtlı yedek sayısı: ${state.backups.size}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SyCordTextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { viewModel.createBackup() },
                        enabled = !state.isLoading,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Anlık Yedek Oluştur")
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    viewModel.logout()
                    onLoggedOut()
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SyCordDanger),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Oturumu Kapat")
            }
        }
    }
}
