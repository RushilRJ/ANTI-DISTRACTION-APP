package com.antiphone.app.ui.navigation

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.antiphone.app.LockActivity
import com.antiphone.app.ui.apps.BlockedAppsScreen
import com.antiphone.app.ui.devices.TriggerDeviceScreen
import com.antiphone.app.ui.home.HomeScreen
import com.antiphone.app.ui.home.HomeViewModel
import com.antiphone.app.ui.onboarding.OnboardingScreen
import com.antiphone.app.ui.settings.SettingsScreen

object Routes {
    const val HOME = "home"
    const val ONBOARDING = "onboarding"
    const val DEVICES = "devices"
    const val APPS = "apps"
    const val SETTINGS = "settings"
}

@Composable
fun AntiPhoneNav() {
    val navController = rememberNavController()
    val context = LocalContext.current

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            val viewModel: HomeViewModel = hiltViewModel()
            HomeScreen(
                viewModel = viewModel,
                onSetup = { navController.navigate(Routes.ONBOARDING) },
                onDevices = { navController.navigate(Routes.DEVICES) },
                onApps = { navController.navigate(Routes.APPS) },
                onSettings = { navController.navigate(Routes.SETTINGS) },
                onPreviewLock = {
                    context.startActivity(
                        Intent(context, LockActivity::class.java)
                            .putExtra(LockActivity.EXTRA_BLOCKED_LABEL, "Instagram")
                            .putExtra(LockActivity.EXTRA_DEVICE_NAME, "preview device"),
                    )
                },
            )
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen(onDone = { navController.popBackStack() })
        }
        composable(Routes.DEVICES) {
            TriggerDeviceScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.APPS) {
            BlockedAppsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
