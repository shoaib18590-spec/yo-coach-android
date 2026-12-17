package com.yocoach.android.ui.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import com.yocoach.android.data.health.SamsungHealthStepsRepository
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun SamsungHealthStepsCard() {
    val context = LocalContext.current.applicationContext
    val repository = remember { SamsungHealthStepsRepository(context) }
    val scope = rememberCoroutineScope()
    var available by remember { mutableStateOf(false) }
    var permissionGranted by remember { mutableStateOf(false) }
    var steps by remember { mutableStateOf<Long?>(null) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    suspend fun refreshSteps() {
        loading = true
        message = null
        try {
            permissionGranted = repository.hasReadPermission()
            steps = if (permissionGranted) repository.readStepsForDate(LocalDate.now()) else null
        } catch (_: SecurityException) {
            permissionGranted = false
            steps = null
            message = "Step access was removed. Reconnect Health Connect to continue."
        } catch (_: Exception) {
            steps = null
            message = "Couldn't read today's Samsung Health steps. Check Health Connect and Samsung Health sync."
        } finally {
            loading = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        permissionGranted = granted.contains(SamsungHealthStepsRepository.READ_STEPS_PERMISSION)
        scope.launch { refreshSteps() }
    }

    LaunchedEffect(Unit) {
        available = repository.availability() == HealthConnectClient.SDK_AVAILABLE
        if (available) refreshSteps()
    }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Samsung Health steps", style = MaterialTheme.typography.titleLarge)
            Text(
                "Yo! Coach reads steps from Samsung Health through Health Connect. It only requests step-read access and never writes health data.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            when {
                !available -> Text(
                    "Health Connect isn't available or needs updating on this device. Install or update Health Connect, then return here.",
                    color = MaterialTheme.colorScheme.error
                )
                !permissionGranted -> Text(
                    "Connect Health Connect to allow Yo! Coach to read Samsung Health steps. In Samsung Health, also enable Health Connect sharing for Steps.",
                    style = MaterialTheme.typography.bodyMedium
                )
                else -> Text(
                    steps?.let { "%,d steps today".format(it) } ?: "Step total not loaded yet.",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (available && !permissionGranted) {
                    Button(onClick = {
                        permissionLauncher.launch(setOf(SamsungHealthStepsRepository.READ_STEPS_PERMISSION))
                    }) { Text("Connect steps") }
                }
                if (available && permissionGranted) {
                    OutlinedButton(
                        onClick = { scope.launch { refreshSteps() } },
                        enabled = !loading
                    ) { Text(if (loading) "Refreshing…" else "Refresh") }
                }
            }
            Text(
                "Only records attributed to Samsung Health are included. If Samsung Health hasn't synced today's activity to Health Connect, the total may be zero or delayed.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
