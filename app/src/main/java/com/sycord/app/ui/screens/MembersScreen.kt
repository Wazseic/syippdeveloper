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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.sycord.app.ui.theme.SyCordTextSecondary

@Composable
fun MembersScreen(
    state: SyCordUiState,
    viewModel: SyCordViewModel,
    onBack: () -> Unit,
    onOpenMember: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = state.members.filter {
        val q = search.trim().lowercase()
        q.isEmpty() || it.username.lowercase().contains(q) || (it.nick?.lowercase()?.contains(q) == true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SyCordBackground)
    ) {
        SyCordTopHeader(
            title = "Üye Listesi",
            subtitle = "${state.members.size} üye · ${state.selectedGuild?.name.orEmpty()}",
            onBack = onBack
        )

        StatusBanner(
            errorMessage = state.errorMessage,
            statusMessage = state.statusMessage,
            onDismiss = { viewModel.clearBanner() }
        )

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Üye ara...") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )

        if (filtered.isEmpty()) {
            EmptyPlaceholder(
                title = "Üye bulunamadı",
                description = "Arama ölçütünü değiştirin veya sunucunun üye intent iznini kontrol edin."
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { member ->
                    SyCordCard(
                        modifier = Modifier.clickable {
                            viewModel.selectMember(member)
                            onOpenMember()
                        }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = member.nick ?: member.globalName ?: member.username,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "@${member.username} · ${member.roles.size} rol${if (member.bot) " · Bot" else ""}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SyCordTextSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Üyeyi yönet",
                                tint = SyCordTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
