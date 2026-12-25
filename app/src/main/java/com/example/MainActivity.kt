package com.example

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.HidConnectionState
import com.example.model.InputSource
import com.example.model.TurnDirection
import com.example.ui.screens.DevicesPresetsScreen
import com.example.ui.screens.RemoteScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.InkTurnTheme
import com.example.ui.theme.LocalInkColors
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.PaperCanvas
import com.example.viewmodel.PageTurnerViewModel

enum class InkDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    REMOTE("remote", R.string.nav_remote, Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    DEVICES("devices", R.string.nav_devices, Icons.Filled.Bluetooth, Icons.Outlined.Bluetooth),
    SETTINGS("settings", R.string.nav_settings, Icons.Filled.Tune, Icons.Outlined.Tune),
}

class MainActivity : ComponentActivity() {

    private val viewModel: PageTurnerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            InkTurnTheme(themeMode = uiState.preferences.themeMode) {
                val inkColors = LocalInkColors.current

                LaunchedEffect(inkColors.isDark) {
                    val barColor = if (inkColors.isDark) ObsidianCanvas.toArgb() else PaperCanvas.toArgb()
                    enableEdgeToEdge(
                        statusBarStyle = if (inkColors.isDark) {
                            SystemBarStyle.dark(barColor)
                        } else {
                            SystemBarStyle.light(barColor, barColor)
                        },
                        navigationBarStyle = if (inkColors.isDark) {
                            SystemBarStyle.dark(barColor)
                        } else {
                            SystemBarStyle.light(barColor, barColor)
                        },
                    )
                }

                LaunchedEffect(uiState.preferences.keepScreenAwake) {
                    if (uiState.preferences.keepScreenAwake) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                }

                InkTurnAppShell(
                    viewModel = viewModel,
                    onOpenBluetoothSettings = {
                        runCatching {
                            startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                        }
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshBluetoothState()
    }

    override fun onStop() {
        super.onStop()
        viewModel.pauseAutoTurnForBackground()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val code = event.keyCode
        if (code == KeyEvent.KEYCODE_VOLUME_DOWN || code == KeyEvent.KEYCODE_VOLUME_UP) {
            if (viewModel.uiState.value.preferences.volumeKeyEnabled) {
                if (event.action == KeyEvent.ACTION_DOWN) {
                    viewModel.handleVolumeKey(isVolumeDown = code == KeyEvent.KEYCODE_VOLUME_DOWN)
                }
                // Consume both DOWN and UP so system volume HUD never interrupts reading.
                return true
            }
        }
        return super.dispatchKeyEvent(event)
    }
}

@Composable
private fun InkTurnAppShell(
    viewModel: PageTurnerViewModel,
    onOpenBluetoothSettings: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(InkDestination.REMOTE) }
    val snackbarHostState = remember { SnackbarHostState() }

    val btPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        viewModel.refreshBluetoothState()
    }

