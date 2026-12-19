package com.yocoach.android.ui.health

import android.content.Context
import android.content.Context.MODE_PRIVATE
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
import com.yocoach.android.ui.features.HealthSyncOutcome
import com.yocoach.android.ui.features.SyncCompleteDialog
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun HealthConnectStepsCard(compact: Boolean = false) {
    val context = LocalContext.current
    val repository = remember { HealthConnectStepsRepository(context) }
    val lifecycleOwner = LocalLifecycleOwner.current
    var refreshKey by rememberSaveable { mutableIntStateOf(0) }
    var isForeground by remember { mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    var availability by remember { mutableIntStateOf(repository.availabilityStatus()) }
    var permissionGranted by remember { mutableStateOf(false) }
    var steps by remember { mutableStateOf<Long?>(null) }
    val syncPreferences = remember(context) { context.getSharedPreferences("yo_coach_health_sync", MODE_PRIVATE) }
    var lastSyncAt by remember { mutableStateOf(syncPreferences.getLong("last_steps_sync_epoch_ms", 0L).takeIf { it > 0L }) }
    var statusText by remember { mutableStateOf("Checking Health Connect…") }
    var manualRefreshRequested by remember { mutableStateOf(false) }
    var syncResult by remember { mutableStateOf<Pair<HealthSyncOutcome, String>?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        permissionGranted = granted.containsAll(HealthConnectStepsRepository.REQUIRED_PERMISSIONS)
        refreshKey++
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isForeground = true
                    refreshKey++
                }
                Lifecycle.Event.ON_PAUSE -> isForeground = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Refresh local-day totals if the device crosses midnight or changes timezone
    // while this screen remains visible. Pause the lightweight monitor with the UI.
    LaunchedEffect(isForeground) {
        if (!isForeground) return@LaunchedEffect
        var observedDate = LocalDate.now()
        var observedZone = ZoneId.systemDefault()
        while (true) {
            delay(60_000L)
            val currentDate = LocalDate.now()
            val currentZone = ZoneId.systemDefault()
            if (currentDate != observedDate || currentZone != observedZone) {
                observedDate = currentDate
                observedZone = currentZone
                refreshKey++
            }
        }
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
            if (manualRefreshRequested) {
                syncResult = HealthSyncOutcome.FAILURE to statusText
                manualRefreshRequested = false
            }
        } else {
            try {
                permissionGranted = repository.hasStepsPermission()
                if (!permissionGranted) {
                    steps = null
                    statusText = "Allow read access to steps from Samsung Health."
                    if (manualRefreshRequested) {
                        syncResult = HealthSyncOutcome.FAILURE to statusText
                        manualRefreshRequested = false
                    }
                } else {
                    steps = repository.readTodaySteps()
                    lastSyncAt = System.currentTimeMillis().also { syncPreferences.edit().putLong("last_steps_sync_epoch_ms", it).apply() }
                    statusText = if (steps == 0L) {
                        "No Samsung Health steps received today. Check that Samsung Health is sharing steps with Health Connect."
                    } else {
                        "Today's step total from Samsung Health."
                    }
                    if (manualRefreshRequested) {
                        syncResult = HealthSyncOutcome.SUCCESS to "Yo! Coach successfully read today's step total from Samsung Health. No health records were written."
                        manualRefreshRequested = false
                    }
                }
            } catch (_: SecurityException) {
                permissionGranted = false
                steps = null
                statusText = "Step permission is unavailable. Reconnect Samsung Health access."
                if (manualRefreshRequested) {
                    syncResult = HealthSyncOutcome.FAILURE to statusText
                    manualRefreshRequested = false
                }
            } catch (_: Exception) {
                steps = null
                statusText = "Couldn't read Samsung Health steps. Try refreshing."
                if (manualRefreshRequested) {
                    syncResult = HealthSyncOutcome.FAILURE to statusText
                    manualRefreshRequested = false
                }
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
            lastSyncAt?.let { syncedAt ->
                val formatted = DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.getDefault())
                    .withZone(ZoneId.systemDefault())
                    .format(Instant.ofEpochMilli(syncedAt))
                Text("Last synced: $formatted", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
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
                    TextButton(onClick = { manualRefreshRequested = true; refreshKey++ }) { Text("Refresh") }
                }
                Text(
                    "In Samsung Health, enable Health Connect sharing and allow Steps. Yo! Coach will only use Samsung Health records.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
    syncResult?.let { (outcome, detail) ->
        SyncCompleteDialog(
            outcome = outcome,
            detail = detail,
            lastSyncLabel = lastSyncAt?.let {
                DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.getDefault())
                    .withZone(ZoneId.systemDefault()).format(Instant.ofEpochMilli(it))
            },
            onDismiss = { syncResult = null },
            onRetry = {
                syncResult = null
                manualRefreshRequested = true
                refreshKey++
            }
        )
    }
}

private fun openHealthConnectListing(context: Context) {
    val marketIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("market://details?id=com.google.android.apps.healthdata")
    ).apply { setPackage("com.android.vending") }
    runCatching { context.startActivity(marketIntent) }
}
