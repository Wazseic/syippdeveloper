package com.sycord.app.data.repository

import com.google.gson.Gson
import com.sycord.app.data.model.AddBotRequest
import com.sycord.app.data.model.CreateChannelRequest
import com.sycord.app.data.model.CreateDmRequest
import com.sycord.app.data.model.CreateUserRequest
import com.sycord.app.data.model.CredentialsRequest
import com.sycord.app.data.model.MessageContentRequest
import com.sycord.app.data.model.ModerationRequest
import com.sycord.app.data.model.PermissionOverwriteDto
import com.sycord.app.data.model.RestoreRequest
import com.sycord.app.data.model.RoleRequest
import com.sycord.app.data.model.UpdateChannelRequest
import com.sycord.app.data.model.UpdatePresenceRequest
import com.sycord.app.data.model.UpdateProfileRequest
import com.sycord.app.data.model.UpdateRoleRequest
import com.sycord.app.data.model.ValidateTokenRequest
import com.sycord.app.data.network.NetworkClient
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

private data class ServerErrorBody(val error: String?)

class SyCordRepository(private val networkClient: NetworkClient) {
    private val gson = Gson()
    private val api get() = networkClient.getApiService()

    private fun parseHttpError(code: Int, rawError: String): String {
        val message = if (rawError.isNotBlank()) {
            try {
                gson.fromJson(rawError, ServerErrorBody::class.java)?.error
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
        return message ?: when (code) {
            401 -> "Oturum süresi doldu veya API anahtarı geçersiz."
            403 -> "Bu işlem için yetkiniz bulunmuyor."
            404 -> "İstenen kaynak sunucuda bulunamadı."
            429 -> "Çok fazla istek gönderildi. Lütfen kısa süre bekleyin."
            else -> "Sunucu hatası ($code)"
        }
    }

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: HttpException) {
            val rawError = e.response()?.errorBody()?.string().orEmpty()
            Result.failure(Exception(parseHttpError(e.code(), rawError)))
        } catch (_: IOException) {
            Result.failure(Exception("Sunucuya bağlanılamadı. Adresi ve internet bağlantısını kontrol edin."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Beklenmeyen bir hata oluştu."))
        }
    }

    private suspend fun safeUnitCall(block: suspend () -> Response<Unit>): Result<Unit> {
        return try {
            val response = block()
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val rawError = response.errorBody()?.string().orEmpty()
                Result.failure(Exception(parseHttpError(response.code(), rawError)))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Sunucuya bağlanılamadı. Adresi ve internet bağlantısını kontrol edin."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Beklenmeyen bir hata oluştu."))
        }
    }

    suspend fun getHealth() = safeCall { api.getHealth() }
    suspend fun getAuthStatus() = safeCall { api.getAuthStatus() }
    suspend fun setupAdmin(username: String, password: String) =
        safeCall { api.setupAdmin(CredentialsRequest(username, password)) }
    suspend fun login(username: String, password: String) =
        safeCall { api.login(CredentialsRequest(username, password)) }
    suspend fun logout() = safeUnitCall { api.logout() }
    suspend fun getCurrentUser() = safeCall { api.getCurrentUser() }
    suspend fun listUsers() = safeCall { api.listUsers().users }
    suspend fun createUser(username: String, password: String, role: String) =
        safeCall { api.createUser(CreateUserRequest(username, password, role)).user }
    suspend fun deleteUser(userId: String) = safeUnitCall { api.deleteUser(userId) }

    suspend fun listBots() = safeCall { api.listBots().bots }
    suspend fun validateBotToken(token: String) = safeCall { api.validateBotToken(ValidateTokenRequest(token)) }
    suspend fun addBot(label: String, token: String, autoConnect: Boolean) =
        safeCall { api.addBot(AddBotRequest(label, token, autoConnect)).bot }
    suspend fun connectBot(botId: String) = safeCall { api.connectBot(botId).bot }
    suspend fun disconnectBot(botId: String) = safeCall { api.disconnectBot(botId).bot }
    suspend fun deleteBot(botId: String) = safeUnitCall { api.deleteBot(botId) }
    suspend fun updateBotProfile(botId: String, username: String?, avatarBase64: String?) =
        safeCall { api.updateBotProfile(botId, UpdateProfileRequest(username, avatarBase64)).bot }
    suspend fun updateBotPresence(botId: String, status: String, activityType: String, activityName: String) =
        safeCall { api.updateBotPresence(botId, UpdatePresenceRequest(status, activityType, activityName)).bot }

    suspend fun listGuilds(botId: String) = safeCall { api.listBotGuilds(botId).guilds }
    suspend fun getGuildDetail(botId: String, guildId: String) = safeCall { api.getGuildDetail(botId, guildId).guild }

