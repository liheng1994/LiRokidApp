package com.liheng.lirokidapp.activities.featureHub

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liheng.lirokidapp.activities.rtmp.RtmpStreamActivity
import com.liheng.lirokidapp.ui.theme.CXRMSamplesTheme

class FeatureHubActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CXRMSamplesTheme {
                FeatureHubScreen(
                    onRtmpClick = {
                        startActivity(Intent(this, RtmpStreamActivity::class.java))
                    }
                )
            }
        }
    }
}

@Composable
fun FeatureHubScreen(onRtmpClick: () -> Unit) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF64C4EA))
    ) {
        val titleTopPadding = maxHeight * 0.10f
        val buttonGridTopPadding = maxHeight * 0.22f
        val horizontalPadding = maxWidth * 0.16f
        val buttonWidth = maxWidth * 0.24f
        val buttonHeight = maxHeight * 0.065f
        val rowSpacing = maxHeight * 0.07f

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = titleTopPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Features",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
            Spacer(modifier = Modifier.padding(top = buttonGridTopPadding - titleTopPadding))
            Column(
                verticalArrangement = Arrangement.spacedBy(rowSpacing),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HubButton(label = "RTMP", onClick = onRtmpClick, width = buttonWidth, height = buttonHeight)
                    HubButton(label = "TBD", onClick = {}, width = buttonWidth, height = buttonHeight)
                }
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HubButton(label = "TBD", onClick = {}, width = buttonWidth, height = buttonHeight)
                    HubButton(label = "TBD", onClick = {}, width = buttonWidth, height = buttonHeight)
                }
            }
        }
    }
}

@Composable
private fun HubButton(label: String, onClick: () -> Unit, width: androidx.compose.ui.unit.Dp, height: androidx.compose.ui.unit.Dp) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFF0F0F0),
            contentColor = Color.Black
        ),
        modifier = Modifier.size(width = width, height = height)
    ) {
        Text(text = label)
    }
}

@Preview(showBackground = true)
@Composable
private fun FeatureHubScreenPreview() {
    CXRMSamplesTheme {
        FeatureHubScreen(onRtmpClick = {})
    }
}
