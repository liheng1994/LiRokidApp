package com.liheng.lirokidapp.activities.rtmp

import android.os.Bundle
import android.util.Log
import android.app.Application
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokid.cxr.Caps
import com.liheng.lirokidapp.data.repository.RtmpControlRepository
import com.liheng.lirokidapp.ui.theme.CXRMSamplesTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.lifecycle.AndroidViewModel

class RtmpStreamActivity : ComponentActivity() {
    private val viewModel: RtmpStreamViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CXRMSamplesTheme {
                RtmpStreamScreen(viewModel = viewModel)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.setCustomCmdListener(true)
    }

    override fun onStop() {
        super.onStop()
    }

}

@Composable
fun RtmpStreamScreen(viewModel: RtmpStreamViewModel) {
    val wifiStatus by viewModel.wifiStatusText.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val streamStatus by viewModel.streamStatusText.collectAsState()
    val isStreaming by viewModel.isStreaming.collectAsState()
    val lastRtmpError by viewModel.lastRtmpError.collectAsState()
    val lastSentCmd by viewModel.lastSentCmd.collectAsState()
    val lastReceivedCmd by viewModel.lastReceivedCmd.collectAsState()
    val lastReceivedCapsRaw by viewModel.lastReceivedCapsRaw.collectAsState()
    val serverUrlInput by viewModel.serverUrlInput.collectAsState()
    val streamKeyInput by viewModel.streamKeyInput.collectAsState()

    var localValidationError by remember { mutableStateOf<String?>(null) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        val topSectionHeight = maxHeight * 0.28f

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(topSectionHeight),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "RTMP",
                    color = Color.Black,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(25.dp))
                Button(
                    onClick = {
                        localValidationError = null
                        viewModel.requestNetworkStatus()
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF64C4EA),
                        contentColor = Color.Black
                    ),
                    modifier = Modifier.size(width = 160.dp, height = 46.dp)
                ) {
                    Text(text = if (isScanning) "Checking..." else "Check Network")
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = wifiStatus,
                    color = Color.Black,
                    fontSize = 14.sp
                )
                if (localValidationError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = localValidationError!!,
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.TopStart
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Streaming Control",
                        color = Color.Black,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = serverUrlInput,
                        onValueChange = { viewModel.updateServerUrlInput(it) },
                        singleLine = true,
                        label = { Text("RTMP Server URL") },
                        placeholder = { Text("rtmp://...") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF64C4EA),
                            focusedLabelColor = Color(0xFF1B8FB8)
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = streamKeyInput,
                        onValueChange = { viewModel.updateStreamKeyInput(it) },
                        singleLine = true,
                        label = { Text("Stream Key") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF64C4EA),
                            focusedLabelColor = Color(0xFF1B8FB8)
                        )
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                localValidationError = null
                                if (serverUrlInput.isBlank()) {
                                    localValidationError = "Please enter RTMP server URL"
                                    return@Button
                                }
                                if (streamKeyInput.isBlank()) {
                                    localValidationError = "Please enter stream key"
                                    return@Button
                                }
                                viewModel.startStreaming(
                                    serverUrl = serverUrlInput.trim(),
                                    streamKey = streamKeyInput.trim()
                                )
                            },
                            enabled = !isStreaming,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF64C4EA),
                                contentColor = Color.Black
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Start Streaming")
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = { viewModel.stopStreaming() },
                            enabled = isStreaming,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFE0E0E0),
                                contentColor = Color.Black
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Stop Streaming")
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    if (localValidationError != null) {
                        Text(
                            text = localValidationError!!,
                            color = Color.Red,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "RTMP Status: $streamStatus",
                                color = Color.Black,
                                fontSize = 14.sp
                            )
                            if (lastRtmpError != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Error: $lastRtmpError",
                                    color = Color.Red,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF7FB)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Debug",
                                    color = Color.Black,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = { viewModel.requestPing() },
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text("Ping", fontSize = 12.sp)
                                }
                            }
                            Text(
                                text = "Last sent: ${lastSentCmd ?: "-"}",
                                color = Color.DarkGray,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Last recv: ${lastReceivedCmd ?: "-"}",
                                color = Color.DarkGray,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Last recv caps: ${lastReceivedCapsRaw ?: "-"}",
                                color = Color.DarkGray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

    }
}

/**
 * Current Wi-Fi flow is UI-only and ready for SDK wiring:
 * - `onWifiButtonClicked()` should trigger glasses Wi-Fi scan via Rokid SDK.
 * - `connectWifi()` should call Rokid SDK to connect glasses Wi-Fi with SSID/password.
 */
