package com.yocoach.android.ui.training

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.yocoach.android.data.local.entity.RecoveryCheckInEntity
import com.yocoach.android.data.repository.RecoveryCheckInRepository
import kotlinx.coroutines.launch

@Composable
fun RecoveryCheckInCard(
    repository: RecoveryCheckInRepository,
    latest: RecoveryCheckInEntity?,
    localDate: String
) {
    val recentCheckIns by repository.observeRecentDaily().collectAsState(initial = emptyList())
    var readiness by remember(latest?.id) { mutableStateOf(latest?.readiness ?: "UNKNOWN") }
    var energyLevel by remember(latest?.id) { mutableStateOf(latest?.energyLevel) }
    var sorenessLevel by remember(latest?.id) { mutableStateOf(latest?.sorenessLevel) }
    var pain by remember(latest?.id) { mutableStateOf(latest?.painReported ?: false) }
    var painNotes by remember(latest?.id) { mutableStateOf(latest?.painNotes ?: "") }
    var sleep by remember(latest?.id) { mutableStateOf(latest?.sleepHours?.toString() ?: "") }
    var saved by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Card(colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Daily recovery check-in", style = MaterialTheme.typography.titleMedium)
            Text("Tell Yo! Coach how ready you feel. It will not guess recovery from your shift or workout alone.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("READY" to "Ready", "NOT_READY" to "Not ready", "UNKNOWN" to "Unsure").forEach { (value, label) ->
                    FilterChip(selected = readiness == value, onClick = { readiness = value; saved = false }, label = { Text(label) })
                }
            }
            Text("Energy level (optional)", style = MaterialTheme.typography.labelLarge)
            Text("1 = very low · 5 = excellent", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..5).forEach { level ->
                    FilterChip(selected = energyLevel == level, onClick = {
                        energyLevel = if (energyLevel == level) null else level
                        saved = false
                    }, label = { Text(level.toString()) })
                }
            }
            Text("Muscle soreness (optional)", style = MaterialTheme.typography.labelLarge)
            Text("1 = none · 5 = very sore", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..5).forEach { level ->
                    FilterChip(selected = sorenessLevel == level, onClick = {
                        sorenessLevel = if (sorenessLevel == level) null else level
                        saved = false
                    }, label = { Text(level.toString()) })
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Pain or discomfort today")
                Switch(checked = pain, onCheckedChange = { pain = it; saved = false })
            }
            if (pain) {
                OutlinedTextField(value = painNotes, onValueChange = { painNotes = it.take(500); saved = false },
                    label = { Text("Where or what hurts? (optional)") }, modifier = Modifier.fillMaxWidth())
            }
            OutlinedTextField(value = sleep, onValueChange = { sleep = it.filter { c -> c.isDigit() || c == '.' }.take(4); saved = false },
                label = { Text("Sleep last night (hours, optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = {
                val hours = if (sleep.isBlank()) null else sleep.toDoubleOrNull()
                if (sleep.isNotBlank() && (hours == null || !hours.isFinite() || hours !in 0.0..24.0)) {
                    error = "Enter sleep between 0 and 24 hours, or leave it blank."
                } else {
                    scope.launch {
                        runCatching {
                            repository.save(localDate, System.currentTimeMillis(), readiness, energyLevel, sorenessLevel, pain, painNotes, hours)
                        }.onSuccess { saved = true; error = null }
                            .onFailure { error = it.message ?: "Couldn't save the recovery check-in." }
                    }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Save today's check-in") }
            if (saved || latest?.localDate == localDate) {
                Text(if (saved) "Recovery check-in saved on this device." else "Today's recovery check-in is saved.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            if (recentCheckIns.isNotEmpty()) {
                Text("Recent recovery history", style = MaterialTheme.typography.titleSmall)
                recentCheckIns.forEach { entry ->
                    val readinessLabel = when (entry.readiness) {
                        "READY" -> "Ready"
                        "NOT_READY" -> "Not ready"
                        else -> "Unsure"
                    }
                    val details = buildList {
                        entry.energyLevel?.let { add("Energy " + it + "/5") }
                        entry.sorenessLevel?.let { add("Soreness " + it + "/5") }
                        entry.sleepHours?.let { add("Sleep " + it + "h") }
                        if (entry.painReported) add("Pain reported")
                    }.joinToString(" · ")
                    val line = entry.localDate + " · " + readinessLabel +
                        if (details.isNotBlank()) " · " + details else ""
                    Text(line, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
