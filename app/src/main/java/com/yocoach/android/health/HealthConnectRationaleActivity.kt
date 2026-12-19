package com.yocoach.android.health

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import com.yocoach.android.BuildConfig
import com.yocoach.android.ui.theme.YoCoachTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class HealthConnectRationaleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val uriHandler = LocalUriHandler.current
            val policyUrl = BuildConfig.PRIVACY_POLICY_URL.trim()
            YoCoachTheme {
                Surface(Modifier.fillMaxSize()) {
                    Column(
                        Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).verticalScroll(rememberScrollState()).padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Yo! Coach health data privacy", style = MaterialTheme.typography.headlineSmall)
                        Text("Yo! Coach requests read-only access to step records in Health Connect.")
                        Text("Step totals are filtered to records written by Samsung Health. The app uses the total for today's dashboard and does not request permission to write health records.")
                        Text("Yo! Coach does not request sleep, heart rate, location, or other Health Connect data in this integration. You can revoke access at any time in Health Connect settings.")
                        if (policyUrl.startsWith("https://")) {
                            TextButton(onClick = { uriHandler.openUri(policyUrl) }) {
                                Text("Read the full privacy policy")
                            }
                        } else {
                            Text("The public privacy notice is being prepared. Check Profile for the current privacy notice status.")
                        }
                        Button(onClick = { finish() }) { Text("Close") }
                    }
                }
            }
        }
    }
}