class RtmpStreamViewModel(application: Application) : AndroidViewModel(application) {
    private val tag = "RtmpStreamViewModel"
    private val rtmpControlRepository = RtmpControlRepository()
    private val cmdSetTarget = "rtmp.set_target"
    private val cmdStart = "rtmp.start"
    private val cmdStop = "rtmp.stop"
    private val cmdPing = "rtmp.ping"
    private val cmdNetworkStatus = "rtmp.network_status"
    private val statusChannel = "rtmp.status"
    private var customCmdListenerRegistered = false
    private val prefs = application.getSharedPreferences("rtmp_control_prefs", Context.MODE_PRIVATE)
    private val prefsUrlKey = "server_url"
    private val prefsStreamKey = "stream_key"

    private val _wifiStatusText = kotlinx.coroutines.flow.MutableStateFlow("Rokid Network status unknown")
    val wifiStatusText = _wifiStatusText

    private val _isScanning = kotlinx.coroutines.flow.MutableStateFlow(false)
    val isScanning = _isScanning

    private val _streamState = MutableStateFlow(RtmpStreamingState.IDLE)
    val streamState = _streamState.asStateFlow()

    private val _streamStatusText = MutableStateFlow("Idle")
    val streamStatusText = _streamStatusText.asStateFlow()

    private val _isStreaming = MutableStateFlow(false)
    val isStreaming = _isStreaming.asStateFlow()

    private val _lastRtmpError = MutableStateFlow<String?>(null)
    val lastRtmpError = _lastRtmpError.asStateFlow()

    private val _lastSentCmd = MutableStateFlow<String?>(null)
    val lastSentCmd = _lastSentCmd.asStateFlow()

    private val _lastReceivedCmd = MutableStateFlow<String?>(null)
    val lastReceivedCmd = _lastReceivedCmd.asStateFlow()

    private val _lastReceivedCapsRaw = MutableStateFlow<String?>(null)
    val lastReceivedCapsRaw = _lastReceivedCapsRaw.asStateFlow()

    private val _serverUrlInput = MutableStateFlow(prefs.getString(prefsUrlKey, "") ?: "")
    val serverUrlInput = _serverUrlInput.asStateFlow()

    private val _streamKeyInput = MutableStateFlow(prefs.getString(prefsStreamKey, "") ?: "")
    val streamKeyInput = _streamKeyInput.asStateFlow()

    init {
        rtmpControlRepository.setOnCustomCmdReceived { name, caps ->
            _lastReceivedCmd.value = "${debugNow()} ${name ?: "null"}"
            _lastReceivedCapsRaw.value = rtmpControlRepository.capsToDebugString(caps)
            if (name == statusChannel) {
                handleRtmpStatus(caps)
            }
            if (name == statusChannel && _isScanning.value) {
                _isScanning.value = false
            }
        }
    }

    fun requestNetworkStatus() {
        _isScanning.value = true
        sendCustomCmd(cmdNetworkStatus, Caps())
    }

    fun startStreaming(serverUrl: String, streamKey: String) {
        _lastRtmpError.value = null
        if (!(serverUrl.startsWith("rtmp://") || serverUrl.startsWith("rtmps://"))) {
            _streamState.value = RtmpStreamingState.ERROR
            _streamStatusText.value = "Failed"
            _lastRtmpError.value = "RTMP URL must start with rtmp:// or rtmps://"
            return
        }
        _streamState.value = RtmpStreamingState.STARTING
        _streamStatusText.value = "Starting..."
        saveRtmpTarget(serverUrl, streamKey)
        sendRtmpTarget(serverUrl, streamKey)
        sendCustomCmd(cmdStart, Caps().apply {
            write(serverUrl)
            write(streamKey)
        })
    }

    fun stopStreaming() {
        sendCustomCmd(cmdStop, Caps())
        _streamState.value = RtmpStreamingState.STOPPED
        _streamStatusText.value = "Stopped"
        _isStreaming.value = false
        _lastRtmpError.value = null
    }

    fun setCustomCmdListener(set: Boolean) {
        try {
            if (set) {
                if (!customCmdListenerRegistered) {
                    rtmpControlRepository.registerCustomCmdListener()
                    customCmdListenerRegistered = true
                }
            } else if (customCmdListenerRegistered) {
                rtmpControlRepository.unregisterCustomCmdListener()
                customCmdListenerRegistered = false
            }
            if (set) {
                requestAgentStatus()
            }
        } catch (t: Throwable) {
            Log.e(tag, "setCustomCmdListener failed", t)
            _lastSentCmd.value = "listener ${if (set) "register" else "unregister"} exception: ${t.javaClass.simpleName}: ${t.message}"
            _lastRtmpError.value = "CustomCmd listener error: ${t.message}"
        }
    }

