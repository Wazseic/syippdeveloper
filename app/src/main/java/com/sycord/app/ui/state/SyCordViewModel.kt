package com.sycord.app.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.sycord.app.data.model.AuditEntryDto
import com.sycord.app.data.model.BackupInfoDto
import com.sycord.app.data.model.BotDto
import com.sycord.app.data.model.BotIdentityDto
import com.sycord.app.data.model.ChannelDto
import com.sycord.app.data.model.DirectMessageChannelDto
import com.sycord.app.data.model.GuildDetailDto
import com.sycord.app.data.model.GuildSummaryDto
import com.sycord.app.data.model.MemberDto
import com.sycord.app.data.model.MessageDto
import com.sycord.app.data.model.PermissionOverwriteDto
import com.sycord.app.data.model.RateLimitEntryDto
import com.sycord.app.data.model.RoleDto
import com.sycord.app.data.model.UserDto
import com.sycord.app.data.network.NetworkClient
import com.sycord.app.data.network.SyCordWebSocketClient
import com.sycord.app.data.repository.SyCordRepository
import com.sycord.app.data.security.EncryptedTokenStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

data class SyCordUiState(
    val serverUrl: String = "",
    val apiKey: String = "",
    val isAuthenticated: Boolean = false,
    val isServerInitialized: Boolean = true,
    val currentUser: UserDto? = null,
    val wsConnected: Boolean = false,
    val wsReconnecting: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val statusMessage: String? = null,
    val bots: List<BotDto> = emptyList(),
    val activeBotId: String? = null,
    val validatedBotPreview: BotIdentityDto? = null,
    val guilds: List<GuildSummaryDto> = emptyList(),
    val selectedGuildId: String? = null,
    val selectedGuildDetail: GuildDetailDto? = null,
    val channels: List<ChannelDto> = emptyList(),
    val categories: List<ChannelDto> = emptyList(),
    val selectedChannelId: String? = null,
    val messages: List<MessageDto> = emptyList(),
    val roles: List<RoleDto> = emptyList(),
    val members: List<MemberDto> = emptyList(),
    val selectedMember: MemberDto? = null,
    val dmChannels: List<DirectMessageChannelDto> = emptyList(),
    val selectedDmChannelId: String? = null,
    val dmMessages: List<MessageDto> = emptyList(),
    val activeRateLimits: List<RateLimitEntryDto> = emptyList(),
    val rateLimitHistory: List<RateLimitEntryDto> = emptyList(),
    val pendingQueueCount: Int = 0,
    val globalRateLimitResetAtMs: Long = 0L,
    val backups: List<BackupInfoDto> = emptyList(),
    val auditEntries: List<AuditEntryDto> = emptyList()
) {
    val activeBot: BotDto? get() = bots.find { it.id == activeBotId } ?: bots.firstOrNull()
    val selectedGuild: GuildSummaryDto? get() = guilds.find { it.id == selectedGuildId }
    val selectedChannel: ChannelDto? get() = channels.find { it.id == selectedChannelId }
    val selectedDmChannel: DirectMessageChannelDto? get() = dmChannels.find { it.id == selectedDmChannelId }
}

class SyCordViewModel(private val tokenStore: EncryptedTokenStore) : ViewModel() {
    private val unauthorizedHandled = AtomicBoolean(false)
    private val networkClient = NetworkClient(tokenStore) {
        if (unauthorizedHandled.compareAndSet(false, true)) {
            viewModelScope.launch {
                forceClearSession("Oturum süresi doldu. Lütfen yeniden giriş yapın.")
            }
        }
    }
    private val repository = SyCordRepository(networkClient)
    private val wsClient = SyCordWebSocketClient(tokenStore, networkClient.createOkHttpClient())
    private val gson = Gson()

    private val _uiState = MutableStateFlow(
        SyCordUiState(
            serverUrl = tokenStore.getServerUrl(),
            apiKey = tokenStore.getApiKey(),
            isAuthenticated = !tokenStore.getJwtToken().isNullOrBlank(),
            activeBotId = tokenStore.getActiveBotId()
        )
    )
    val uiState: StateFlow<SyCordUiState> = _uiState.asStateFlow()

