package com.sycord.app.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sycord.app.ui.screens.BotPresenceScreen
import com.sycord.app.ui.screens.BotProfileScreen
import com.sycord.app.ui.screens.ChannelManagementScreen
import com.sycord.app.ui.screens.ChannelsScreen
import com.sycord.app.ui.screens.ChatScreen
import com.sycord.app.ui.screens.DirectMessagesScreen
import com.sycord.app.ui.screens.HomeConnectScreen
import com.sycord.app.ui.screens.MemberDetailScreen
import com.sycord.app.ui.screens.MembersScreen
import com.sycord.app.ui.screens.MultiBotScreen
import com.sycord.app.ui.screens.RateLimitScreen
import com.sycord.app.ui.screens.RolesScreen
import com.sycord.app.ui.screens.SettingsScreen
import com.sycord.app.ui.state.SyCordViewModel

object Routes {
    const val HOME = "home"
    const val CHANNELS = "channels"
    const val CHAT = "chat"
    const val MEMBERS = "members"
    const val MEMBER_DETAIL = "member_detail"
    const val CHANNEL_MANAGE = "channel_manage"
    const val ROLES = "roles"
    const val BOT_PROFILE = "bot_profile"
    const val BOT_PRESENCE = "bot_presence"
    const val DMS = "dms"
    const val RATE_LIMITS = "rate_limits"
    const val MULTI_BOT = "multi_bot"
    const val SETTINGS = "settings"
}

@Composable
fun SyCordNavHost(viewModel: SyCordViewModel) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsState()
    val startDestination = if (state.isAuthenticated) Routes.CHANNELS else Routes.HOME

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { fadeIn(animationSpec = tween(180)) },
        exitTransition = { fadeOut(animationSpec = tween(180)) }
    ) {
        composable(Routes.HOME) {
            HomeConnectScreen(
                state = state,
                viewModel = viewModel,
                onAuthenticated = {
                    navController.navigate(Routes.CHANNELS) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.CHANNELS) {
            ChannelsScreen(
                state = state,
                viewModel = viewModel,
                onOpenChannel = { navController.navigate(Routes.CHAT) },
                onNavigate = { route -> navController.navigate(route) }
            )
        }
        composable(Routes.CHAT) {
            ChatScreen(
                state = state,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onOpenMembers = { navController.navigate(Routes.MEMBERS) }
            )
        }
        composable(Routes.MEMBERS) {
            MembersScreen(
                state = state,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onOpenMember = { navController.navigate(Routes.MEMBER_DETAIL) }
            )
        }
        composable(Routes.MEMBER_DETAIL) {
            MemberDetailScreen(
                state = state,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.CHANNEL_MANAGE) {
            ChannelManagementScreen(
                state = state,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.ROLES) {
            RolesScreen(
                state = state,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.BOT_PROFILE) {
            BotProfileScreen(
                state = state,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.BOT_PRESENCE) {
            BotPresenceScreen(
                state = state,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.DMS) {
            DirectMessagesScreen(
                state = state,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.RATE_LIMITS) {
            RateLimitScreen(
                state = state,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.MULTI_BOT) {
            MultiBotScreen(
                state = state,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onOpenWorkspace = {
                    navController.navigate(Routes.CHANNELS) {
                        popUpTo(Routes.CHANNELS) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                state = state,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
