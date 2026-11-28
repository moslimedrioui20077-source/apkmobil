package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.ThemeMode
import com.example.ui.screens.CalculatorConverterScreen
import com.example.ui.screens.DeviceDashboardScreen
import com.example.ui.screens.FocusTimerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.strings.AppLanguage
import com.example.ui.strings.AppStringsProvider
import com.example.ui.theme.JawaliTheme
import com.example.ui.viewmodel.JawaliViewModel
import com.example.ui.viewmodel.MainTab

object JawaliRoutes {
    const val ROUTE_DEVICE = "device"
    const val ROUTE_FOCUS = "focus"
    const val ROUTE_TOOLS = "tools"
    const val ROUTE_SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: JawaliViewModel = viewModel()
            val prefs by vm.preferences.collectAsStateWithLifecycle()
            val darkTheme = when (prefs.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            val layoutDirection = if (prefs.language == AppLanguage.ARABIC) {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                JawaliTheme(darkTheme = darkTheme) {
                    JawaliAppShell(viewModel = vm)
                }
            }
        }
    }
}

private data class NavItem(
    val tab: MainTab,
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JawaliAppShell(viewModel: JawaliViewModel) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val battery by viewModel.battery.collectAsStateWithLifecycle()
    val storage by viewModel.storage.collectAsStateWithLifecycle()
    val network by viewModel.network.collectAsStateWithLifecycle()
    val toolsSubTab by viewModel.toolsSubTab.collectAsStateWithLifecycle()
    val isTorchOn by viewModel.isTorchOn.collectAsStateWithLifecycle()
    val isHardwareLabOpen by viewModel.isHardwareLabOpen.collectAsStateWithLifecycle()
    val isScreenTestActive by viewModel.isScreenTestActive.collectAsStateWithLifecycle()
    val focusState by viewModel.focusState.collectAsStateWithLifecycle()
    val calcState by viewModel.calcState.collectAsStateWithLifecycle()
    val converterState by viewModel.converterState.collectAsStateWithLifecycle()

    val strings = AppStringsProvider.get(prefs.language)
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    fun navigateToRoute(route: String, tab: MainTab) {
        viewModel.selectTab(tab)
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun routeForTab(tab: MainTab): String = when (tab) {
        MainTab.DEVICE -> JawaliRoutes.ROUTE_DEVICE
        MainTab.FOCUS -> JawaliRoutes.ROUTE_FOCUS
        MainTab.TOOLS -> JawaliRoutes.ROUTE_TOOLS
        MainTab.SETTINGS -> JawaliRoutes.ROUTE_SETTINGS
    }

    val navItems = listOf(
        NavItem(
            tab = MainTab.DEVICE,
            route = JawaliRoutes.ROUTE_DEVICE,
            label = strings.navDevice,
            selectedIcon = Icons.Rounded.PhoneAndroid,
            unselectedIcon = Icons.Outlined.PhoneAndroid,
            testTag = "nav_device"
        ),
        NavItem(
            tab = MainTab.FOCUS,
            route = JawaliRoutes.ROUTE_FOCUS,
            label = strings.navFocus,
            selectedIcon = Icons.Rounded.Timer,
            unselectedIcon = Icons.Outlined.Timer,
            testTag = "nav_focus"
        ),
        NavItem(
            tab = MainTab.TOOLS,
            route = JawaliRoutes.ROUTE_TOOLS,
            label = strings.navTools,
            selectedIcon = Icons.Rounded.Build,
            unselectedIcon = Icons.Outlined.Build,
            testTag = "nav_tools"
        ),
        NavItem(
            tab = MainTab.SETTINGS,
            route = JawaliRoutes.ROUTE_SETTINGS,
            label = strings.navSettings,
            selectedIcon = Icons.Rounded.Settings,
            unselectedIcon = Icons.Outlined.Settings,
            testTag = "nav_settings"
        )
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (!isScreenTestActive) {
                    CenterAlignedTopAppBar(
                        title = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = strings.appTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.appSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                }
            },
            bottomBar = {
                if (!useRail && !isScreenTestActive) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToRoute(item.route, item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !isScreenTestActive) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToRoute(item.route, item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = if (isScreenTestActive) {
                        Modifier.fillMaxSize()
                    } else {
                        Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    }

                    NavHost(
                        navController = navController,
                        startDestination = JawaliRoutes.ROUTE_DEVICE,
                        modifier = contentModifier
                    ) {
                        composable(JawaliRoutes.ROUTE_DEVICE) {
                            DeviceDashboardScreen(
                                strings = strings,
                                battery = battery,
                                storage = storage,
                                network = network,
                                specs = viewModel.specs,
                                isTorchOn = isTorchOn,
                                isHardwareLabOpen = isHardwareLabOpen,
                                isScreenTestActive = isScreenTestActive,
                                onToggleTorch = viewModel::toggleTorch,
                                onRefreshStorage = viewModel::refreshStorage,
                                onOpenHardwareLab = viewModel::setHardwareLabOpen,
                                onSetScreenTestActive = viewModel::setScreenTestActive,
                                onTestHaptic = viewModel::testHaptic,
                                onNavigateTab = { tab -> navigateToRoute(routeForTab(tab), tab) },
                                onNavigateTool = { subTab ->
                                    viewModel.openToolShortcut(subTab)
                                    navigateToRoute(JawaliRoutes.ROUTE_TOOLS, MainTab.TOOLS)
                                }
                            )
                        }
                        composable(JawaliRoutes.ROUTE_FOCUS) {
                            FocusTimerScreen(
                                strings = strings,
                                state = focusState,
                                onSelectMode = viewModel::selectFocusMode,
                                onToggleRun = viewModel::toggleFocusTimer,
                                onReset = viewModel::resetFocusTimer,
                                onLap = viewModel::recordStopwatchLap
                            )
                        }
                        composable(JawaliRoutes.ROUTE_TOOLS) {
                            CalculatorConverterScreen(
                                strings = strings,
                                language = prefs.language,
                                subTab = toolsSubTab,
                                calcState = calcState,
                                converterState = converterState,
                                onSelectSubTab = viewModel::selectToolsSubTab,
                                onCalcKey = viewModel::onCalcKey,
                                onApplyHistory = viewModel::applyHistoryResult,
                                onSelectConverterCategory = viewModel::selectConverterCategory,
                                onUpdateConverterInput = viewModel::updateConverterInput,
                                onSelectFromUnit = viewModel::selectFromUnit,
                                onSelectToUnit = viewModel::selectToUnit,
                                onSwapUnits = viewModel::swapConverterUnits
                            )
                        }
                        composable(JawaliRoutes.ROUTE_SETTINGS) {
                            SettingsScreen(
                                strings = strings,
                                preferences = prefs,
                                onSetLanguage = viewModel::setLanguage,
                                onSetThemeMode = viewModel::setThemeMode,
                                onSetHapticsEnabled = viewModel::setHapticsEnabled
                            )
                        }
                    }
                }
            }
        }
    }
}
