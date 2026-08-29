package com.antiphone.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.antiphone.app.ui.apps.BlockedAppsScreen
import com.antiphone.app.ui.apps.BlockedAppsViewModel
import com.antiphone.app.ui.devices.TriggerDeviceScreen
import com.antiphone.app.ui.devices.TriggerDeviceViewModel
import com.antiphone.app.ui.home.HomeScreen
import com.antiphone.app.ui.home.HomeViewModel
import com.antiphone.app.ui.onboarding.OnboardingScreen
import com.antiphone.app.ui.onboarding.OnboardingViewModel
import com.antiphone.app.ui.reminders.RemindersScreen
import com.antiphone.app.ui.reminders.RemindersViewModel
import com.antiphone.app.ui.settings.SettingsScreen
import com.antiphone.app.ui.settings.SettingsViewModel
import com.antiphone.app.ui.theme.Night

object Routes {
    const val HOME = "home"
    const val ONBOARDING = "onboarding"
    const val DEVICES = "devices"
    const val APPS = "apps"
    const val REMINDERS = "reminders"
    const val SETTINGS = "settings"
}

@Composable
fun AntiPhoneNav(appViewModel: AppViewModel = hiltViewModel()) {
    val bootstrap by appViewModel.bootstrap.collectAsStateWithLifecycle()
    if (!bootstrap.loaded) {
        Box(Modifier.fillMaxSize().background(Night))
        return
    }
    val navController = rememberNavController()
    val start = if (bootstrap.onboarded) Routes.HOME else Routes.ONBOARDING

    NavHost(navController = navController, startDestination = start) {
        composable(Routes.HOME) {
            val viewModel: HomeViewModel = hiltViewModel()
            HomeScreen(
                viewModel = viewModel,
                onSetup = { navController.navigate(Routes.ONBOARDING) },
                onDevices = { navController.navigate(Routes.DEVICES) },
                onApps = { navController.navigate(Routes.APPS) },
                onReminders = { navController.navigate(Routes.REMINDERS) },
                onSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.ONBOARDING) {
            val viewModel: OnboardingViewModel = hiltViewModel()
            OnboardingScreen(
                viewModel = viewModel,
                onDone = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
                },
            )
        }
        composable(Routes.DEVICES) {
            val viewModel: TriggerDeviceViewModel = hiltViewModel()
            TriggerDeviceScreen(viewModel, onBack = { navController.popBackStack() })
        }
        composable(Routes.APPS) {
            val viewModel: BlockedAppsViewModel = hiltViewModel()
            BlockedAppsScreen(viewModel, onBack = { navController.popBackStack() })
        }
        composable(Routes.REMINDERS) {
            val viewModel: RemindersViewModel = hiltViewModel()
            RemindersScreen(viewModel, onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            val viewModel: SettingsViewModel = hiltViewModel()
            SettingsScreen(viewModel, onBack = { navController.popBackStack() })
        }
    }
}
