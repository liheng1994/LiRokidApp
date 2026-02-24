package com.liheng.lirokidapp.activities.customView

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.liheng.lirokidapp.ui.theme.CXRMSamplesTheme

class CustomViewActivity : ComponentActivity() {

    private val viewModel: CustomViewViewModel by viewModels()
    private val handler = Handler(Looper.getMainLooper())
    private val overlayRefreshRunnable = object : Runnable {
        override fun run() {
            viewModel.refreshOverlay()
            handler.postDelayed(this, 15_000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.setCustomSceneListener(true)
        viewModel.initializeOverlay(this)
        setContent {
            CXRMSamplesTheme {
                BlankHostScreen(viewModel = viewModel, host = this)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        handler.post(overlayRefreshRunnable)
    }

    override fun onStop() {
        handler.removeCallbacks(overlayRefreshRunnable)
        super.onStop()
    }

    override fun onDestroy() {
        handler.removeCallbacks(overlayRefreshRunnable)
        viewModel.closeCustomViewIfOpen()
        viewModel.setCustomSceneListener(false)
        super.onDestroy()
    }
}

@Composable
fun BlankHostScreen(viewModel: CustomViewViewModel, host: ComponentActivity) {
    val isCustomViewOpen by viewModel.isCustomViewRunning.collectAsState()
    val iconSent by viewModel.iconSent.collectAsState()

    LaunchedEffect(iconSent, isCustomViewOpen) {
        if (!iconSent) {
            viewModel.ensureIconsUploaded(host)
        } else if (!isCustomViewOpen) {
            viewModel.ensureCustomViewOpened()
        } else {
            viewModel.refreshOverlay()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    )
}

@Preview(showBackground = true)
@Composable
fun BlankHostScreenPreview() {
    CXRMSamplesTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        )
    }
}