    suspend fun listChannels(botId: String, guildId: String) = safeCall { api.listChannels(botId, guildId) }
    suspend fun createChannel(botId: String, guildId: String, name: String, type: Int, parentId: String?, topic: String?) =
        safeCall { api.createChannel(botId, guildId, CreateChannelRequest(name, type, parentId, topic)).channel }
    suspend fun updateChannel(botId: String, guildId: String, channelId: String, name: String?, topic: String?) =
        safeCall { api.updateChannel(botId, guildId, channelId, UpdateChannelRequest(name = name, topic = topic)).channel }
    suspend fun deleteChannel(botId: String, guildId: String, channelId: String) =
        safeUnitCall { api.deleteChannel(botId, guildId, channelId) }
    suspend fun updateChannelPermission(botId: String, guildId: String, channelId: String, overwrite: PermissionOverwriteDto) =
        safeUnitCall { api.updateChannelPermission(botId, guildId, channelId, overwrite) }

    suspend fun listRoles(botId: String, guildId: String) = safeCall { api.listRoles(botId, guildId).roles }
    suspend fun createRole(botId: String, guildId: String, name: String, color: String, permissions: String) =
        safeCall { api.createRole(botId, guildId, RoleRequest(name, color, permissions)).role }
    suspend fun updateRole(botId: String, guildId: String, roleId: String, name: String?, color: String?, permissions: String?) =
        safeCall { api.updateRole(botId, guildId, roleId, UpdateRoleRequest(name = name, color = color, permissions = permissions)).role }
    suspend fun deleteRole(botId: String, guildId: String, roleId: String) =
        safeUnitCall { api.deleteRole(botId, guildId, roleId) }

    suspend fun listMessages(botId: String, channelId: String, limit: Int = 50, before: String? = null) =
        safeCall { api.listMessages(botId, channelId, limit, before).messages }
    suspend fun sendMessage(botId: String, channelId: String, content: String) =
        safeCall { api.sendMessage(botId, channelId, MessageContentRequest(content)).message }
    suspend fun editMessage(botId: String, channelId: String, messageId: String, content: String) =
        safeCall { api.editMessage(botId, channelId, messageId, MessageContentRequest(content)).message }
    suspend fun deleteMessage(botId: String, channelId: String, messageId: String) =
        safeUnitCall { api.deleteMessage(botId, channelId, messageId) }

    suspend fun listMembers(botId: String, guildId: String, limit: Int = 100) =
        safeCall { api.listMembers(botId, guildId, limit).members }
    suspend fun getMember(botId: String, guildId: String, userId: String) =
        safeCall { api.getMember(botId, guildId, userId).member }
    suspend fun kickMember(botId: String, guildId: String, userId: String, reason: String?) =
        safeUnitCall { api.kickMember(botId, guildId, userId, ModerationRequest(reason = reason)) }
    suspend fun banMember(botId: String, guildId: String, userId: String, reason: String?) =
        safeUnitCall { api.banMember(botId, guildId, userId, ModerationRequest(reason = reason, deleteMessageSeconds = 0)) }
    suspend fun unbanMember(botId: String, guildId: String, userId: String) =
        safeUnitCall { api.unbanMember(botId, guildId, userId) }
    suspend fun assignRole(botId: String, guildId: String, userId: String, roleId: String) =
        safeUnitCall { api.assignRole(botId, guildId, userId, roleId) }
    suspend fun removeRole(botId: String, guildId: String, userId: String, roleId: String) =
        safeUnitCall { api.removeRole(botId, guildId, userId, roleId) }

    suspend fun listDmChannels(botId: String) = safeCall { api.listDmChannels(botId).channels }
    suspend fun createDmChannel(botId: String, recipientId: String) =
        safeCall { api.createDmChannel(botId, CreateDmRequest(recipientId)).channel }
    suspend fun listDmMessages(botId: String, channelId: String) =
        safeCall { api.listDmMessages(botId, channelId, 50, null).messages }
    suspend fun sendDmMessage(botId: String, channelId: String, content: String) =
        safeCall { api.sendDmMessage(botId, channelId, MessageContentRequest(content)).message }

    suspend fun getRateLimits() = safeCall { api.getRateLimits() }
    suspend fun getRateLimitHistory() = safeCall { api.getRateLimitHistory().events }
    suspend fun clearRateLimitHistory() = safeUnitCall { api.clearRateLimitHistory() }

    suspend fun listAudit() = safeCall { api.listAudit().entries }
    suspend fun listBackups() = safeCall { api.listBackups().backups }
    suspend fun createBackup() = safeCall { api.createBackup().backup }
    suspend fun restoreBackup(fileName: String) = safeCall { api.restoreBackup(RestoreRequest(fileName)) }
}
