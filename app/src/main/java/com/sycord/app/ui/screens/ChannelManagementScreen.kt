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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.sycord.app.data.model.ChannelDto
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
fun ChannelManagementScreen(
    state: SyCordUiState,
    viewModel: SyCordViewModel,
    onBack: () -> Unit
) {
    var newName by remember { mutableStateOf("") }
    var newType by remember { mutableStateOf(0) }
    var renameTarget by remember { mutableStateOf<ChannelDto?>(null) }
    var renameValue by remember { mutableStateOf("") }
    var permTarget by remember { mutableStateOf<ChannelDto?>(null) }
    var permRoleId by remember { mutableStateOf("") }
    var permAllow by remember { mutableStateOf("0") }
    var permDeny by remember { mutableStateOf("0") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SyCordBackground)
    ) {
        SyCordTopHeader(
            title = "Kanal Yönetimi",
            subtitle = state.selectedGuild?.name ?: "Sunucu seçin",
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SyCordCard {
                    Text(text = "Yeni Kanal Oluştur", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Kanal adı") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = newType == 0, onClick = { newType = 0 }, label = { Text("Metin") })
                        FilterChip(selected = newType == 2, onClick = { newType = 2 }, label = { Text("Ses") })
                        FilterChip(selected = newType == 4, onClick = { newType = 4 }, label = { Text("Kategori") })
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (newName.isNotBlank()) {
                                viewModel.createChannel(newName, newType, null)
                                newName = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SyCordPrimary, contentColor = SyCordWhite),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Kanal Ekle")
                    }
                }
            }

            items(state.channels, key = { it.id }) { channel ->
                val typeLabel = when (channel.type) {
                    4 -> "Kategori"
                    2 -> "Ses"
                    else -> "Metin"
                }
                SyCordCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = channel.name, style = MaterialTheme.typography.titleMedium)
                            Text(text = "$typeLabel · ${channel.permissionOverwrites.size} izin kuralı", style = MaterialTheme.typography.bodyMedium, color = SyCordTextSecondary)
                        }
                        IconButton(onClick = {
                            permTarget = channel
                            permRoleId = state.roles.firstOrNull()?.id.orEmpty()
                        }) {
                            Icon(imageVector = Icons.Rounded.Lock, contentDescription = "İzinler", tint = SyCordPrimary)
                        }
                        IconButton(onClick = {
                            renameTarget = channel
                            renameValue = channel.name
                        }) {
                            Icon(imageVector = Icons.Rounded.Edit, contentDescription = "Yeniden adlandır", tint = SyCordTextSecondary)
                        }
                        IconButton(onClick = { viewModel.deleteChannel(channel.id) }) {
                            Icon(imageVector = Icons.Rounded.DeleteOutline, contentDescription = "Sil", tint = SyCordDanger)
                        }
                    }
                }
            }
        }
    }

    val activeRenameTarget = renameTarget
    if (activeRenameTarget != null) {
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Kanal Adını Değiştir") },
            text = {
                OutlinedTextField(value = renameValue, onValueChange = { renameValue = it }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.renameChannel(activeRenameTarget.id, renameValue)
                    renameTarget = null
                }) { Text("Kaydet", color = SyCordPrimary) }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("İptal") }
            }
        )
    }

    val activePermTarget = permTarget
    if (activePermTarget != null) {
        AlertDialog(
            onDismissRequest = { permTarget = null },
            title = { Text("Kanal İzni Düzenle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = permRoleId, onValueChange = { permRoleId = it }, label = { Text("Rol ID") }, singleLine = true)
                    OutlinedTextField(value = permAllow, onValueChange = { permAllow = it }, label = { Text("Allow Bitfield") }, singleLine = true)
                    OutlinedTextField(value = permDeny, onValueChange = { permDeny = it }, label = { Text("Deny Bitfield") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateChannelPermission(activePermTarget.id, permRoleId.trim(), 0, permAllow.trim(), permDeny.trim())
                    permTarget = null
                }) { Text("Uygula", color = SyCordPrimary) }
            },
            dismissButton = {
                TextButton(onClick = { permTarget = null }) { Text("İptal") }
            }
        )
    }
}
