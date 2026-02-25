package com.liheng.lirokidapp.activities.bluetoothConnection

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.Intent
import android.os.ParcelUuid
import android.util.Log
import androidx.core.content.edit
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rokid.cxr.client.extend.callbacks.BluetoothStatusCallback
import com.rokid.cxr.client.utils.ValueUtil
import com.liheng.lirokidapp.activities.featureHub.FeatureHubActivity
import com.liheng.lirokidapp.data.repository.RokidBluetoothRepository
import com.liheng.lirokidapp.dataBeans.CONSTANT
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DeviceItem(
    val device: BluetoothDevice?,
    val name: String,
    val macAddress: String,
    val rssi: Int
)

enum class GlassesAppConnectionState {
    IDLE,
    CONNECTING,
    CONNECTED,
    FAILED,
    TIMEOUT,
}

class BluetoothIniViewModel(
    private val rokidBluetoothRepository: RokidBluetoothRepository = RokidBluetoothRepository(),
) : ViewModel() {

    private val TAG = "BluetoothIniViewModel"
    private val CONNECT_TIMEOUT_SECONDS = 40

    private val _recordState = MutableStateFlow(false)
    val recordState: StateFlow<Boolean> = _recordState.asStateFlow()

    private val isScanning = MutableStateFlow(false)
    val isScanningState: StateFlow<Boolean> = isScanning.asStateFlow()

    private val _devicesList = MutableStateFlow<List<DeviceItem>>(emptyList())
    val devicesList: StateFlow<List<DeviceItem>> = _devicesList.asStateFlow()

    private val _recordName = MutableStateFlow<String?>(null)
    val recordName: StateFlow<String?> = _recordName.asStateFlow()

    private val _recordUUID = MutableStateFlow<String?>(null)
    val recordUUID: StateFlow<String?> = _recordUUID.asStateFlow()

    private val _recordMacAddress = MutableStateFlow<String?>(null)
    val recordMacAddress: StateFlow<String?> = _recordMacAddress.asStateFlow()

    private val _connecting = MutableStateFlow(false)
    val connecting: StateFlow<Boolean> = _connecting.asStateFlow()

    private val _connected = MutableStateFlow(false)
    val connected: StateFlow<Boolean> = _connected.asStateFlow()

    private val _appConnectionState = MutableStateFlow(GlassesAppConnectionState.IDLE)
    val appConnectionState: StateFlow<GlassesAppConnectionState> = _appConnectionState.asStateFlow()

    private val _connectCountdownSec = MutableStateFlow(CONNECT_TIMEOUT_SECONDS)
    val connectCountdownSec: StateFlow<Int> = _connectCountdownSec.asStateFlow()

    private val _lastSdkStep = MutableStateFlow("idle")
    val lastSdkStep: StateFlow<String> = _lastSdkStep.asStateFlow()

    private val _lastSdkError = MutableStateFlow<String?>(null)
    val lastSdkError: StateFlow<String?> = _lastSdkError.asStateFlow()

    val toConnect = MutableLiveData<Boolean>()
    private var connectTimeoutJob: Job? = null

    private fun setStep(step: String) {
        _lastSdkStep.value = step
        Log.d(TAG, "step=$step")
    }

    private fun setError(err: String?) {
        _lastSdkError.value = err
        if (err != null) Log.e(TAG, "sdkError=$err")
    }

    private val connectionState = object : BluetoothStatusCallback {
        override fun onConnectionInfo(uuid: String?, macAddress: String?, p2: String?, p3: Int) {
            setStep("callback.onConnectionInfo")
            Log.d(TAG, "onConnectionInfo: uuid=$uuid mac=$macAddress account=$p2 glassesType=$p3")
            setError(null)
            if (_recordUUID.value == (uuid ?: "error") && _recordMacAddress.value == (macAddress ?: "error")) {
                if (!rokidBluetoothRepository.isSdkBluetoothConnected()) {
                    setStep("callback.onConnectionInfo.postToConnect")
                    toConnect.postValue(true)
                } else {
                    markConnected()
                }
                return
            }
            if (uuid.isNullOrBlank() || macAddress.isNullOrBlank()) {
                setError("onConnectionInfo missing uuid/mac")
                return
            }
            _recordUUID.value = uuid
            _recordMacAddress.value = macAddress
            setStep("callback.onConnectionInfo.updateRecord.postToConnect")
            toConnect.postValue(true)
        }

        override fun onConnected() {
            setStep("callback.onConnected")
            _devicesList.value = emptyList()
            _connected.value = true
            _connecting.value = false
            setError(null)
            markConnected()
        }

        override fun onDisconnected() {
            setStep("callback.onDisconnected")
            _connecting.value = false
            _connected.value = false
            if (_appConnectionState.value == GlassesAppConnectionState.CONNECTING || _appConnectionState.value == GlassesAppConnectionState.CONNECTED) {
                _appConnectionState.value = GlassesAppConnectionState.FAILED
                setError("SDK disconnected during active session")
            }
            cancelConnectTimeout()
        }

        override fun onFailed(errorCode: ValueUtil.CxrBluetoothErrorCode?) {
            setStep("callback.onFailed")
            _connecting.value = false
            _connected.value = false
            _appConnectionState.value = GlassesAppConnectionState.FAILED
            setError("onFailed=${errorCode ?: "null"}")
            cancelConnectTimeout()
        }
    }

    init {
        setStep("init")
    }

    private fun startConnectTimeoutCountdown() {
        cancelConnectTimeout()
        _appConnectionState.value = GlassesAppConnectionState.CONNECTING
        _connectCountdownSec.value = CONNECT_TIMEOUT_SECONDS
        setStep("connectTimeout.start")
        connectTimeoutJob = viewModelScope.launch {
            for (sec in CONNECT_TIMEOUT_SECONDS downTo 1) {
                _connectCountdownSec.value = sec
                delay(1000)
                if (_connected.value) {
                    setStep("connectTimeout.cancelByConnected")
                    return@launch
                }
            }
            if (!_connected.value) {
                _connecting.value = false
                _appConnectionState.value = GlassesAppConnectionState.TIMEOUT
                setStep("connectTimeout.timeout")
                setError("timeout ${CONNECT_TIMEOUT_SECONDS}s (no onConnected callback)")
            }
        }
    }

    private fun cancelConnectTimeout() {
        connectTimeoutJob?.cancel()
        connectTimeoutJob = null
    }

    private fun markConnected() {
        _appConnectionState.value = GlassesAppConnectionState.CONNECTED
        _connectCountdownSec.value = 0
        setStep("state.markConnected")
        cancelConnectTimeout()
    }

    private val bleScannerCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: android.bluetooth.le.ScanResult) {
            super.onScanResult(callbackType, result)
            val device = result.device
            addDevice(device, result.rssi)
        }

        override fun onScanFailed(errorCode: Int) {
            setStep("scan.onFailed")
            setError("scanFailed=$errorCode")
            Log.e(TAG, "BLE scan failed with error code: $errorCode")
        }
    }

    @SuppressLint("MissingPermission")
    fun handleScan(bleScanner: BluetoothLeScanner?) {
        if (isScanning.value) {
            setStep("scan.stop")
            bleScanner?.stopScan(bleScannerCallback)
            isScanning.value = false
        } else {
            setStep("scan.start")
            val filter = ScanFilter.Builder().setServiceUuid(ParcelUuid.fromString(CONSTANT.SERVICE_UUID)).build()
            val scanSettings = ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build()
            bleScanner?.startScan(mutableListOf(filter), scanSettings, bleScannerCallback)
            isScanning.value = true
        }
    }

    fun checkRecordState(context: Context) {
        setStep("record.check")
        val sharedPreferences = context.getSharedPreferences("record", Context.MODE_PRIVATE)
        val recordName = sharedPreferences.getString("record_name", null)
        val recordUUID = sharedPreferences.getString("record_uuid", null)
        val recordMacAddress = sharedPreferences.getString("record_mac_address", null)
        if (!recordName.isNullOrBlank() && !recordUUID.isNullOrBlank() && !recordMacAddress.isNullOrBlank()) {
            _recordName.value = recordName
            _recordUUID.value = recordUUID
            _recordMacAddress.value = recordMacAddress
            _recordState.value = true
            _connecting.value = false
        } else {
            _recordState.value = false
        }
    }

    fun record(context: Context) {
        setStep("record.save")
        context.getSharedPreferences("record", Context.MODE_PRIVATE).edit {
            putString("record_name", _recordName.value)
            putString("record_uuid", _recordUUID.value)
            putString("record_mac_address", _recordMacAddress.value)
        }
        _recordState.value = true
    }

    @SuppressLint("MissingPermission")
    fun addDevice(device: BluetoothDevice, rssi: Int) {
        val existingDevice = _devicesList.value.find { it.device == device }
        if (existingDevice != null) {
            updateRssi(device, rssi)
        } else {
            _devicesList.value = _devicesList.value + DeviceItem(device, device.name ?: "Unknown", device.address, rssi)
        }
    }

    fun updateRssi(device: BluetoothDevice, rssi: Int) {
        _devicesList.value = _devicesList.value.map { if (it.device == device) it.copy(rssi = rssi) else it }
    }

    fun clearDevices() {
        setStep("devices.clear")
        _devicesList.value = emptyList()
    }

    fun connectBTSocket(context: Context) {
        val uuid = _recordUUID.value ?: "error"
        val mac = _recordMacAddress.value ?: "error"
        setStep("sdk.connectBluetooth.call")
        setError(null)
        Log.d(TAG, "connectBTSocket: uuid=$uuid mac=$mac sdkConnected=${rokidBluetoothRepository.isSdkBluetoothConnected()}")
        _connecting.value = true
        startConnectTimeoutCountdown()
        try {
            rokidBluetoothRepository.connectBluetooth(
                context = context,
                socketUuid = uuid,
                macAddress = mac,
                callback = connectionState,
                onStep = ::setStep,
            )
            Log.d(TAG, "connectBTSocket: connectBluetooth requested")
        } catch (t: Throwable) {
            Log.e(TAG, "connectBTSocket exception", t)
            _connecting.value = false
            _connected.value = false
            _appConnectionState.value = GlassesAppConnectionState.FAILED
            setStep("sdk.connectBluetooth.throw")
            setError("connectBluetooth exception: ${t.javaClass.simpleName}: ${t.message}")
            cancelConnectTimeout()
        }
    }

    fun deviceClicked(activity: Context, deviceItem: DeviceItem?) {
        deviceItem?.let {
            setStep("sdk.initBluetooth.call")
            _recordName.value = it.name
            _appConnectionState.value = GlassesAppConnectionState.CONNECTING
            _connectCountdownSec.value = CONNECT_TIMEOUT_SECONDS
            setError(null)
            try {
                rokidBluetoothRepository.initBluetooth(activity, it.device, connectionState)
                _connecting.value = true
            } catch (t: Throwable) {
                Log.e(TAG, "initBluetooth exception", t)
                _connecting.value = false
                _appConnectionState.value = GlassesAppConnectionState.FAILED
                setStep("sdk.initBluetooth.throw")
                setError("initBluetooth exception: ${t.javaClass.simpleName}: ${t.message}")
            }
        }
    }

    fun disconnect() {
        setStep("sdk.deinitBluetooth")
        cancelConnectTimeout()
        _connecting.value = false
        _connected.value = false
        _appConnectionState.value = GlassesAppConnectionState.IDLE
        _connectCountdownSec.value = CONNECT_TIMEOUT_SECONDS
        setError(null)
        rokidBluetoothRepository.deinitBluetooth()
    }

    fun toUseGlasses(context: Context) {
        setStep("ui.navigateToFeatureHub")
        context.startActivity(Intent(context, FeatureHubActivity::class.java))
    }

    fun checkConnection() {
        val sdkConnected = rokidBluetoothRepository.isSdkBluetoothConnected()
        setStep("sdk.checkConnection")
        _connected.value = sdkConnected
        if (sdkConnected) {
            markConnected()
        } else {
            _appConnectionState.value = GlassesAppConnectionState.IDLE
            _connectCountdownSec.value = CONNECT_TIMEOUT_SECONDS
        }
    }

    override fun onCleared() {
        setStep("vm.onCleared")
        cancelConnectTimeout()
        super.onCleared()
    }
}
