package com.sycord.app.data.network

import com.sycord.app.data.model.AddBotRequest
import com.sycord.app.data.model.AuditResponse
import com.sycord.app.data.model.AuthResponse
import com.sycord.app.data.model.AuthStatusResponse
import com.sycord.app.data.model.BackupResponse
import com.sycord.app.data.model.BackupsResponse
import com.sycord.app.data.model.BotItemResponse
import com.sycord.app.data.model.BotListResponse
import com.sycord.app.data.model.ChannelResponse
import com.sycord.app.data.model.ChannelsResponse
import com.sycord.app.data.model.CreateChannelRequest
import com.sycord.app.data.model.CreateDmRequest
import com.sycord.app.data.model.CreateUserRequest
import com.sycord.app.data.model.CredentialsRequest
import com.sycord.app.data.model.DmChannelResponse
import com.sycord.app.data.model.DmChannelsResponse
import com.sycord.app.data.model.GuildDetailResponse
import com.sycord.app.data.model.GuildListResponse
import com.sycord.app.data.model.HealthResponse
import com.sycord.app.data.model.MemberResponse
import com.sycord.app.data.model.MembersResponse
import com.sycord.app.data.model.MessageContentRequest
import com.sycord.app.data.model.MessageResponse
import com.sycord.app.data.model.MessagesResponse
import com.sycord.app.data.model.ModerationRequest
import com.sycord.app.data.model.PermissionOverwriteDto
import com.sycord.app.data.model.RateLimitHistoryResponse
import com.sycord.app.data.model.RateLimitStatusResponse
import com.sycord.app.data.model.RestoreRequest
import com.sycord.app.data.model.RestoreResponse
import com.sycord.app.data.model.RoleRequest
import com.sycord.app.data.model.RoleResponse
import com.sycord.app.data.model.RolesResponse
import com.sycord.app.data.model.UpdateChannelRequest
import com.sycord.app.data.model.UpdatePresenceRequest
import com.sycord.app.data.model.UpdateProfileRequest
import com.sycord.app.data.model.UpdateRoleRequest
import com.sycord.app.data.model.UserDto
import com.sycord.app.data.model.UserItemResponse
import com.sycord.app.data.model.UserListResponse
import com.sycord.app.data.model.ValidateTokenRequest
import com.sycord.app.data.model.ValidateTokenResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface SyCordApiService {

    @GET("api/health")
    suspend fun getHealth(): HealthResponse

    @GET("api/auth/status")
    suspend fun getAuthStatus(): AuthStatusResponse

    @POST("api/auth/setup")
    suspend fun setupAdmin(@Body request: CredentialsRequest): AuthResponse

    @POST("api/auth/login")
    suspend fun login(@Body request: CredentialsRequest): AuthResponse

    @POST("api/auth/logout")
    suspend fun logout(): Response<Unit>

    @GET("api/auth/me")
    suspend fun getCurrentUser(): UserDto

    @POST("api/auth/refresh")
    suspend fun refreshToken(): AuthResponse

    @GET("api/auth/users")
    suspend fun listUsers(): UserListResponse

    @POST("api/auth/users")
    suspend fun createUser(@Body request: CreateUserRequest): UserItemResponse

    @DELETE("api/auth/users/{userId}")
    suspend fun deleteUser(@Path("userId") userId: String): Response<Unit>

    @GET("api/bots")
    suspend fun listBots(): BotListResponse

    @POST("api/bots/validate")
    suspend fun validateBotToken(@Body request: ValidateTokenRequest): ValidateTokenResponse

    @POST("api/bots")
    suspend fun addBot(@Body request: AddBotRequest): BotItemResponse

    @GET("api/bots/{botId}")
    suspend fun getBot(@Path("botId") botId: String): BotItemResponse

    @POST("api/bots/{botId}/connect")
    suspend fun connectBot(@Path("botId") botId: String): BotItemResponse

    @POST("api/bots/{botId}/disconnect")
    suspend fun disconnectBot(@Path("botId") botId: String): BotItemResponse

    @DELETE("api/bots/{botId}")
    suspend fun deleteBot(@Path("botId") botId: String): Response<Unit>

    @PATCH("api/bots/{botId}/profile")
    suspend fun updateBotProfile(
        @Path("botId") botId: String,
        @Body request: UpdateProfileRequest
    ): BotItemResponse

    @PATCH("api/bots/{botId}/presence")
    suspend fun updateBotPresence(
        @Path("botId") botId: String,
        @Body request: UpdatePresenceRequest
    ): BotItemResponse

    @GET("api/bots/{botId}/guilds")
    suspend fun listBotGuilds(@Path("botId") botId: String): GuildListResponse

    @GET("api/bots/{botId}/guilds/{guildId}")
    suspend fun getGuildDetail(
        @Path("botId") botId: String,
        @Path("guildId") guildId: String
    ): GuildDetailResponse

    @GET("api/bots/{botId}/guilds/{guildId}/channels")
    suspend fun listChannels(
        @Path("botId") botId: String,
        @Path("guildId") guildId: String
    ): ChannelsResponse

    @POST("api/bots/{botId}/guilds/{guildId}/channels")
    suspend fun createChannel(
        @Path("botId") botId: String,
        @Path("guildId") guildId: String,
        @Body request: CreateChannelRequest
    ): ChannelResponse

    @PATCH("api/bots/{botId}/guilds/{guildId}/channels/{channelId}")
    suspend fun updateChannel(
        @Path("botId") botId: String,
        @Path("guildId") guildId: String,
        @Path("channelId") channelId: String,
        @Body request: UpdateChannelRequest
    ): ChannelResponse

    @DELETE("api/bots/{botId}/guilds/{guildId}/channels/{channelId}")
    suspend fun deleteChannel(
        @Path("botId") botId: String,
        @Path("guildId") guildId: String,
        @Path("channelId") channelId: String
    ): Response<Unit>

    @PATCH("api/bots/{botId}/guilds/{guildId}/channels/{channelId}/permissions")
    suspend fun updateChannelPermission(
        @Path("botId") botId: String,
        @Path("guildId") guildId: String,
        @Path("channelId") channelId: String,
        @Body request: PermissionOverwriteDto
    ): Response<Unit>

    @GET("api/bots/{botId}/guilds/{guildId}/roles")
    suspend fun listRoles(
        @Path("botId") botId: String,
        @Path("guildId") guildId: String
    ): RolesResponse

    @POST("api/bots/{botId}/guilds/{guildId}/roles")
    suspend fun createRole(
        @Path("botId") botId: String,
        @Path("guildId") guildId: String,
        @Body request: RoleRequest
    ): RoleResponse

    @PATCH("api/bots/{botId}/guilds/{guildId}/roles/{roleId}")
    suspend fun updateRole(
        @Path("botId") botId: String,
        @Path("guildId") guildId: String,
        @Path("roleId") roleId: String,
        @Body request: UpdateRoleRequest
    ): RoleResponse

    @DELETE("api/bots/{botId}/guilds/{guildId}/roles/{roleId}")
    suspend fun deleteRole(
        @Path("botId") botId: String,
        @Path("guildId") guildId: String,
        @Path("roleId") roleId: String
    ): Response<Unit>

    @GET("api/bots/{botId}/channels/{channelId}/messages")
    suspend fun listMessages(
        @Path("botId") botId: String,
        @Path("channelId") channelId: String,
        @Query("limit") limit: Int = 50,
        @Query("before") before: String? = null
    ): MessagesResponse

    @POST("api/bots/{botId}/channels/{channelId}/messages")
    suspend fun sendMessage(
        @Path("botId") botId: String,
        @Path("channelId") channelId: String,
        @Body request: MessageContentRequest
    ): MessageResponse

    @PATCH("api/bots/{botId}/channels/{channelId}/messages/{messageId}")
    suspend fun editMessage(
        @Path("botId") botId: String,
        @Path("channelId") channelId: String,
        @Path("messageId") messageId: String,
        @Body request: MessageContentRequest
    ): MessageResponse

    @DELETE("api/bots/{botId}/channels/{channelId}/messages/{messageId}")
    suspend fun deleteMessage(
        @Path("botId") botId: String,
        @Path("channelId") channelId: String,
        @Path("messageId") messageId: String
    ): Response<Unit>

    @GET("api/bots/{botId}/guilds/{guildId}/members")
    suspend fun listMembers(
        @Path("botId") botId: String,
        @Path("guildId") guildId: String,
        @Query("limit") limit: Int = 100,
        @Query("after") after: String? = null
    ): MembersResponse

    @GET("api/bots/{botId}/guilds/{guildId}/members/{userId}")
    suspend fun getMember(
        @Path("botId") botId: String,
        @Path("guildId") guildId: String,
        @Path("userId") userId: String
    ): MemberResponse

    @POST("api/bots/{botId}/guilds/{guildId}/members/{userId}/kick")
    suspend fun kickMember(
        @Path("botId") botId: String,
        @Path("guildId") guildId: String,
        @Path("userId") userId: String,
        @Body request: ModerationRequest
    ): Response<Unit>

    @POST("api/bots/{botId}/guilds/{guildId}/members/{userId}/ban")
    suspend fun banMember(
        @Path("botId") botId: String,
        @Path("guildId") guildId: String,
        @Path("userId") userId: String,
        @Body request: ModerationRequest
    ): Response<Unit>

    @DELETE("api/bots/{botId}/guilds/{guildId}/bans/{userId}")
    suspend fun unbanMember(
        @Path("botId") botId: String,
        @Path("guildId") guildId: String,
        @Path("userId") userId: String
    ): Response<Unit>

    @POST("api/bots/{botId}/guilds/{guildId}/members/{userId}/roles/{roleId}")
    suspend fun assignRole(
        @Path("botId") botId: String,
        @Path("guildId") guildId: String,
        @Path("userId") userId: String,
        @Path("roleId") roleId: String
    ): Response<Unit>

    @DELETE("api/bots/{botId}/guilds/{guildId}/members/{userId}/roles/{roleId}")
    suspend fun removeRole(
        @Path("botId") botId: String,
        @Path("guildId") guildId: String,
        @Path("userId") userId: String,
        @Path("roleId") roleId: String
    ): Response<Unit>

    @GET("api/bots/{botId}/dms")
    suspend fun listDmChannels(@Path("botId") botId: String): DmChannelsResponse

    @POST("api/bots/{botId}/dms")
    suspend fun createDmChannel(
        @Path("botId") botId: String,
        @Body request: CreateDmRequest
    ): DmChannelResponse

    @GET("api/bots/{botId}/dms/{channelId}/messages")
    suspend fun listDmMessages(
        @Path("botId") botId: String,
        @Path("channelId") channelId: String,
        @Query("limit") limit: Int = 50,
        @Query("before") before: String? = null
    ): MessagesResponse

    @POST("api/bots/{botId}/dms/{channelId}/messages")
    suspend fun sendDmMessage(
        @Path("botId") botId: String,
        @Path("channelId") channelId: String,
        @Body request: MessageContentRequest
    ): MessageResponse

    @GET("api/rate-limits")
    suspend fun getRateLimits(): RateLimitStatusResponse

    @GET("api/rate-limits/history")
    suspend fun getRateLimitHistory(): RateLimitHistoryResponse

    @POST("api/rate-limits/clear")
    suspend fun clearRateLimitHistory(): Response<Unit>

    @GET("api/system/audit")
    suspend fun listAudit(): AuditResponse

    @GET("api/system/backups")
    suspend fun listBackups(): BackupsResponse

    @POST("api/system/backup")
    suspend fun createBackup(): BackupResponse

    @POST("api/system/restore")
    suspend fun restoreBackup(@Body request: RestoreRequest): RestoreResponse
}
