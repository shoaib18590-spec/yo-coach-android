package com.yocoach.android.ui.training

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.repository.ProgrammeRepository
import kotlinx.coroutines.launch

@Composable
fun TrainingScreen() {
    val context = LocalContext.current
    val repository = remember { ProgrammeRepository(DatabaseProvider.get(context).programmeDao()) }
    val programmes by repository.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("MUSCLE_BUILDING") }
    var location by remember { mutableStateOf("GYM") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Training", style = MaterialTheme.typography.headlineMedium)
        Text("Your programmes", style = MaterialTheme.typography.titleLarge)
        Text("You can keep more than one programme active. Home and gym plans stay separate.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)

        if (programmes.isEmpty()) {
            Text("No programmes yet. Create your first plan below.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            programmes.forEach { programme ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(programme.name, style = MaterialTheme.typography.titleMedium)
                        Text("${programme.goal.replace('_', ' ')} · ${programme.trainingLocation}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if (programme.isActive) "Active" else "Inactive")
                                Switch(
                                    checked = programme.isActive,
                                    onCheckedChange = { active ->
                                        scope.launch {
                                            repository.setActive(programme.id, active, System.currentTimeMillis())
                                        }
                                    }
                                )
                            }
                            TextButton(onClick = { scope.launch { repository.delete(programme.id) } }) {
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        }

        Text("Create a programme", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it; error = null },
            label = { Text("Programme name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Text("Training location", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("GYM", "HOME", "OTHER").forEach { option ->
                FilterChip(
                    selected = location == option,
                    onClick = { location = option },
                    label = { Text(option.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }
        OutlinedTextField(
            value = goal,
            onValueChange = { goal = it.uppercase().replace(' ', '_'); error = null },
            label = { Text("Main goal") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = {
                if (name.isBlank()) {
                    error = "Give your programme a name."
                } else if (goal.isBlank()) {
                    error = "Add a training goal."
                } else {
                    scope.launch {
                        runCatching {
                            repository.create(
                                name = name,
                                description = null,
                                origin = "USER_CREATED",
                                trainingLocation = location,
                                goal = goal,
                                prescriptions = emptyList(),
                                nowEpochMillis = System.currentTimeMillis()
                            )
                        }.onSuccess {
                            name = ""
                            error = null
                        }.onFailure {
                            error = it.message ?: "Couldn't create this programme."
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Create programme") }
        Text("Exercise scheduling and live workout sessions are the next training layer.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
    }
}
