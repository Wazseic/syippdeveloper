package com.sycord.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sycord.app.data.model.RoleDto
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
fun RolesScreen(
    state: SyCordUiState,
    viewModel: SyCordViewModel,
    onBack: () -> Unit
) {
    var roleName by remember { mutableStateOf("") }
    var roleColor by remember { mutableStateOf("#6838F5") }
    var rolePerms by remember { mutableStateOf("0") }
    var editingRole by remember { mutableStateOf<RoleDto?>(null) }
    var editingPerms by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SyCordBackground)
    ) {
        SyCordTopHeader(
            title = "Rol ve İzinler",
            subtitle = "${state.roles.size} rol · ${state.selectedGuild?.name.orEmpty()}",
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
                    Text(text = "Yeni Rol Oluştur", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = roleName,
                        onValueChange = { roleName = it },
                        label = { Text("Rol adı") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = roleColor,
                            onValueChange = { roleColor = it },
                            label = { Text("Renk (#HEX)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = rolePerms,
                            onValueChange = { rolePerms = it },
                            label = { Text("İzin bitfield") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (roleName.isNotBlank()) {
                                viewModel.createRole(roleName, roleColor.trim(), rolePerms.trim().ifBlank { "0" })
                                roleName = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SyCordPrimary, contentColor = SyCordWhite),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Rol Oluştur")
                    }
                }
            }

            items(state.roles, key = { it.id }) { role ->
                val parsedColor = runCatching { Color(android.graphics.Color.parseColor(role.color)) }
                    .getOrDefault(SyCordPrimary)
                SyCordCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(parsedColor)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = role.name, style = MaterialTheme.typography.titleMedium)
                            Text(text = "İzinler: ${role.permissions}", style = MaterialTheme.typography.bodyMedium, color = SyCordTextSecondary)
                        }
                        if (!role.managed) {
                            IconButton(onClick = {
                                editingRole = role
                                editingPerms = role.permissions
                            }) {
                                Icon(imageVector = Icons.Rounded.Security, contentDescription = "İzin düzenle", tint = SyCordPrimary)
                            }
                            if (role.name != "@everyone") {
                                IconButton(onClick = { viewModel.deleteRole(role.id) }) {
                                    Icon(imageVector = Icons.Rounded.DeleteOutline, contentDescription = "Rolü sil", tint = SyCordDanger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingRole != null) {
        AlertDialog(
            onDismissRequest = { editingRole = null },
            title = { Text("${editingRole!!.name} İzinleri") },
            text = {
                OutlinedTextField(
                    value = editingPerms,
                    onValueChange = { editingPerms = it },
                    label = { Text("Discord İzin Bitfield") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateRolePermissions(editingRole!!.id, editingPerms.trim())
                    editingRole = null
                }) { Text("Güncelle", color = SyCordPrimary) }
            },
            dismissButton = {
                TextButton(onClick = { editingRole = null }) { Text("İptal") }
            }
        )
    }
}
