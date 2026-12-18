package com.yocoach.android.ui.training

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.data.repository.TrainingAdjustmentProposalRepository
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun LoadAdjustmentApprovalCard(repository: TrainingAdjustmentProposalRepository) {
    val context = LocalContext.current
    val pending by repository.observePending().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var feedback by remember { mutableStateOf<String?>(null) }

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Coach proposals", style = MaterialTheme.typography.titleMedium)
            Text(
                "A proposed change never alters your programme until you accept it.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (pending.isEmpty()) {
                Text("No changes are waiting for your approval.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                pending.forEach { proposal ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(proposal.exerciseNameSnapshot, style = MaterialTheme.typography.titleSmall)
                        val oldLoad = proposal.currentWeightKilograms?.let {
                            String.format(
                                Locale.UK, "%.2f %s",
                                ProfilePreferences.displayWeight(context, it),
                                ProfilePreferences.weightLabel(context)
                            )
                        } ?: "No saved target load"
                        val newLoad = String.format(
                            Locale.UK, "%.2f %s",
                            ProfilePreferences.displayWeight(context, proposal.proposedWeightKilograms),
                            ProfilePreferences.weightLabel(context)
                        )
                        Text("$oldLoad  →  $newLoad", style = MaterialTheme.typography.bodyLarge)
                        Text(proposal.reason, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                scope.launch {
                                    runCatching {
                                        repository.accept(proposal.id, System.currentTimeMillis())
                                    }.onSuccess {
                                        feedback = "Approved. The programme target has been updated."
                                    }.onFailure {
                                        feedback = it.message ?: "This proposal could not be applied."
                                    }
                                }
                            }) { Text("Accept change") }
                            OutlinedButton(onClick = {
                                scope.launch {
                                    runCatching {
                                        repository.reject(proposal.id, System.currentTimeMillis())
                                    }.onSuccess {
                                        feedback = "Rejected. Your programme was left unchanged."
                                    }.onFailure {
                                        feedback = it.message ?: "This proposal could not be rejected."
                                    }
                                }
                            }) { Text("Reject") }
                        }
                    }
                }
            }
            feedback?.let {
                Text(it, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
