package com.sycord.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sycord.app.ui.components.ConnectionStatusBanner
import com.sycord.app.ui.components.EmptyPlaceholder
import com.sycord.app.ui.components.GuildSidebarRail
import com.sycord.app.ui.components.StatusBanner
import com.sycord.app.ui.navigation.Routes
import com.sycord.app.ui.state.SyCordUiState
import com.sycord.app.ui.state.SyCordViewModel
import com.sycord.app.ui.theme.SyCordBackground
import com.sycord.app.ui.theme.SyCordBorder
import com.sycord.app.ui.theme.SyCordPrimary
import com.sycord.app.ui.theme.SyCordPrimarySoft
import com.sycord.app.ui.theme.SyCordTextPrimary
import com.sycord.app.ui.theme.SyCordTextSecondary
import com.sycord.app.ui.theme.SyCordWhite

@Composable
fun ChannelsScreen(
    state: SyCordUiState,
    viewModel: SyCordViewModel,
    onOpenChannel: () -> Unit,
    onNavigate: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(SyCordBackground)
    ) {
        GuildSidebarRail(
            guilds = state.guilds,
            selectedGuildId = state.selectedGuildId,
            onGuildClick = { viewModel.selectGuild(it) },
            onMultiBotClick = { onNavigate(Routes.MULTI_BOT) }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Surface(color = SyCordWhite) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.selectedGuild?.name ?: "SyCord Çalışma Alanı",
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = state.activeBot?.username?.let { "$it · ${state.activeBot?.status}" }
                                    ?: "Henüz bot seçilmedi",
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onNavigate(Routes.RATE_LIMITS) }) {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = "Rate Limit",
                                tint = if (state.activeRateLimits.isNotEmpty()) SyCordPrimary else SyCordTextSecondary
                            )
                        }
                        IconButton(onClick = { onNavigate(Routes.SETTINGS) }) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Ayarlar",
                                tint = SyCordTextSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickActionButton("Üyeler", Icons.Rounded.Group, Modifier.weight(1f)) {
                            onNavigate(Routes.MEMBERS)
                        }
                        QuickActionButton("Roller", Icons.Rounded.AdminPanelSettings, Modifier.weight(1f)) {
                            onNavigate(Routes.ROLES)
                        }
                        QuickActionButton("Kanallar", Icons.Rounded.Tune, Modifier.weight(1f)) {
                            onNavigate(Routes.CHANNEL_MANAGE)
                        }
                        QuickActionButton("DM", Icons.Rounded.ChatBubbleOutline, Modifier.weight(1f)) {
                            onNavigate(Routes.DMS)
                        }
                    }
                    HorizontalDivider(color = SyCordBorder)
                }
            }

            ConnectionStatusBanner(
                wsConnected = state.wsConnected,
                wsReconnecting = state.wsReconnecting
            )

            StatusBanner(
                errorMessage = state.errorMessage,
                statusMessage = state.statusMessage,
                onDismiss = { viewModel.clearBanner() }
            )

            if (state.bots.isEmpty()) {
                EmptyPlaceholder(
                    title = "Bağlı bot bulunamadı",
                    description = "Sol üstteki bot simgesinden yeni bir Discord botu ekleyerek başlayın."
                )
            } else if (state.channels.isEmpty()) {
                EmptyPlaceholder(
                    title = "Kanal listesi boş",
                    description = "Sol şeritten bir sunucu seçtiğinizde kategoriler ve kanallar burada görünür."
                )
            } else {
                val categoryMap = state.categories.associateBy { it.id }
                val grouped = state.channels
                    .filter { it.type != 4 }
                    .groupBy { it.parentId }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    grouped.forEach { (parentId, itemsInGroup) ->
                        val catName = if (parentId != null) categoryMap[parentId]?.name ?: "Kategorisiz" else "Genel"
                        item(key = "cat-${parentId ?: "none"}") {
                            Text(
                                text = catName,
                                style = MaterialTheme.typography.labelMedium,
                                color = SyCordTextSecondary,
                                modifier = Modifier.padding(top = 10.dp, bottom = 4.dp, start = 6.dp)
                            )
                        }
                        items(itemsInGroup, key = { it.id }) { channel ->
                            val isVoice = channel.type == 2 || channel.type == 13
                            val isSelected = channel.id == state.selectedChannelId
                            val isAccessible = channel.accessible
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) SyCordPrimarySoft else SyCordWhite)
                                    .clickable(enabled = isAccessible) {
                                        viewModel.selectChannel(channel.id)
                                        onOpenChannel()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when {
                                        !isAccessible -> Icons.Rounded.Lock
                                        isVoice -> Icons.Rounded.VolumeUp
                                        else -> Icons.Rounded.Tag
                                    },
                                    contentDescription = if (isAccessible) null else "Erişim yok",
                                    tint = when {
                                        !isAccessible -> SyCordTextSecondary.copy(alpha = 0.6f)
                                        isSelected -> SyCordPrimary
                                        else -> SyCordTextSecondary
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = channel.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = when {
                                        !isAccessible -> SyCordTextSecondary
                                        isSelected -> SyCordPrimary
                                        else -> SyCordTextPrimary
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!isAccessible) {
                                    Text(
                                        text = "İzin yok",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SyCordTextSecondary
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickActionButton("Bot Profili", Icons.Rounded.ManageAccounts, Modifier.weight(1f)) {
                                onNavigate(Routes.BOT_PROFILE)
                            }
                            QuickActionButton("Durum Ayarları", Icons.Rounded.Speed, Modifier.weight(1f)) {
                                onNavigate(Routes.BOT_PRESENCE)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() },
        color = SyCordBackground,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = SyCordTextPrimary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}
