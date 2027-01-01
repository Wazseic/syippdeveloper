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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sycord.app.data.model.MessageDto
import com.sycord.app.ui.components.ConnectionStatusBanner
import com.sycord.app.ui.components.EmptyPlaceholder
import com.sycord.app.ui.components.StatusBanner
import com.sycord.app.ui.components.SyCordCard
import com.sycord.app.ui.components.SyCordTopHeader
import com.sycord.app.ui.state.SyCordUiState
import com.sycord.app.ui.state.SyCordViewModel
import com.sycord.app.ui.theme.SyCordBackground
import com.sycord.app.ui.theme.SyCordBorder
import com.sycord.app.ui.theme.SyCordDanger
import com.sycord.app.ui.theme.SyCordPrimary
import com.sycord.app.ui.theme.SyCordTextSecondary
import com.sycord.app.ui.theme.SyCordWhite

@Composable
fun ChatScreen(
    state: SyCordUiState,
    viewModel: SyCordViewModel,
    onBack: () -> Unit,
    onOpenMembers: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    var editingMessage by remember { mutableStateOf<MessageDto?>(null) }
    var editDraft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SyCordBackground)
    ) {
        SyCordTopHeader(
            title = "#${state.selectedChannel?.name ?: "kanal"}",
            subtitle = state.selectedChannel?.topic ?: state.selectedGuild?.name,
            onBack = onBack,
            actions = {
                IconButton(onClick = onOpenMembers) {
                    Icon(imageVector = Icons.Rounded.Group, contentDescription = "Üyeler", tint = SyCordTextSecondary)
                }
            }
        )

        ConnectionStatusBanner(
            wsConnected = state.wsConnected,
            wsReconnecting = state.wsReconnecting
        )

        StatusBanner(
            errorMessage = state.errorMessage,
            statusMessage = state.statusMessage,
            onDismiss = { viewModel.clearBanner() }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (state.messages.isNotEmpty()) {
                item {
                    TextButton(onClick = { viewModel.loadOlderMessages() }) {
                        Text("Önceki mesajları yükle", color = SyCordPrimary)
                    }
                }
            } else {
                item {
                    EmptyPlaceholder(
                        title = "Henüz mesaj yok",
                        description = "Bu kanalda ilk mesajı gönderebilirsiniz."
                    )
                }
            }

            items(state.messages, key = { it.id }) { message ->
                SyCordCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = message.author.globalName ?: message.author.username,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        if (message.author.id == state.activeBot?.discordId) {
                            IconButton(
                                onClick = {
                                    editingMessage = message
                                    editDraft = message.content
                                },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Düzenle",
                                    tint = SyCordTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { viewModel.deleteMessage(message.id) },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Sil",
                                tint = SyCordDanger,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    if (message.contentRestricted && message.content.isBlank()) {
                        Text(
                            text = "Mesaj içeriği kısıtlı (Discord Developer Portal'da Message Content Intent etkin değil).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SyCordTextSecondary
                        )
                    } else {
                        Text(text = message.content, style = MaterialTheme.typography.bodyLarge)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = buildString {
                            append(message.timestamp.take(16).replace("T", " "))
                            if (message.editedTimestamp != null) append(" · düzenlendi")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = SyCordTextSecondary
                    )
                }
            }
        }

        Surface(color = SyCordWhite) {
            Column {
                HorizontalDivider(color = SyCordBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Mesaj yazın...") },
                        maxLines = 4,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = SyCordPrimary,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        IconButton(
                            onClick = {
                                val text = draft.trim()
                                if (text.isNotEmpty()) {
                                    viewModel.sendMessage(text)
                                    draft = ""
                                }
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Send,
                                contentDescription = "Gönder",
                                tint = SyCordWhite
                            )
                        }
                    }
                }
            }
        }
    }

    val activeMessage = editingMessage
    if (activeMessage != null) {
        AlertDialog(
            onDismissRequest = { editingMessage = null },
            title = { Text("Mesajı Düzenle") },
            text = {
                OutlinedTextField(
                    value = editDraft,
                    onValueChange = { editDraft = it },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.editMessage(activeMessage.id, editDraft)
                        editingMessage = null
                    }
                ) {
                    Text("Kaydet", color = SyCordPrimary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingMessage = null }) {
                    Text("İptal")
                }
            }
        )
    }
}