    private fun sendRtmpTarget(serverUrl: String, streamKey: String) {
        val caps = rtmpControlRepository.capsOf(serverUrl, streamKey)
        sendCustomCmd(cmdSetTarget, caps)
    }

    private fun requestAgentStatus() {
        sendCustomCmd(cmdPing, Caps())
    }

    fun requestPing() {
        requestAgentStatus()
    }

    fun updateServerUrlInput(value: String) {
        _serverUrlInput.value = value
    }

    fun updateStreamKeyInput(value: String) {
        _streamKeyInput.value = value
    }

    private fun sendCustomCmd(name: String, caps: Caps) {
        val capsDebug = rtmpControlRepository.capsToDebugString(caps)
        _lastSentCmd.value = "${debugNow()} $name | $capsDebug | pending"
        try {
            val status = rtmpControlRepository.sendCustomCmd(name, caps)
            _lastSentCmd.value = "${debugNow()} $name | $capsDebug | $status"
            if (status == null || status.name.contains("FAILED")) {
                _streamState.value = RtmpStreamingState.ERROR
                _streamStatusText.value = "Failed"
                _lastRtmpError.value = "sendCustomCmd($name) failed: $status"
            }
        } catch (t: Throwable) {
            Log.e(tag, "sendCustomCmd failed name=$name", t)
            _lastSentCmd.value = "${debugNow()} $name | $capsDebug | exception: ${t.javaClass.simpleName}: ${t.message}"
            _streamState.value = RtmpStreamingState.ERROR
            _streamStatusText.value = "Failed"
            _lastRtmpError.value = "sendCustomCmd($name) exception: ${t.message}"
        }
    }

    private fun debugNow(): String = "[${System.currentTimeMillis() % 100000}]"

    private fun saveRtmpTarget(serverUrl: String, streamKey: String) {
        prefs.edit()
            .putString(prefsUrlKey, serverUrl)
            .putString(prefsStreamKey, streamKey)
            .apply()
    }

    private fun handleRtmpStatus(caps: Caps?) {
        if (caps == null || caps.size() == 0) {
            _streamStatusText.value = "Status update (empty)"
            return
        }
        val first = runCatching { caps.at(0) }.getOrNull()
        val second = if ((caps.size() ?: 0) > 1) runCatching { caps.at(1) }.getOrNull() else null
        val state = first?.let { value ->
            runCatching { value.getString() }.getOrNull()
                ?: runCatching { value.getInt().toString() }.getOrNull()
        }
        val message = second?.let { runCatching { it.getString() }.getOrNull() }

        when (state?.lowercase()) {
            "idle" -> {
                _streamState.value = RtmpStreamingState.IDLE
                _streamStatusText.value = "Idle"
                _isStreaming.value = false
                _lastRtmpError.value = null
            }
            "starting" -> {
                _streamState.value = RtmpStreamingState.STARTING
                _streamStatusText.value = "Starting..."
                _isStreaming.value = false
            }
            "streaming" -> {
                _streamState.value = RtmpStreamingState.STREAMING
                _streamStatusText.value = "Streaming"
                _isStreaming.value = true
                _lastRtmpError.value = null
            }
            "stopped" -> {
                _streamState.value = RtmpStreamingState.STOPPED
                _streamStatusText.value = "Stopped"
                _isStreaming.value = false
                _lastRtmpError.value = null
            }
            "error", "failed" -> {
                _streamState.value = RtmpStreamingState.ERROR
                _streamStatusText.value = "Failed"
                _isStreaming.value = false
                _lastRtmpError.value = message ?: "RTMP agent returned error"
            }
            "network_connected" -> {
                _wifiStatusText.value = if (!message.isNullOrBlank()) {
                    "Connected to $message"
                } else {
                    "Connected (SSID unavailable)"
                }
            }
            "network_disconnected" -> {
                _wifiStatusText.value = "No Wifi connection"
                if (!message.isNullOrBlank()) {
                    _lastRtmpError.value = message
                }
            }
            else -> {
                _streamStatusText.value = "Status: ${state ?: "unknown"}"
                if (!message.isNullOrBlank()) {
                    _lastRtmpError.value = message
                }
            }
        }
    }

    override fun onCleared() {
        rtmpControlRepository.setOnCustomCmdReceived(null)
        super.onCleared()
    }
}

enum class RtmpStreamingState {
    IDLE,
    STARTING,
    STREAMING,
    STOPPED,
    ERROR
}