    init {
        if (_uiState.value.serverUrl.isNotBlank() && _uiState.value.isAuthenticated) {
            restoreSession()
        }
    }

    fun clearBanner() {
        _uiState.update { it.copy(errorMessage = null, statusMessage = null) }
    }

    fun saveConnectionSettings(serverUrl: String, apiKey: String) {
        tokenStore.saveServerUrl(serverUrl)
        tokenStore.saveApiKey(apiKey)
        networkClient.invalidate()
        _uiState.update {
            it.copy(
                serverUrl = serverUrl.trim().trimEnd('/'),
                apiKey = apiKey.trim(),
                errorMessage = null,
                statusMessage = "Bağlantı ayarları güvenli olarak kaydedildi."
            )
        }
        checkServerStatus()
    }

    fun checkServerStatus() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getAuthStatus()
                .onSuccess { status ->
                    _uiState.update { it.copy(isLoading = false, isServerInitialized = status.initialized) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    private fun restoreSession() {
        viewModelScope.launch {
            repository.getCurrentUser()
                .onSuccess { user ->
                    unauthorizedHandled.set(false)
                    _uiState.update { it.copy(currentUser = user, isAuthenticated = true) }
                    connectWebSocket()
                    refreshBots()
                    refreshRateLimits()
                }
                .onFailure {
                    tokenStore.clearSession()
                    _uiState.update { it.copy(isAuthenticated = false, currentUser = null) }
                }
        }
    }

    fun authenticate(serverUrl: String, apiKey: String, username: String, password: String, isSetup: Boolean) {
        viewModelScope.launch {
            tokenStore.saveServerUrl(serverUrl)
            tokenStore.saveApiKey(apiKey)
            networkClient.invalidate()
            _uiState.update {
                it.copy(
                    serverUrl = serverUrl.trim().trimEnd('/'),
                    apiKey = apiKey.trim(),
                    isLoading = true,
                    errorMessage = null
                )
            }
            val result = if (isSetup) {
                repository.setupAdmin(username, password)
            } else {
                repository.login(username, password)
            }
            result
                .onSuccess { auth ->
                    unauthorizedHandled.set(false)
                    tokenStore.saveJwtToken(auth.token)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            isServerInitialized = true,
                            currentUser = auth.user,
                            statusMessage = "Oturum açıldı."
                        )
                    }
                    connectWebSocket()
                    refreshBots()
                    refreshRateLimits()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    private fun forceClearSession(message: String? = null) {
        wsClient.disconnect()
        tokenStore.clearSession()
        networkClient.invalidate()
        _uiState.value = SyCordUiState(
            serverUrl = tokenStore.getServerUrl(),
            apiKey = tokenStore.getApiKey(),
            errorMessage = message
        )
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            forceClearSession(null)
        }
    }

    fun testServerHealth() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getHealth()
                .onSuccess { health ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            statusMessage = "Sunucu aktif (${health.botCount} bot, ${health.uptimeSeconds} sn çalışma)."
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun createBackup() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.createBackup()
                .onSuccess { backup ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            backups = listOf(backup) + it.backups,
                            statusMessage = "Yedek oluşturuldu: ${backup.fileName}"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun loadBackups() {
        if (_uiState.value.currentUser?.role != "admin") return
        viewModelScope.launch {
            repository.listBackups()
                .onSuccess { backups -> _uiState.update { it.copy(backups = backups) } }
        }
    }

    fun validateBotToken(token: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, validatedBotPreview = null) }
            repository.validateBotToken(token.trim())
                .onSuccess { res ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            validatedBotPreview = res.bot,
                            statusMessage = "Token geçerli: ${res.bot.username}"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    private fun connectWebSocket() {
        wsClient.connect(
            onStateChange = { connected, reconnecting ->
                _uiState.update { it.copy(wsConnected = connected, wsReconnecting = reconnecting) }
            },
            onEvent = { envelope ->
                when (envelope.event) {
                    "bot:status" -> {
                        val updated = runCatching { gson.fromJson(envelope.payload, BotDto::class.java) }.getOrNull()
                        if (updated != null) {
                            _uiState.update { state ->
                                val list = state.bots.map { if (it.id == updated.id) updated else it }
                                state.copy(bots = list)
                            }
                        }
                    }
                    "message:create" -> {
                        val channelId = envelope.payload?.get("channelId")?.asString
                        val messageObj = envelope.payload?.getAsJsonObject("message")
                        if (channelId != null && messageObj != null) {
                            val msg = runCatching { gson.fromJson(messageObj, MessageDto::class.java) }.getOrNull()
                            if (msg != null) {
                                _uiState.update { state ->
                                    val nextMessages = if (channelId == state.selectedChannelId && state.messages.none { it.id == msg.id }) {
                                        state.messages + msg
                                    } else state.messages
                                    val nextDmMessages = if (channelId == state.selectedDmChannelId && state.dmMessages.none { it.id == msg.id }) {
                                        state.dmMessages + msg
                                    } else state.dmMessages
                                    state.copy(messages = nextMessages, dmMessages = nextDmMessages)
                                }
                            }
                        }
                    }
                    "message:update" -> {
                        val channelId = envelope.payload?.get("channelId")?.asString
                        val messageObj = envelope.payload?.getAsJsonObject("message")
                        if (channelId != null && messageObj != null) {
                            val msg = runCatching { gson.fromJson(messageObj, MessageDto::class.java) }.getOrNull()
                            if (msg != null) {
                                _uiState.update { state ->
                                    val nextMessages = if (channelId == state.selectedChannelId) {
                                        state.messages.map { if (it.id == msg.id) msg else it }
                                    } else state.messages
                                    val nextDmMessages = if (channelId == state.selectedDmChannelId) {
                                        state.dmMessages.map { if (it.id == msg.id) msg else it }
                                    } else state.dmMessages
                                    state.copy(messages = nextMessages, dmMessages = nextDmMessages)
                                }
                            }
                        }
                    }
                    "message:delete" -> {
                        val msgId = envelope.payload?.get("messageId")?.asString
                        if (msgId != null) {
                            _uiState.update { state ->
                                state.copy(
                                    messages = state.messages.filterNot { it.id == msgId },
                                    dmMessages = state.dmMessages.filterNot { it.id == msgId }
                                )
                            }
                        }
                    }
                    "guild:update" -> {
                        val botId = envelope.payload?.get("botId")?.asString
                        val activeBotId = _uiState.value.activeBotId
                        if (activeBotId != null && (botId == null || botId == activeBotId)) {
                            loadGuilds(activeBotId)
                        }
                    }
                    "ratelimit:hit" -> {
                        val entry = runCatching { gson.fromJson(envelope.payload, RateLimitEntryDto::class.java) }.getOrNull()
                        if (entry != null) {
                            _uiState.update { state ->
                                state.copy(
                                    activeRateLimits = (listOf(entry) + state.activeRateLimits).distinctBy { it.bucketKey },
                                    rateLimitHistory = (listOf(entry) + state.rateLimitHistory).take(50)
                                )
                            }
                        }
                    }
                    "ratelimit:resolved" -> {
                        refreshRateLimits()
                    }
                }
            }
        )
    }

    fun refreshBots() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.listBots()
                .onSuccess { bots ->
                    val currentId = _uiState.value.activeBotId
                    val nextActive = bots.find { it.id == currentId }?.id ?: bots.firstOrNull()?.id
                    tokenStore.saveActiveBotId(nextActive)
                    _uiState.update { it.copy(isLoading = false, bots = bots, activeBotId = nextActive) }
                    if (nextActive != null) {
                        loadGuilds(nextActive)
                        loadDmChannels(nextActive)
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun selectBot(botId: String) {
        tokenStore.saveActiveBotId(botId)
        _uiState.update {
            it.copy(
                activeBotId = botId,
                guilds = emptyList(),
                selectedGuildId = null,
                channels = emptyList(),
                categories = emptyList(),
                selectedChannelId = null,
                messages = emptyList(),
                members = emptyList(),
                roles = emptyList()
            )
        }
        loadGuilds(botId)
        loadDmChannels(botId)
    }

    fun addBot(label: String, token: String, autoConnect: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.addBot(label, token, autoConnect)
                .onSuccess { bot ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            activeBotId = bot.id,
                            validatedBotPreview = null,
                            statusMessage = "${bot.username} botu şifreli olarak eklendi."
                        )
                    }
                    tokenStore.saveActiveBotId(bot.id)
                    refreshBots()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun toggleBotConnection(bot: BotDto) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (bot.status == "connected") {
                repository.disconnectBot(bot.id)
            } else {
                repository.connectBot(bot.id)
            }
            result
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false) }
                    refreshBots()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun deleteBot(botId: String) {
        viewModelScope.launch {
            repository.deleteBot(botId)
                .onSuccess {
                    _uiState.update { it.copy(statusMessage = "Bot kaldırıldı.") }
                    refreshBots()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message) }
                }
        }
    }

    fun updateBotProfile(username: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.updateBotProfile(botId, username.trim(), null)
                .onSuccess { updated ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            bots = state.bots.map { if (it.id == updated.id) updated else it },
                            statusMessage = "Bot profili güncellendi."
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun updateBotPresence(status: String, activityType: String, activityName: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.updateBotPresence(botId, status, activityType, activityName)
                .onSuccess { updated ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            bots = state.bots.map { if (it.id == updated.id) updated else it },
                            statusMessage = "Bot durumu ve aktivitesi güncellendi."
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun loadGuilds(botId: String) {
        viewModelScope.launch {
            repository.listGuilds(botId)
                .onSuccess { guilds ->
                    val nextGuild = guilds.find { it.id == _uiState.value.selectedGuildId }?.id
                        ?: guilds.firstOrNull()?.id
                    _uiState.update { it.copy(guilds = guilds, selectedGuildId = nextGuild) }
                    if (nextGuild != null) {
                        selectGuild(nextGuild)
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message) }
                }
        }
    }

    fun selectGuild(guildId: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        _uiState.update {
            it.copy(
                selectedGuildId = guildId,
                channels = emptyList(),
                categories = emptyList(),
                selectedChannelId = null,
                messages = emptyList(),
                roles = emptyList(),
                members = emptyList(),
                isLoading = true,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            repository.getGuildDetail(botId, guildId)
                .onSuccess { detail ->
                    if (_uiState.value.activeBotId == botId && _uiState.value.selectedGuildId == guildId) {
                        _uiState.update { it.copy(selectedGuildDetail = detail) }
                    }
                }
            repository.listChannels(botId, guildId)
                .onSuccess { res ->
                    if (_uiState.value.activeBotId == botId && _uiState.value.selectedGuildId == guildId) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                channels = res.channels,
                                categories = res.categories
                            )
                        }
                    }
                }
                .onFailure { err ->
                    if (_uiState.value.selectedGuildId == guildId) {
                        _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                    }
                }
            repository.listRoles(botId, guildId)
                .onSuccess { roles ->
                    if (_uiState.value.activeBotId == botId && _uiState.value.selectedGuildId == guildId) {
                        _uiState.update { it.copy(roles = roles) }
                    }
                }
            repository.listMembers(botId, guildId)
                .onSuccess { members ->
                    if (_uiState.value.activeBotId == botId && _uiState.value.selectedGuildId == guildId) {
                        _uiState.update { it.copy(members = members) }
                    }
                }
        }
    }

    fun selectChannel(channelId: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        _uiState.update { it.copy(selectedChannelId = channelId, messages = emptyList(), isLoading = true) }
        viewModelScope.launch {
            repository.listMessages(botId, channelId)
                .onSuccess { msgs ->
                    if (_uiState.value.activeBotId == botId && _uiState.value.selectedChannelId == channelId) {
                        _uiState.update { it.copy(isLoading = false, messages = msgs) }
                    }
                }
                .onFailure { err ->
                    if (_uiState.value.selectedChannelId == channelId) {
                        _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                    }
                }
        }
    }

    fun loadOlderMessages() {
        val botId = _uiState.value.activeBot?.id ?: return
        val channelId = _uiState.value.selectedChannelId ?: return
        val oldestId = _uiState.value.messages.firstOrNull()?.id ?: return
        viewModelScope.launch {
            repository.listMessages(botId, channelId, limit = 50, before = oldestId)
                .onSuccess { older ->
                    _uiState.update { state ->
                        val merged = (older + state.messages).distinctBy { it.id }
                        state.copy(messages = merged)
                    }
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun sendMessage(content: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        val channelId = _uiState.value.selectedChannelId ?: return
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.sendMessage(botId, channelId, content.trim())
                .onSuccess { msg ->
                    _uiState.update { state ->
                        if (state.messages.any { it.id == msg.id }) state
                        else state.copy(messages = state.messages + msg)
                    }
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun editMessage(messageId: String, content: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        val channelId = _uiState.value.selectedChannelId ?: return
        viewModelScope.launch {
            repository.editMessage(botId, channelId, messageId, content.trim())
                .onSuccess { updated ->
                    _uiState.update { state ->
                        state.copy(messages = state.messages.map { if (it.id == updated.id) updated else it })
                    }
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun deleteMessage(messageId: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        val channelId = _uiState.value.selectedChannelId ?: return
        viewModelScope.launch {
            repository.deleteMessage(botId, channelId, messageId)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(messages = state.messages.filterNot { it.id == messageId })
                    }
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun createChannel(name: String, type: Int, parentId: String?) {
        val botId = _uiState.value.activeBot?.id ?: return
        val guildId = _uiState.value.selectedGuildId ?: return
        viewModelScope.launch {
            repository.createChannel(botId, guildId, name.trim(), type, parentId, null)
                .onSuccess {
                    _uiState.update { it.copy(statusMessage = "Kanal oluşturuldu.") }
                    selectGuild(guildId)
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun renameChannel(channelId: String, newName: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        val guildId = _uiState.value.selectedGuildId ?: return
        viewModelScope.launch {
            repository.updateChannel(botId, guildId, channelId, newName.trim(), null)
                .onSuccess { updated ->
                    _uiState.update { state ->
                        state.copy(
                            channels = state.channels.map { if (it.id == updated.id) updated else it },
                            statusMessage = "Kanal adı güncellendi."
                        )
                    }
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun deleteChannel(channelId: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        val guildId = _uiState.value.selectedGuildId ?: return
        viewModelScope.launch {
            repository.deleteChannel(botId, guildId, channelId)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            channels = state.channels.filterNot { it.id == channelId },
                            statusMessage = "Kanal silindi."
                        )
                    }
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun updateChannelPermission(channelId: String, targetId: String, targetType: Int, allow: String, deny: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        val guildId = _uiState.value.selectedGuildId ?: return
        viewModelScope.launch {
            repository.updateChannelPermission(
                botId,
                guildId,
                channelId,
                PermissionOverwriteDto(targetId, targetType, allow, deny)
            )
                .onSuccess {
                    _uiState.update { it.copy(statusMessage = "Kanal izni güncellendi.") }
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun createRole(name: String, color: String, permissions: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        val guildId = _uiState.value.selectedGuildId ?: return
        viewModelScope.launch {
            repository.createRole(botId, guildId, name.trim(), color, permissions)
                .onSuccess { role ->
                    _uiState.update { state ->
                        state.copy(
                            roles = (listOf(role) + state.roles).sortedByDescending { it.position },
                            statusMessage = "Rol oluşturuldu."
                        )
                    }
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun updateRolePermissions(roleId: String, permissions: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        val guildId = _uiState.value.selectedGuildId ?: return
        viewModelScope.launch {
            repository.updateRole(botId, guildId, roleId, null, null, permissions)
                .onSuccess { updated ->
                    _uiState.update { state ->
                        state.copy(
                            roles = state.roles.map { if (it.id == updated.id) updated else it },
                            statusMessage = "Rol izinleri güncellendi."
                        )
                    }
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun deleteRole(roleId: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        val guildId = _uiState.value.selectedGuildId ?: return
        viewModelScope.launch {
            repository.deleteRole(botId, guildId, roleId)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            roles = state.roles.filterNot { it.id == roleId },
                            statusMessage = "Rol silindi."
                        )
                    }
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun selectMember(member: MemberDto) {
        _uiState.update { it.copy(selectedMember = member) }
    }

    fun kickMember(userId: String, reason: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        val guildId = _uiState.value.selectedGuildId ?: return
        viewModelScope.launch {
            repository.kickMember(botId, guildId, userId, reason.ifBlank { null })
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            members = state.members.filterNot { it.id == userId },
                            statusMessage = "Üye sunucudan atıldı."
                        )
                    }
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun banMember(userId: String, reason: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        val guildId = _uiState.value.selectedGuildId ?: return
        viewModelScope.launch {
            repository.banMember(botId, guildId, userId, reason.ifBlank { null })
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            members = state.members.filterNot { it.id == userId },
                            statusMessage = "Üye banlandı."
                        )
                    }
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun unbanMember(userId: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        val guildId = _uiState.value.selectedGuildId ?: return
        viewModelScope.launch {
            repository.unbanMember(botId, guildId, userId)
                .onSuccess {
                    _uiState.update { it.copy(statusMessage = "Ban kaldırıldı.") }
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun toggleMemberRole(userId: String, roleId: String, currentlyHasRole: Boolean) {
        val botId = _uiState.value.activeBot?.id ?: return
        val guildId = _uiState.value.selectedGuildId ?: return
        viewModelScope.launch {
            val result = if (currentlyHasRole) {
                repository.removeRole(botId, guildId, userId, roleId)
            } else {
                repository.assignRole(botId, guildId, userId, roleId)
            }
            result
                .onSuccess {
                    repository.getMember(botId, guildId, userId)
                        .onSuccess { updated ->
                            _uiState.update { state ->
                                state.copy(
                                    selectedMember = updated,
                                    members = state.members.map { if (it.id == updated.id) updated else it },
                                    statusMessage = if (currentlyHasRole) "Rol alındı." else "Rol verildi."
                                )
                            }
                        }
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun loadDmChannels(botId: String) {
        viewModelScope.launch {
            repository.listDmChannels(botId)
                .onSuccess { dms -> _uiState.update { it.copy(dmChannels = dms) } }
        }
    }

    fun openDmChannel(recipientId: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        viewModelScope.launch {
            repository.createDmChannel(botId, recipientId.trim())
                .onSuccess { dm ->
                    _uiState.update { state ->
                        state.copy(
                            dmChannels = (listOf(dm) + state.dmChannels).distinctBy { it.id },
                            selectedDmChannelId = dm.id
                        )
                    }
                    loadDmMessages(dm.id)
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun loadDmMessages(channelId: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        _uiState.update { it.copy(selectedDmChannelId = channelId) }
        viewModelScope.launch {
            repository.listDmMessages(botId, channelId)
                .onSuccess { msgs -> _uiState.update { it.copy(dmMessages = msgs) } }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun clearSelectedDm() {
        _uiState.update { it.copy(selectedDmChannelId = null, dmMessages = emptyList()) }
    }

    fun sendDmMessage(content: String) {
        val botId = _uiState.value.activeBot?.id ?: return
        val channelId = _uiState.value.selectedDmChannelId ?: return
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.sendDmMessage(botId, channelId, content.trim())
                .onSuccess { msg ->
                    _uiState.update { state ->
                        if (state.dmMessages.any { it.id == msg.id }) state
                        else state.copy(dmMessages = state.dmMessages + msg)
                    }
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    fun refreshRateLimits() {
        viewModelScope.launch {
            repository.getRateLimits()
                .onSuccess { status ->
                    _uiState.update {
                        it.copy(
                            activeRateLimits = status.active,
                            pendingQueueCount = status.pendingRequests,
                            globalRateLimitResetAtMs = status.globalResetAtMs
                        )
                    }
                }
            repository.getRateLimitHistory()
                .onSuccess { events ->
                    _uiState.update { it.copy(rateLimitHistory = events) }
                }
        }
    }

    fun clearRateLimitHistory() {
        viewModelScope.launch {
            repository.clearRateLimitHistory()
                .onSuccess {
                    _uiState.update { it.copy(rateLimitHistory = emptyList(), statusMessage = "Rate limit geçmişi temizlendi.") }
                }
                .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
        }
    }

    override fun onCleared() {
        wsClient.disconnect()
        super.onCleared()
    }
}

class SyCordViewModelFactory(
    private val tokenStore: EncryptedTokenStore
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SyCordViewModel(tokenStore) as T
    }
}
