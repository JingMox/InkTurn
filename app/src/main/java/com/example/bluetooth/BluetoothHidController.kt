package com.example.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.example.model.HidConnectionState
import com.example.model.HidKeyAction
import com.example.model.PairedDeviceUi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.Executors

/**
 * Manages the Android native BluetoothHidDevice profile so the phone acts as a
 * standard wireless Bluetooth Keyboard + Consumer Control page turner.
 */
class BluetoothHidController(
    private val context: Context,
) {
    private val bluetoothManager: BluetoothManager? =
        context.getSystemService(BluetoothManager::class.java)
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    private val _connectionState = MutableStateFlow<HidConnectionState>(HidConnectionState.ReadyUnpaired)
    val connectionState: StateFlow<HidConnectionState> = _connectionState.asStateFlow()

    private val _pairedDevices = MutableStateFlow<List<PairedDeviceUi>>(emptyList())
    val pairedDevices: StateFlow<List<PairedDeviceUi>> = _pairedDevices.asStateFlow()

    private val _isHidAppRegistered = MutableStateFlow(false)
    val isHidAppRegistered: StateFlow<Boolean> = _isHidAppRegistered.asStateFlow()

    private val sendMutex = Mutex()
    private val callbackExecutor = Executors.newSingleThreadExecutor()

    private var hidDevice: BluetoothHidDevice? = null
    private var connectedHost: BluetoothDevice? = null
    private var receiverRegistered = false

    private val bluetoothStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                BluetoothAdapter.ACTION_STATE_CHANGED,
                BluetoothDevice.ACTION_BOND_STATE_CHANGED -> refreshState()
            }
        }
    }

    init {
        registerReceivers()
        refreshState()
    }

    private fun registerReceivers() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
        }
        runCatching {
            ContextCompat.registerReceiver(
                context,
                bluetoothStateReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
            receiverRegistered = true
        }
    }

    fun requiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_ADVERTISE,
            )
        } else {
            emptyArray()
        }
    }

    fun hasBluetoothPermissions(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        return requiredPermissions().all { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshState() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            _connectionState.value = HidConnectionState.UnsupportedApi
            _pairedDevices.value = emptyList()
            return
        }
        val adapter = bluetoothAdapter
        if (adapter == null) {
            _connectionState.value = HidConnectionState.BluetoothUnavailable
            _pairedDevices.value = emptyList()
            return
        }
        if (!hasBluetoothPermissions()) {
            _connectionState.value = HidConnectionState.PermissionRequired
            _pairedDevices.value = emptyList()
            return
        }
        if (!adapter.isEnabled) {
            connectedHost = null
            _isHidAppRegistered.value = false
            _connectionState.value = HidConnectionState.BluetoothDisabled
            _pairedDevices.value = emptyList()
            return
        }

        refreshPairedDevicesList()
        ensureHidProfileProxy()
        updateConnectionStateFromHost()
    }

    @SuppressLint("MissingPermission")
    fun refreshPairedDevicesList() {
        val adapter = bluetoothAdapter ?: return
        if (!hasBluetoothPermissions() || !adapter.isEnabled) {
            _pairedDevices.value = emptyList()
            return
        }
        try {
            val activeAddr = connectedHost?.address
            val bonded = adapter.bondedDevices.orEmpty()
                .map { device ->
                    PairedDeviceUi(
                        name = device.name?.takeIf { it.isNotBlank() } ?: "未知蓝牙设备",
                        address = device.address ?: "",
                        isConnected = device.address == activeAddr,
                        isAudioOnly = isAudioDevice(device),
                    )
                }
                .sortedWith(
                    compareByDescending<PairedDeviceUi> { it.isConnected }
                        .thenBy { it.isAudioOnly }
                        .thenBy { it.name },
                )
            _pairedDevices.value = bonded
        } catch (e: SecurityException) {
            Log.w(TAG, "Permission missing while querying bonded devices", e)
            _connectionState.value = HidConnectionState.PermissionRequired
        }
    }

    @SuppressLint("MissingPermission")
    fun isBondedDevice(address: String): Boolean {
        val adapter = bluetoothAdapter ?: return false
        if (address.isBlank() || !hasBluetoothPermissions() || !adapter.isEnabled) return false
        return runCatching {
            adapter.bondedDevices.orEmpty().any { it.address.equals(address, ignoreCase = true) }
        }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    fun isAddressAudioOnly(address: String): Boolean {
        val adapter = bluetoothAdapter ?: return false
        if (address.isBlank() || !hasBluetoothPermissions() || !adapter.isEnabled) return false
        return runCatching {
            val device = adapter.bondedDevices.orEmpty()
                .firstOrNull { it.address.equals(address, ignoreCase = true) }
                ?: adapter.getRemoteDevice(address)
            isAudioDevice(device)
        }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    private fun isAudioDevice(device: BluetoothDevice): Boolean {
        return runCatching {
            device.bluetoothClass?.majorDeviceClass == BluetoothClass.Device.Major.AUDIO_VIDEO
        }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    private fun ensureHidProfileProxy() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val adapter = bluetoothAdapter ?: return
        if (!hasBluetoothPermissions() || !adapter.isEnabled) return
        if (hidDevice != null) {
            if (!_isHidAppRegistered.value) {
                registerHidApplication(hidDevice!!)
            }
            return
        }
        try {
            adapter.getProfileProxy(context, serviceListener, BluetoothProfile.HID_DEVICE)
        } catch (e: SecurityException) {
            Log.w(TAG, "SecurityException getting HID_DEVICE proxy", e)
            _connectionState.value = HidConnectionState.PermissionRequired
        }
    }

    private val serviceListener = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                profile == BluetoothProfile.HID_DEVICE &&
                proxy is BluetoothHidDevice
            ) {
                hidDevice = proxy
                registerHidApplication(proxy)
            }
        }

        override fun onServiceDisconnected(profile: Int) {
            if (profile == BluetoothProfile.HID_DEVICE) {
                hidDevice = null
                connectedHost = null
                _isHidAppRegistered.value = false
                refreshState()
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    @SuppressLint("MissingPermission")
    private fun registerHidApplication(proxy: BluetoothHidDevice) {
        if (!hasBluetoothPermissions()) return
        val sdpSettings = BluetoothHidDeviceAppSdpSettings(
            "InkTurn Page Turner",
            "Bluetooth E-Reader Remote",
            "InkTurn",
            BluetoothHidDevice.SUBCLASS1_KEYBOARD,
            HidReportDescriptor.COMPOSITE_DESCRIPTOR,
        )
        try {
            proxy.registerApp(sdpSettings, null, null, callbackExecutor, hidCallback)
        } catch (e: SecurityException) {
            Log.w(TAG, "SecurityException registering HID app", e)
            _connectionState.value = HidConnectionState.PermissionRequired
        } catch (e: Exception) {
            Log.e(TAG, "Failed registering HID app", e)
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private val hidCallback = object : BluetoothHidDevice.Callback() {
        @SuppressLint("MissingPermission")
        override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
            _isHidAppRegistered.value = registered
            if (registered) {
                try {
                    val alreadyConnected = hidDevice?.connectedDevices.orEmpty().firstOrNull()
                    if (alreadyConnected != null) {
                        connectedHost = alreadyConnected
                    } else if (pluggedDevice != null &&
                        hidDevice?.getConnectionState(pluggedDevice) == BluetoothProfile.STATE_CONNECTED
                    ) {
                        connectedHost = pluggedDevice
                    }
                } catch (_: SecurityException) {
                }
            }
            updateConnectionStateFromHost()
            refreshPairedDevicesList()
        }

        @SuppressLint("MissingPermission")
        override fun onConnectionStateChanged(device: BluetoothDevice?, state: Int) {
            if (device == null) return
            val deviceName = try {
                device.name?.takeIf { it.isNotBlank() } ?: "电纸书设备"
            } catch (_: SecurityException) {
                "电纸书设备"
            }
            when (state) {
                BluetoothProfile.STATE_CONNECTED -> {
                    connectedHost = device
                    _connectionState.value = HidConnectionState.Connected(deviceName, device.address)
                }
                BluetoothProfile.STATE_CONNECTING -> {
                    _connectionState.value = HidConnectionState.Connecting(deviceName, device.address)
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    if (connectedHost?.address == device.address) {
                        connectedHost = null
                    }
                    updateConnectionStateFromHost()
                }
            }
            refreshPairedDevicesList()
        }
    }

    @SuppressLint("MissingPermission")
    private fun updateConnectionStateFromHost() {
        val host = connectedHost
        if (host != null) {
            val name = try {
                host.name?.takeIf { it.isNotBlank() } ?: "电纸书设备"
            } catch (_: SecurityException) {
                "电纸书设备"
            }
            _connectionState.value = HidConnectionState.Connected(name, host.address)
        } else if (bluetoothAdapter?.isEnabled == true && hasBluetoothPermissions()) {
            _connectionState.value = HidConnectionState.ReadyUnpaired
        }
    }

    @SuppressLint("MissingPermission")
    fun connectToDevice(address: String): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
        val adapter = bluetoothAdapter ?: return false
        if (!hasBluetoothPermissions() || !adapter.isEnabled) {
            refreshState()
            return false
        }
        ensureHidProfileProxy()
        val proxy = hidDevice ?: return false
        return try {
            val device = adapter.getRemoteDevice(address)
            val name = device.name?.takeIf { it.isNotBlank() } ?: address
            _connectionState.value = HidConnectionState.Connecting(name, address)
            proxy.connect(device)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to connect HID host: $address", e)
            updateConnectionStateFromHost()
            false
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnect(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
        val proxy = hidDevice ?: return false
        val host = connectedHost ?: return false
        return try {
            val result = proxy.disconnect(host)
            connectedHost = null
            updateConnectionStateFromHost()
            refreshPairedDevicesList()
            result
        } catch (e: Exception) {
            Log.e(TAG, "Failed to disconnect HID host", e)
            false
        }
    }

    /**
     * Sends an atomic HID key-down + 40ms + key-up sequence.
     * Returns true if delivered to a connected Bluetooth host, false if no host is connected.
     */
    @SuppressLint("MissingPermission")
    suspend fun sendKeyPress(action: HidKeyAction): Boolean = sendMutex.withLock {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return@withLock false
        val proxy = hidDevice ?: return@withLock false
        val host = connectedHost ?: return@withLock false
        if (!hasBluetoothPermissions()) return@withLock false

        return@withLock try {
            val (reportId, downPayload) = HidReportDescriptor.buildKeyDownReport(action)
            val (_, upPayload) = HidReportDescriptor.buildKeyUpReport(action.channel)
            val downSent = proxy.sendReport(host, reportId, downPayload)
            delay(KEY_HOLD_DURATION_MS)
            val upSent = proxy.sendReport(host, reportId, upPayload)
            downSent && upSent
        } catch (e: SecurityException) {
            Log.w(TAG, "SecurityException sending HID report", e)
            _connectionState.value = HidConnectionState.PermissionRequired
            false
        } catch (e: Exception) {
            Log.e(TAG, "Error sending HID report", e)
            false
        }
    }

    @SuppressLint("MissingPermission")
    fun release() {
        if (receiverRegistered) {
            runCatching { context.unregisterReceiver(bluetoothStateReceiver) }
            receiverRegistered = false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                hidDevice?.let { proxy ->
                    if (hasBluetoothPermissions()) {
                        proxy.unregisterApp()
                    }
                    bluetoothAdapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, proxy)
                }
            } catch (_: Exception) {
            }
        }
        hidDevice = null
        connectedHost = null
        callbackExecutor.shutdownNow()
    }

    companion object {
        private const val TAG = "BluetoothHidController"
        private const val KEY_HOLD_DURATION_MS = 40L
    }
}
