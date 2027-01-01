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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import com.sycord.app.R
import com.sycord.app.ui.components.StatusBanner
import com.sycord.app.ui.components.SyCordCard
import com.sycord.app.ui.state.SyCordUiState
import com.sycord.app.ui.state.SyCordViewModel
import com.sycord.app.ui.theme.SyCordBackground
import com.sycord.app.ui.theme.SyCordPrimary
import com.sycord.app.ui.theme.SyCordTextSecondary
import com.sycord.app.ui.theme.SyCordWhite

@Composable
fun HomeConnectScreen(
    state: SyCordUiState,
    viewModel: SyCordViewModel,
    onAuthenticated: () -> Unit
) {
    var serverUrl by remember { mutableStateOf(state.serverUrl) }
    var apiKey by remember { mutableStateOf(state.apiKey) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isSetupMode by remember { mutableStateOf(!state.isServerInitialized) }

    LaunchedEffect(state.isServerInitialized) {
        isSetupMode = !state.isServerInitialized
    }

    LaunchedEffect(state.isAuthenticated) {
        if (state.isAuthenticated) {
            onAuthenticated()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SyCordBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_sycord_logo),
                contentDescription = "SyCord",
                modifier = Modifier.size(44.dp)
            )
            Column {
                Text(text = "SyCord", style = MaterialTheme.typography.headlineMedium)
                Text(text = "Güvenli Bot Yönetim Platformu", style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        StatusBanner(
            errorMessage = state.errorMessage,
            statusMessage = state.statusMessage,
            onDismiss = { viewModel.clearBanner() }
        )

        SyCordCard {
            Text(
                text = if (isSetupMode) "İlk Yönetici Kurulumu" else "Sunucuya Bağlan",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Bağlantı bilgileriniz cihazda Android Keystore (AES-256-GCM) ile şifrelenir.",
                style = MaterialTheme.typography.bodyMedium,
                color = SyCordTextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = serverUrl,
                onValueChange = { serverUrl = it },
                label = { Text("SyCord Server HTTPS Adresi") },
                placeholder = { Text("https://api.sunucunuz.com") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                label = { Text("API Anahtarı (x-api-key)") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Kullanıcı Adı") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Parola") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    viewModel.authenticate(serverUrl, apiKey, username, password, isSetupMode)
                },
                enabled = !state.isLoading && serverUrl.isNotBlank() && apiKey.isNotBlank() && username.isNotBlank() && password.length >= 8,
                colors = ButtonDefaults.buttonColors(containerColor = SyCordPrimary, contentColor = SyCordWhite),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = SyCordWhite, strokeWidth = 2.dp)
                } else {
                    Text(
                        text = if (isSetupMode) "Yönetici Hesabı Oluştur" else "Giriş Yap ve Bağlan",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = { isSetupMode = !isSetupMode },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = if (isSetupMode) "Zaten hesabım var, giriş yap" else "İlk kurulum yapıyorum",
                    color = SyCordPrimary
                )
            }
        }
    }
}
