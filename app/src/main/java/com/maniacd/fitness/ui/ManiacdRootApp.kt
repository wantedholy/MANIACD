package com.maniacd.fitness.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.maniacd.fitness.ai.AiServiceRouter
import com.maniacd.fitness.data.repository.FitnessRepository
import com.maniacd.fitness.data.security.ApiKeyVault
import com.maniacd.fitness.ui.screens.ApiKeysScreen
import com.maniacd.fitness.ui.screens.CoachScreen
import com.maniacd.fitness.ui.screens.HomeScreen
import com.maniacd.fitness.ui.screens.ProgressScreen
import com.maniacd.fitness.ui.screens.SnapScreen
import com.maniacd.fitness.ui.theme.SurfaceLight
import com.maniacd.fitness.viewmodel.ManiacdViewModel

private enum class BottomTab(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Home", Icons.Rounded.Home),
    SNAP("snap", "Snap AI", Icons.Rounded.CameraAlt),
    COACH("coach", "Coach", Icons.Rounded.AutoAwesome),
    PROGRESS("progress", "Progress", Icons.Rounded.ShowChart),
    API_KEYS("api_keys", "API Keys", Icons.Rounded.Key)
}

@Composable
fun ManiacdRootApp(
    repository: FitnessRepository,
    apiKeyVault: ApiKeyVault,
    aiServiceRouter: AiServiceRouter
) {
    val vm: ManiacdViewModel = viewModel(
        factory = ManiacdViewModel.Factory(repository, apiKeyVault, aiServiceRouter)
    )
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val dashboardState by vm.dashboardState.collectAsStateWithLifecycle()
    val aiConfig by vm.aiConfig.collectAsStateWithLifecycle()
    val snapState by vm.snapState.collectAsStateWithLifecycle()
    val coachMessages by vm.coachMessages.collectAsStateWithLifecycle()
    val isCoachTyping by vm.isCoachTyping.collectAsStateWithLifecycle()
    val keyTestState by vm.keyTestState.collectAsStateWithLifecycle()

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = SurfaceLight,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                BottomTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = { navigateToTab(tab.route) },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomTab.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomTab.HOME.route) {
                HomeScreen(
                    state = dashboardState,
                    aiConfig = aiConfig,
                    onLogCatalogFood = vm::logCatalogFood,
                    onDeleteMeal = vm::deleteMeal,
                    onAdjustWater = vm::adjustWater,
                    onAddSteps = vm::addSteps,
                    onUpdateSleep = vm::updateSleep,
                    onLogWorkout = vm::logWorkout,
                    onOpenSnap = { navigateToTab(BottomTab.SNAP.route) },
                    onOpenApiKeys = { navigateToTab(BottomTab.API_KEYS.route) }
                )
            }
            composable(BottomTab.SNAP.route) {
                SnapScreen(
                    aiConfig = aiConfig,
                    snapState = snapState,
                    onImageSelected = vm::onFoodImageSelected,
                    onAnalyze = vm::analyzeSelectedFoodImage,
                    onLogResult = vm::logSnapResult,
                    onReset = vm::resetSnap,
                    onNavigateToApiKeys = { navigateToTab(BottomTab.API_KEYS.route) }
                )
            }
            composable(BottomTab.COACH.route) {
                CoachScreen(
                    aiConfig = aiConfig,
                    messages = coachMessages,
                    isTyping = isCoachTyping,
                    onSendMessage = vm::askCoach,
                    onNavigateToApiKeys = { navigateToTab(BottomTab.API_KEYS.route) }
                )
            }
            composable(BottomTab.PROGRESS.route) {
                ProgressScreen(
                    state = dashboardState,
                    onLogWeight = vm::logWeight,
                    onDeleteWorkout = vm::deleteWorkout
                )
            }
            composable(BottomTab.API_KEYS.route) {
                ApiKeysScreen(
                    aiConfig = aiConfig,
                    keyTestState = keyTestState,
                    profile = dashboardState.profile,
                    onSelectProvider = vm::selectProvider,
                    onSelectModel = vm::selectModel,
                    onSaveKey = vm::saveApiKey,
                    onRemoveKey = vm::removeApiKey,
                    onTestKey = vm::testProviderKey,
                    onSaveProfile = vm::saveProfile
                )
            }
        }
    }
}
