package com.liheng.lirokidapp.activities.main

import android.bluetooth.BluetoothManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.liheng.lirokidapp.R
import com.liheng.lirokidapp.ui.theme.CXRMSamplesTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private lateinit var bluetoothManager: BluetoothManager
    private var lastAutoHandledState: BluetoothState? = null

    private val openBluetoothLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            viewModel.checkBluetoothEnabled(bluetoothManager.adapter)
        }
    }

    private val requestBluetoothPermission = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.checkPermission(this, bluetoothManager.adapter)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bluetoothManager = getSystemService(BLUETOOTH_SERVICE) as BluetoothManager
        enableEdgeToEdge()
        setContent {
            CXRMSamplesTheme {
                MainScreen(
                    viewModel = viewModel,
                    onButtonClick = { handleState(viewModel.bluetoothState.value) },
                    onAutoState = { state ->
                        if (lastAutoHandledState != state) {
                            lastAutoHandledState = state
                            handleState(state)
                        }
                    }
                )
            }
        }
        viewModel.checkPermission(this, bluetoothManager.adapter)
    }

    private fun handleState(state: BluetoothState) {
        when (state) {
            BluetoothState.PERMISSION_REQUIRED -> {
                Log.d("MainActivity", "autoFlow.permissionRequest")
                viewModel.requestBluetoothPermission(requestBluetoothPermission)
            }
            BluetoothState.BLUETOOTH_DISABLED -> {
                Log.d("MainActivity", "autoFlow.requestBluetoothEnable")
                viewModel.requestBluetoothEnable(openBluetoothLauncher)
            }
            BluetoothState.BLUETOOTH_READY -> {
                Log.d("MainActivity", "autoFlow.toInit")
                viewModel.toInit(this)
            }
        }
    }
}

@Composable
fun MainScreen(
    viewModel: MainViewModel = viewModel(),
    onButtonClick: () -> Unit,
    onAutoState: (BluetoothState) -> Unit
) {
    val state = viewModel.bluetoothState.collectAsState()

    LaunchedEffect(state.value) {
        onAutoState(state.value)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.glasses_bg),
            contentDescription = null,
            alpha = 0.3f,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = when (state.value) {
                    BluetoothState.PERMISSION_REQUIRED -> stringResource(R.string.bluetooth_permission_request)
                    BluetoothState.BLUETOOTH_DISABLED -> stringResource(R.string.bluetooth_closed)
                    BluetoothState.BLUETOOTH_READY -> stringResource(R.string.ready)
                },
                textAlign = TextAlign.Start,
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Text(
                text = stringResource(R.string.hello_rokid),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Button(onClick = onButtonClick) {
                Text(
                    text = when (state.value) {
                        BluetoothState.PERMISSION_REQUIRED -> stringResource(R.string.button_request_permission)
                        BluetoothState.BLUETOOTH_DISABLED -> stringResource(R.string.button_open_bluetooth)
                        BluetoothState.BLUETOOTH_READY -> stringResource(R.string.button_to_init)
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CXRMSamplesTheme {
        MainScreen(viewModel { MainViewModel() }, onButtonClick = {}, onAutoState = {})
    }
}