    val btEnableLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.refreshBluetoothState()
    }

    val btDiscoverableLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.refreshBluetoothState()
    }

    fun handlePermissionsOrBluetoothAction(openDevicesWhenReady: Boolean) {
        when (uiState.connectionState) {
            HidConnectionState.PermissionRequired -> {
                val perms = viewModel.hidController.requiredPermissions()
                if (perms.isNotEmpty()) {
                    btPermissionLauncher.launch(perms)
                } else {
                    viewModel.refreshBluetoothState()
                }
            }
            HidConnectionState.BluetoothDisabled -> {
                if (!viewModel.hidController.hasBluetoothPermissions()) {
                    val perms = viewModel.hidController.requiredPermissions()
                    if (perms.isNotEmpty()) btPermissionLauncher.launch(perms)
                } else {
                    runCatching {
                        btEnableLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                    }
                }
            }
            else -> {
                if (openDevicesWhenReady) {
                    currentTab = InkDestination.DEVICES
                } else {
                    viewModel.refreshBluetoothState()
                }
            }
        }
    }

    fun requestDiscoverable() {
        if (!viewModel.hidController.hasBluetoothPermissions()) {
            val perms = viewModel.hidController.requiredPermissions()
            if (perms.isNotEmpty()) {
                btPermissionLauncher.launch(perms)
                return
            }
        }
        val intent = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
            putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 120)
        }
        runCatching {
            btDiscoverableLauncher.launch(intent)
        }
    }

    LaunchedEffect(uiState.session.statusBannerMessage) {
        val msg = uiState.session.statusBannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    BackHandler(enabled = currentTab != InkDestination.REMOTE && !uiState.session.isBlindLocked) {
        currentTab = InkDestination.REMOTE
    }

    val isLocked = uiState.session.isBlindLocked

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && !isLocked) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        InkDestination.entries.forEach { destination ->
                            val selected = currentTab == destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = destination },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                        contentDescription = stringResource(destination.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(destination.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("nav_${destination.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail && !isLocked) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        InkDestination.entries.forEach { destination ->
                            val selected = currentTab == destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = destination },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                        contentDescription = stringResource(destination.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(destination.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("nav_${destination.route}"),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        InkDestination.REMOTE -> RemoteScreen(
                            uiState = uiState,
                            onConnectionPillClick = { handlePermissionsOrBluetoothAction(openDevicesWhenReady = true) },
                            onTurnPage = { dir, src -> viewModel.triggerPageTurn(dir, src) },
                            onToggleReadingTimer = viewModel::toggleReadingTimer,
                            onResetReadingSession = viewModel::resetReadingSession,
                            onToggleAutoTurn = viewModel::toggleAutoTurn,
                            onAdjustAutoInterval = viewModel::adjustAutoTurnInterval,
                            onSelectPreset = viewModel::selectPreset,
                            onToggleTheme = viewModel::toggleLightNightTheme,
                            onSetBlindLocked = viewModel::setBlindLocked,
                        )

                        InkDestination.DEVICES -> DevicesPresetsScreen(
                            uiState = uiState,
                            onRequestPermissionsOrEnable = { handlePermissionsOrBluetoothAction(openDevicesWhenReady = false) },
                            onMakeDiscoverable = ::requestDiscoverable,
                            onOpenSystemBluetoothSettings = onOpenBluetoothSettings,
                            onRefreshDevices = viewModel::refreshBluetoothState,
                            onConnectDevice = viewModel::connectToDevice,
                            onDisconnectDevice = viewModel::disconnectDevice,
                            onSelectPreset = viewModel::selectPreset,
                            onUpdateCustomKeys = viewModel::updateCustomKeys,
                            onTestTurnNext = {
                                viewModel.triggerPageTurn(TurnDirection.NEXT, InputSource.TEST_BUTTON)
                            },
                            onClearPacketLog = viewModel::clearPacketLog,
                        )

                        InkDestination.SETTINGS -> SettingsScreen(
                            uiState = uiState,
                            onSetAutoReconnectEnabled = viewModel::setAutoReconnectEnabled,
                            onClearLastConnectedDevice = viewModel::clearLastConnectedDevice,
                            onSetVolumeKeyEnabled = viewModel::setVolumeKeyEnabled,
                            onSetInvertVolumeKeys = viewModel::setInvertVolumeKeys,
                            onSetSwipeEnabled = viewModel::setSwipeEnabled,
                            onSetSwipeAxis = viewModel::setSwipeAxis,
                            onSetInvertSwipe = viewModel::setInvertSwipe,
                            onSetPadLayout = viewModel::setPadLayout,
                            onSetHapticStrength = viewModel::setHapticStrength,
                            onSetKeepScreenAwake = viewModel::setKeepScreenAwake,
                            onSetAutoTurnInterval = viewModel::setAutoTurnInterval,
                            onSetThemeMode = viewModel::setThemeMode,
                        )
                    }
                }
            }
        }
    }
}
