package com.sycord.app.data.model

data class HealthResponse(
    val status: String,
    val service: String,
    val uptimeSeconds: Long,
    val botCount: Int
)

data class AuthStatusResponse(
    val initialized: Boolean
)

data class CredentialsRequest(
    val username: String,
    val password: String
)

data class CreateUserRequest(
    val username: String,
    val password: String,
    val role: String = "operator"
)

data class UserDto(
    val id: String,
    val username: String,
    val role: String,
    val createdAt: String? = null
)

data class AuthResponse(
    val token: String,
    val user: UserDto
)

data class UserListResponse(val users: List<UserDto>)
data class UserItemResponse(val user: UserDto)

data class BotDto(
    val id: String,
    val ownerId: String = "",
    val label: String,
    val discordId: String,
    val username: String,
    val discriminator: String,
    val avatarUrl: String?,
    val status: String,
    val guildCount: Int,
    val pingMs: Int?,
    val lastError: String?,
    val autoConnect: Boolean,
    val messageContentEnabled: Boolean = false,
    val presenceStatus: String,
    val activityType: String,
    val activityName: String,
    val updatedAt: String
)

data class BotListResponse(val bots: List<BotDto>)
data class BotItemResponse(val bot: BotDto)

data class ValidateTokenRequest(val token: String)

data class BotIdentityDto(
    val discordId: String,
    val username: String,
    val discriminator: String,
    val avatarUrl: String?
)

data class ValidateTokenResponse(
    val valid: Boolean,
    val bot: BotIdentityDto
)

data class AddBotRequest(
    val label: String,
    val token: String,
    val autoConnect: Boolean = true
)

data class UpdateProfileRequest(
    val username: String? = null,
    val avatarBase64: String? = null
)

data class UpdatePresenceRequest(
    val status: String,
    val activityType: String,
    val activityName: String
)

data class GuildSummaryDto(
    val id: String,
    val name: String,
    val iconUrl: String?,
    val memberCount: Int,
    val ownerId: String
)

data class GuildDetailDto(
    val id: String,
    val name: String,
    val iconUrl: String?,
    val memberCount: Int,
    val ownerId: String,
    val description: String?,
    val channelCount: Int,
    val roleCount: Int,
    val boostTier: Int,
    val preferredLocale: String
)

data class GuildListResponse(val guilds: List<GuildSummaryDto>)
data class GuildDetailResponse(val guild: GuildDetailDto)

data class PermissionOverwriteDto(
    val id: String,
    val type: Int,
    val allow: String,
    val deny: String
)

data class ChannelDto(
    val id: String,
    val guildId: String,
    val name: String,
    val type: Int,
    val parentId: String?,
    val position: Int,
    val topic: String?,
    val nsfw: Boolean,
    val accessible: Boolean = true,
    val permissionOverwrites: List<PermissionOverwriteDto> = emptyList()
)

data class ChannelsResponse(
    val channels: List<ChannelDto>,
    val categories: List<ChannelDto>
)

data class ChannelResponse(val channel: ChannelDto)

data class CreateChannelRequest(
    val name: String,
    val type: Int = 0,
    val parentId: String? = null,
    val topic: String? = null
)

data class UpdateChannelRequest(
    val name: String? = null,
    val topic: String? = null,
    val parentId: String? = null,
    val nsfw: Boolean? = null
)

data class RoleDto(
    val id: String,
    val name: String,
    val color: String,
    val hoist: Boolean,
    val position: Int,
    val permissions: String,
    val mentionable: Boolean,
    val managed: Boolean
)

data class RolesResponse(val roles: List<RoleDto>)
data class RoleResponse(val role: RoleDto)

data class RoleRequest(
    val name: String,
    val color: String = "#6838F5",
    val permissions: String = "0",
    val hoist: Boolean? = null,
    val mentionable: Boolean? = null
)

data class UpdateRoleRequest(
    val name: String? = null,
    val color: String? = null,
    val permissions: String? = null,
    val hoist: Boolean? = null,
    val mentionable: Boolean? = null
)

data class MemberDto(
    val id: String,
    val username: String,
    val globalName: String?,
    val nick: String?,
    val avatarUrl: String?,
    val bot: Boolean,
    val roles: List<String>,
    val joinedAt: String?,
    val communicationDisabledUntil: String?
)

data class MembersResponse(val members: List<MemberDto>)
data class MemberResponse(val member: MemberDto)

data class ModerationRequest(
    val reason: String? = null,
    val deleteMessageSeconds: Int? = null
)

data class MessageAuthorDto(
    val id: String,
    val username: String,
    val globalName: String?,
    val avatarUrl: String?,
    val bot: Boolean
)

data class MessageDto(
    val id: String,
    val channelId: String,
    val content: String,
    val contentRestricted: Boolean = false,
    val author: MessageAuthorDto,
    val timestamp: String,
    val editedTimestamp: String?,
    val pinned: Boolean,
    val attachmentCount: Int
)

data class MessagesResponse(val messages: List<MessageDto>)
data class MessageResponse(val message: MessageDto)

data class MessageContentRequest(val content: String)

data class DirectMessageChannelDto(
    val id: String,
    val recipientId: String,
    val recipientUsername: String,
    val recipientAvatarUrl: String?,
    val lastMessageId: String?
)

data class DmChannelsResponse(val channels: List<DirectMessageChannelDto>)
data class DmChannelResponse(val channel: DirectMessageChannelDto)
data class CreateDmRequest(val recipientId: String)

data class RateLimitEntryDto(
    val id: String,
    val bucketKey: String,
    val discordBucket: String? = null,
    val method: String,
    val route: String,
    val retryAfterMs: Int,
    val resetAtMs: Long = 0L,
    val global: Boolean,
    val queuedRequests: Int,
    val triggeredAt: String,
    val resolvedAt: String?,
    val active: Boolean
)

data class RateLimitStatusResponse(
    val active: List<RateLimitEntryDto>,
    val pendingRequests: Int,
    val globalResetAtMs: Long = 0L
)

data class RateLimitHistoryResponse(
    val events: List<RateLimitEntryDto>
)

data class AuditEntryDto(
    val id: String,
    val actorId: String,
    val actorUsername: String = "",
    val action: String,
    val target: String,
    val timestamp: String
)

data class AuditResponse(
    val entries: List<AuditEntryDto>
)

data class BackupInfoDto(
    val fileName: String,
    val sizeBytes: Long,
    val createdAt: String
)

data class BackupsResponse(
    val backups: List<BackupInfoDto>
)

data class BackupResponse(
    val backup: BackupInfoDto
)

data class RestoreRequest(
    val fileName: String
)

data class RestoreResponse(
    val restored: Boolean,
    val fileName: String
)
