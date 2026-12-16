package com.yocoach.android.ui.health

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.onDispose
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import com.yocoach.android.data.health.HealthConnectStepsRepository
import java.text.NumberFormat

@Composable
fun HealthConnectStepsCard(compact: Boolean = false) {
    val context = LocalContext.current
    val repository = remember { HealthConnectStepsRepository(context) }
    val lifecycleOwner = LocalLifecycleOwner.current
    var refreshKey by rememberSaveable { mutableIntStateOf(0) }
    var availability by remember { mutableIntStateOf(repository.availabilityStatus()) }
    var permissionGranted by remember { mutableStateOf(false) }
    var steps by remember { mutableStateOf<Long?>(null) }
    var statusText by remember { mutableStateOf("Checking Health Connect…") }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        permissionGranted = granted.containsAll(HealthConnectStepsRepository.REQUIRED_PERMISSIONS)
        refreshKey++
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refreshKey++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(refreshKey) {
        availability = repository.availabilityStatus()
        if (availability != HealthConnectClient.SDK_AVAILABLE) {
            permissionGranted = false
            steps = null
            statusText = if (availability == HealthConnectClient.SDK_UNAVAILABLE) {
                "Health Connect isn't available. Install or update it to connect Samsung Health."
            } else {
                "Health Connect needs an update before Yo! Coach can read steps."
            }
        } else {
            try {
                permissionGranted = repository.hasStepsPermission()
                if (!permissionGranted) {
                    steps = null
                    statusText = "Allow read access to steps from Samsung Health."
                } else {
                    steps = repository.readTodaySteps()
                    statusText = if (steps == 0L) {
                        "No Samsung Health steps received today. Check that Samsung Health is sharing steps with Health Connect."
                    } else {
                        "Today's step total from Samsung Health."
                    }
                }
            } catch (_: SecurityException) {
                permissionGranted = false
                steps = null
                statusText = "Step permission is unavailable. Reconnect Samsung Health access."
            } catch (_: Exception) {
                steps = null
                statusText = "Couldn't read Samsung Health steps. Try refreshing."
            }
        }
    }

    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Samsung Health", style = MaterialTheme.typography.titleMedium)
            steps?.let { stepCount ->
                Text(
                    "${NumberFormat.getIntegerInstance().format(stepCount)} steps today",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(statusText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "Yo! Coach reads step totals only, filtered to Samsung Health. It does not write health records or read sleep data.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!compact) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (availability == HealthConnectClient.SDK_AVAILABLE) {
                                permissionLauncher.launch(HealthConnectStepsRepository.REQUIRED_PERMISSIONS)
                            } else {
                                openHealthConnectListing(context)
                            }
                        }
                    ) {
                        Text(if (permissionGranted) "Manage step access" else "Connect Health Connect")
                    }
                    TextButton(onClick = { refreshKey++ }) { Text("Refresh") }
                }
                Text(
                    "In Samsung Health, enable Health Connect sharing and allow Steps. Yo! Coach will only use Samsung Health records.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun openHealthConnectListing(context: Context) {
    val marketIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("market://details?id=com.google.android.apps.healthdata")
    ).apply { setPackage("com.android.vending") }
    runCatching { context.startActivity(marketIntent) }
}
