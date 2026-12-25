package com.example.viewmodel

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bluetooth.BluetoothHidController
import com.example.bluetooth.HidReportDescriptor
import com.example.data.PreferencesRepository
import com.example.model.ActiveKeyMapping
import com.example.model.DevicePresetId
import com.example.model.HapticStrength
import com.example.model.HidConnectionState
import com.example.model.HidKeyAction
import com.example.model.HidPacketLogEntry
import com.example.model.InputSource
import com.example.model.PairedDeviceUi
import com.example.model.SwipeAxis
import com.example.model.TouchPadLayout
import com.example.model.TurnDirection
import com.example.model.UserPreferences
import com.example.ui.theme.ThemeMode
import com.example.util.HapticFeedbackHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TurnPulseEvent(
    val eventId: Long,
    val direction: TurnDirection,
    val keyShortCode: String,
    val source: InputSource,
    val deliveredOverBluetooth: Boolean,
)

data class SessionRuntimeState(
    val readingSeconds: Long = 0L,
    val isReadingTimerRunning: Boolean = false,
    val pagesTurned: Int = 0,
    val isAutoTurnRunning: Boolean = false,
    val autoTurnProgress: Float = 0f,
    val autoTurnRemainingSec: Int = 15,
    val isBlindLocked: Boolean = false,
    val lastTurnPulse: TurnPulseEvent? = null,
    val statusBannerMessage: String? = null,
    val packetLog: List<HidPacketLogEntry> = emptyList(),
)

data class PageTurnerUiState(
    val preferences: UserPreferences = UserPreferences(),
    val activeMapping: ActiveKeyMapping = UserPreferences().resolveActiveMapping(),
    val connectionState: HidConnectionState = HidConnectionState.ReadyUnpaired,
    val pairedDevices: List<PairedDeviceUi> = emptyList(),
    val isHidRegistered: Boolean = false,
    val session: SessionRuntimeState = SessionRuntimeState(),
)

class PageTurnerViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = PreferencesRepository(application)
    val hidController = BluetoothHidController(application)
    private val hapticHelper = HapticFeedbackHelper(application)

    private val runtimeState = MutableStateFlow(SessionRuntimeState())

    private var readingTimerJob: Job? = null
    private var autoTurnJob: Job? = null
    private var autoReconnectJob: Job? = null
    private var lastVolumeEventElapsedMs: Long = 0L
    private var lastAutoReconnectSequenceMs: Long = 0L
    private var eventSequence: Long = 0L
    private var wasPreviouslyConnected: Boolean = false
    private var manuallyDisconnectedThisSession: Boolean = false

    private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    val uiState: StateFlow<PageTurnerUiState> = combine(
        preferencesRepository.preferencesFlow,
        hidController.connectionState,
        hidController.pairedDevices,
        hidController.isHidAppRegistered,
        runtimeState,
    ) { prefs, connState, paired, registered, runtime ->
        PageTurnerUiState(
            preferences = prefs,
            activeMapping = prefs.resolveActiveMapping(),
            connectionState = connState,
            pairedDevices = paired,
            isHidRegistered = registered,
            session = runtime,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PageTurnerUiState(),
    )

    init {
        viewModelScope.launch {
            hidController.connectionState.collect { state ->
                if (state is HidConnectionState.Connected) {
                    wasPreviouslyConnected = true
                    manuallyDisconnectedThisSession = false
                    autoReconnectJob?.cancel()
                    if (!hidController.isAddressAudioOnly(state.deviceAddress)) {
                        preferencesRepository.setLastConnectedDevice(
                            address = state.deviceAddress,
                            name = state.deviceName,
                        )
                    }
                } else {
                    if (wasPreviouslyConnected && runtimeState.value.isAutoTurnRunning) {
                        stopAutoTurn()
                        runtimeState.update {
                            it.copy(statusBannerMessage = "连接已断开，自动翻页已安全暂停")
                        }
                    }
                    wasPreviouslyConnected = false
                }
            }
        }

        viewModelScope.launch {
            combine(
                hidController.isHidAppRegistered,
                hidController.connectionState,
                preferencesRepository.preferencesFlow,
            ) { registered, connState, prefs ->
                Triple(registered, connState, prefs)
            }.collect { (registered, connState, prefs) ->
                if (registered &&
                    connState is HidConnectionState.ReadyUnpaired &&
                    prefs.autoReconnectEnabled &&
                    !manuallyDisconnectedThisSession &&
                    prefs.lastConnectedAddress.isNotBlank()
                ) {
                    scheduleAutoReconnect(prefs.lastConnectedAddress)
                }
            }
        }
    }

    private fun scheduleAutoReconnect(address: String) {
        if (autoReconnectJob?.isActive == true) return
        val now = SystemClock.elapsedRealtime()
        if (lastAutoReconnectSequenceMs != 0L && now - lastAutoReconnectSequenceMs < AUTO_RECONNECT_COOLDOWN_MS) {
            return
        }
        if (!hidController.isBondedDevice(address) || hidController.isAddressAudioOnly(address)) {
            return
        }
        lastAutoReconnectSequenceMs = now
        autoReconnectJob = viewModelScope.launch {
            delay(350L)
            if (manuallyDisconnectedThisSession || hidController.connectionState.value !is HidConnectionState.ReadyUnpaired) {
                return@launch
            }
            hidController.connectToDevice(address)
            delay(2_500L)
            if (!manuallyDisconnectedThisSession &&
                hidController.isHidAppRegistered.value &&
                hidController.connectionState.value is HidConnectionState.ReadyUnpaired
            ) {
                hidController.connectToDevice(address)
            }
        }
    }

    fun refreshBluetoothState() {
        if (!manuallyDisconnectedThisSession) {
            lastAutoReconnectSequenceMs = 0L
        }
        hidController.refreshState()
        val state = uiState.value
        if (state.isHidRegistered &&
            state.connectionState is HidConnectionState.ReadyUnpaired &&
            state.preferences.autoReconnectEnabled &&
            !manuallyDisconnectedThisSession &&
            state.preferences.lastConnectedAddress.isNotBlank()
        ) {
            scheduleAutoReconnect(state.preferences.lastConnectedAddress)
        }
    }

    fun connectToDevice(address: String) {
        manuallyDisconnectedThisSession = false
        autoReconnectJob?.cancel()
        val started = hidController.connectToDevice(address)
        if (!started) {
            runtimeState.update {
                it.copy(statusBannerMessage = "无法发起连接，请确认电纸书蓝牙已开启")
            }
        }
    }

    fun disconnectDevice() {
        manuallyDisconnectedThisSession = true
        autoReconnectJob?.cancel()
        stopAutoTurn()
        hidController.disconnect()
    }

    fun triggerPageTurn(direction: TurnDirection, source: InputSource) {
        val current = uiState.value
        val mapping = current.activeMapping
        val action = when (direction) {
            TurnDirection.NEXT -> mapping.nextKey
            TurnDirection.PREV -> mapping.prevKey
            TurnDirection.EXTRA -> mapping.extraKey
        }

        hapticHelper.performTurnFeedback(current.preferences.hapticStrength, direction)

        if (!runtimeState.value.isReadingTimerRunning) {
            startReadingTimer()
        }

        viewModelScope.launch {
            val delivered = hidController.sendKeyPress(action)
            val (reportId, downPayload) = HidReportDescriptor.buildKeyDownReport(action)
            val seq = ++eventSequence
            val logEntry = HidPacketLogEntry(
                id = seq,
                timestamp = timeFormatter.format(Date()),
                sourceLabel = source.label,
                actionLabel = action.shortCode,
                reportIdHex = String.format("0x%02X", reportId),
                payloadHex = HidReportDescriptor.formatHex(downPayload),
                deliveredOverBluetooth = delivered,
            )

            runtimeState.update { state ->
                val updatedPages = when (direction) {
                    TurnDirection.NEXT -> state.pagesTurned + 1
                    TurnDirection.PREV -> (state.pagesTurned - 1).coerceAtLeast(0)
                    TurnDirection.EXTRA -> state.pagesTurned
                }
                state.copy(
                    pagesTurned = updatedPages,
                    lastTurnPulse = TurnPulseEvent(
                        eventId = seq,
                        direction = direction,
                        keyShortCode = action.shortCode,
                        source = source,
                        deliveredOverBluetooth = delivered,
                    ),
                    packetLog = (listOf(logEntry) + state.packetLog).take(MAX_LOG_ENTRIES),
                )
            }
        }
    }

    /**
     * Handles intercepted hardware volume keys from MainActivity.
     * Returns true when consumed so system volume does not change.
     */
    fun handleVolumeKey(isVolumeDown: Boolean): Boolean {
        val prefs = uiState.value.preferences
        if (!prefs.volumeKeyEnabled) return false

        val now = SystemClock.elapsedRealtime()
        if (now - lastVolumeEventElapsedMs < VOLUME_THROTTLE_MS) {
            return true
        }
        lastVolumeEventElapsedMs = now

        val direction = if (prefs.invertVolumeKeys) {
            if (isVolumeDown) TurnDirection.NEXT else TurnDirection.PREV
        } else {
            if (isVolumeDown) TurnDirection.PREV else TurnDirection.NEXT
        }
        triggerPageTurn(direction, InputSource.VOLUME_KEY)
        return true
    }

    // === Reading Session Timer ===

    fun toggleReadingTimer() {
        if (runtimeState.value.isReadingTimerRunning) {
            pauseReadingTimer()
        } else {
            startReadingTimer()
        }
    }

    private fun startReadingTimer() {
        if (readingTimerJob?.isActive == true) return
        runtimeState.update { it.copy(isReadingTimerRunning = true) }
        readingTimerJob = viewModelScope.launch {
            while (isActive) {
                delay(1_000L)
                runtimeState.update { it.copy(readingSeconds = it.readingSeconds + 1L) }
            }
        }
    }

    private fun pauseReadingTimer() {
        readingTimerJob?.cancel()
        readingTimerJob = null
        runtimeState.update { it.copy(isReadingTimerRunning = false) }
    }

    fun resetReadingSession() {
        pauseReadingTimer()
        runtimeState.update {
            it.copy(
                readingSeconds = 0L,
                pagesTurned = 0,
            )
        }
    }

    // === Auto-Turn Timer ===

    fun toggleAutoTurn() {
        if (runtimeState.value.isAutoTurnRunning) {
            stopAutoTurn()
        } else {
            startAutoTurn()
        }
    }

    private fun startAutoTurn() {
        autoTurnJob?.cancel()
        val intervalSec = uiState.value.preferences.autoTurnIntervalSec.coerceIn(3, 120)
        runtimeState.update {
            it.copy(
                isAutoTurnRunning = true,
                autoTurnProgress = 0f,
                autoTurnRemainingSec = intervalSec,
            )
        }
        if (!runtimeState.value.isReadingTimerRunning) {
            startReadingTimer()
        }

        autoTurnJob = viewModelScope.launch {
            while (isActive) {
                val targetSec = uiState.value.preferences.autoTurnIntervalSec.coerceIn(3, 120)
                val totalSteps = targetSec * 10
                for (step in 1..totalSteps) {
                    delay(100L)
                    val remaining = ((totalSteps - step) + 9) / 10
                    runtimeState.update {
                        it.copy(
                            autoTurnProgress = step.toFloat() / totalSteps.toFloat(),
                            autoTurnRemainingSec = remaining.coerceAtLeast(1),
                        )
                    }
                }
                triggerPageTurn(TurnDirection.NEXT, InputSource.AUTO_TIMER)
                runtimeState.update { it.copy(autoTurnProgress = 0f) }
            }
        }
    }

    fun stopAutoTurn() {
        autoTurnJob?.cancel()
        autoTurnJob = null
        val defaultSec = uiState.value.preferences.autoTurnIntervalSec
        runtimeState.update {
            it.copy(
                isAutoTurnRunning = false,
                autoTurnProgress = 0f,
                autoTurnRemainingSec = defaultSec,
            )
        }
    }

    fun pauseAutoTurnForBackground() {
        if (runtimeState.value.isAutoTurnRunning) {
            stopAutoTurn()
        }
    }

    fun adjustAutoTurnInterval(deltaSeconds: Int) {
        val current = uiState.value.preferences.autoTurnIntervalSec
        val updated = (current + deltaSeconds).coerceIn(3, 120)
        viewModelScope.launch {
            preferencesRepository.setAutoTurnIntervalSec(updated)
            if (!runtimeState.value.isAutoTurnRunning) {
                runtimeState.update { it.copy(autoTurnRemainingSec = updated) }
            }
        }
    }

    fun setAutoTurnInterval(seconds: Int) {
        val clamped = seconds.coerceIn(3, 120)
        viewModelScope.launch {
            preferencesRepository.setAutoTurnIntervalSec(clamped)
            if (!runtimeState.value.isAutoTurnRunning) {
                runtimeState.update { it.copy(autoTurnRemainingSec = clamped) }
            }
        }
    }

    // === Blind Lock & Logs ===

    fun setBlindLocked(locked: Boolean) {
        runtimeState.update { it.copy(isBlindLocked = locked) }
    }

    fun clearStatusBanner() {
        runtimeState.update { it.copy(statusBannerMessage = null) }
    }

    fun clearPacketLog() {
        runtimeState.update { it.copy(packetLog = emptyList()) }
    }

    // === Preference Mutations ===

    fun selectPreset(presetId: DevicePresetId) {
        viewModelScope.launch { preferencesRepository.selectPreset(presetId) }
    }

    fun updateCustomKeys(next: HidKeyAction, prev: HidKeyAction, extra: HidKeyAction) {
        viewModelScope.launch { preferencesRepository.updateCustomKeys(next, prev, extra) }
    }

    fun setVolumeKeyEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setVolumeKeyEnabled(enabled) }
    }

    fun setInvertVolumeKeys(invert: Boolean) {
        viewModelScope.launch { preferencesRepository.setInvertVolumeKeys(invert) }
    }

    fun setSwipeEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSwipeEnabled(enabled) }
    }

    fun setSwipeAxis(axis: SwipeAxis) {
        viewModelScope.launch { preferencesRepository.setSwipeAxis(axis) }
    }

    fun setInvertSwipe(invert: Boolean) {
        viewModelScope.launch { preferencesRepository.setInvertSwipe(invert) }
    }

    fun setPadLayout(layout: TouchPadLayout) {
        viewModelScope.launch { preferencesRepository.setPadLayout(layout) }
    }

    fun setHapticStrength(strength: HapticStrength) {
        viewModelScope.launch { preferencesRepository.setHapticStrength(strength) }
    }

    fun setKeepScreenAwake(awake: Boolean) {
        viewModelScope.launch { preferencesRepository.setKeepScreenAwake(awake) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setAutoReconnectEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoReconnectEnabled(enabled)
            if (enabled) {
                manuallyDisconnectedThisSession = false
                lastAutoReconnectSequenceMs = 0L
            } else {
                autoReconnectJob?.cancel()
            }
        }
    }

    fun clearLastConnectedDevice() {
        autoReconnectJob?.cancel()
        viewModelScope.launch {
            preferencesRepository.clearLastConnectedDevice()
        }
    }

    fun toggleLightNightTheme() {
        val next = when (uiState.value.preferences.themeMode) {
            ThemeMode.PAPER_LIGHT -> ThemeMode.INK_NIGHT
            ThemeMode.INK_NIGHT -> ThemeMode.PAPER_LIGHT
            ThemeMode.SYSTEM -> ThemeMode.INK_NIGHT
        }
        setThemeMode(next)
    }

    override fun onCleared() {
        super.onCleared()
        readingTimerJob?.cancel()
        autoTurnJob?.cancel()
        autoReconnectJob?.cancel()
        hidController.release()
    }

    companion object {
        private const val VOLUME_THROTTLE_MS = 180L
        private const val AUTO_RECONNECT_COOLDOWN_MS = 10_000L
        private const val MAX_LOG_ENTRIES = 12
    }
}
