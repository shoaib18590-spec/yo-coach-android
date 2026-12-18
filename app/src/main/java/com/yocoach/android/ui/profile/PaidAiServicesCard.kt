package com.yocoach.android.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yocoach.android.data.settings.AiConnectionPreferences
import com.yocoach.android.domain.coach.AiProviderId

@Composable
fun PaidAiServicesCard() {
    val context = LocalContext.current.applicationContext
    var enabled by remember { mutableStateOf(AiConnectionPreferences.paidAiServicesEnabled(context)) }
    var showConfirmation by remember { mutableStateOf(false) }

    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                    Text("Paid AI services", style = MaterialTheme.typography.titleLarge)
                    Text(
                        if (enabled) "Enabled. Selected paid providers may be used when separately connected and approved."
                        else "Off. Yo! Coach will not send requests to paid AI services.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = { requested ->
                        if (requested) showConfirmation = true
                        else {
                            AiConnectionPreferences.setPaidAiServicesEnabled(context, false)
                            enabled = false
                        }
                    }
                )
            }
            Text(
                "Default external paid-service cost: £0. Paid requests remain blocked until you switch this on and approve a paid provider. Turning this on does not create an account or add credits.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "Each paid provider still needs its own connection and approval. Prices below are published USD rates per million tokens and may change.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text("Provider models and billing", style = MaterialTheme.typography.titleSmall)
            AiProviderId.entries.forEach { provider ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "${provider.displayName} · ${provider.model}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        provider.billingNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showConfirmation) {
        AlertDialog(
            onDismissRequest = { showConfirmation = false },
            title = { Text("Enable paid AI services?") },
            text = {
                Text("Paid AI providers may charge your account for requests. Yo! Coach will only use a paid provider you have separately connected and approved. You can switch this off at any time. Do you want to continue?")
            },
            confirmButton = {
                TextButton(onClick = {
                    AiConnectionPreferences.setPaidAiServicesEnabled(context, true)
                    enabled = true
                    showConfirmation = false
                }) { Text("Enable paid AI") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmation = false }) { Text("Keep off") }
            }
        )
    }
}
