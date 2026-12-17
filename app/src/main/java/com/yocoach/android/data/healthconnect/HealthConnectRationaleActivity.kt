package com.yocoach.android.data.healthconnect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Privacy explanation shown from Health Connect's permission-management UI. */
class HealthConnectRationaleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("Why Yo! Coach requests step access", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "With your permission, Yo! Coach reads your daily step total from Samsung Health through Health Connect. It requests read-only step access and filters results to Samsung Health. It does not write health records, read sleep data, or request background health access. You can revoke access at any time in Health Connect settings.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            "Step totals are shown in the app to support activity awareness. If Samsung Health is not connected to Health Connect or has not synced today's steps, a current total may not be available.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(onClick = { finish() }) { Text("Close") }
                    }
                }
            }
        }
    }
}
