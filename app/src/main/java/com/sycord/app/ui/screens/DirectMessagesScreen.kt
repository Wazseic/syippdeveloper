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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
fun DirectMessagesScreen(
    state: SyCordUiState,
    viewModel: SyCordViewModel,
    onBack: () -> Unit
) {
    var recipientId by remember { mutableStateOf("") }
    var draft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SyCordBackground)
    ) {
        SyCordTopHeader(
            title = "Direkt Mesajlar",
            subtitle = state.selectedDmChannel?.recipientUsername ?: "Kullanıcı ID ile DM açın",
            onBack = onBack
        )

        StatusBanner(
            errorMessage = state.errorMessage,
            statusMessage = state.statusMessage,
            onDismiss = { viewModel.clearBanner() }
        )

        SyCordCard(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = recipientId,
                    onValueChange = { recipientId = it },
                    label = { Text("Kullanıcı Snowflake ID") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (recipientId.isNotBlank()) {
                            viewModel.openDmChannel(recipientId)
                            recipientId = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SyCordPrimary, contentColor = SyCordWhite),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Aç")
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (state.selectedDmChannelId == null) {
                if (state.dmChannels.isEmpty()) {
                    item {
                        EmptyPlaceholder(title = "Açık DM yok", description = "Yukarıdan bir kullanıcı ID girerek yeni DM kanalı başlatabilirsiniz.")
                    }
                } else {
                    items(state.dmChannels, key = { it.id }) { dm ->
                        SyCordCard(modifier = Modifier.clickable { viewModel.loadDmMessages(dm.id) }) {
                            Text(text = dm.recipientUsername, style = MaterialTheme.typography.titleMedium)
                            Text(text = "ID: ${dm.recipientId}", style = MaterialTheme.typography.bodyMedium, color = SyCordTextSecondary)
                        }
                    }
                }
            } else {
                item(key = "dm_back_to_list") {
                    TextButton(onClick = { viewModel.clearSelectedDm() }) {
                        Text("← Tüm DM'ler", color = SyCordPrimary)
                    }
                }
                items(state.dmMessages, key = { it.id }) { msg ->
                    SyCordCard {
                        Text(text = msg.author.username, style = MaterialTheme.typography.labelMedium, color = SyCordPrimary)
                        Spacer(modifier = Modifier.height(2.dp))
                        if (msg.contentRestricted && msg.content.isBlank()) {
                            Text(
                                text = "Mesaj içeriği kısıtlı (Message Content Intent kapalı).",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SyCordTextSecondary
                            )
                        } else {
                            Text(text = msg.content, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }

        if (state.selectedDmChannelId != null) {
            Surface(color = SyCordWhite) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("DM mesajı...") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(color = SyCordPrimary, shape = RoundedCornerShape(12.dp)) {
                        IconButton(
                            onClick = {
                                if (draft.isNotBlank()) {
                                    viewModel.sendDmMessage(draft)
                                    draft = ""
                                }
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(imageVector = Icons.Rounded.Send, contentDescription = "Gönder", tint = SyCordWhite)
                        }
                    }
                }
            }
        }
    }
}
