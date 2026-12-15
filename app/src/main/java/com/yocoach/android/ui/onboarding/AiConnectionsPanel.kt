package com.yocoach.android.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.yocoach.android.data.settings.AiConnectionPreferences
import com.yocoach.android.data.settings.AiCredentialStore
import com.yocoach.android.domain.coach.AiProviderId

@Composable
fun AiConnectionsPanel() {
    val context = LocalContext.current
    val credentialStore = remember { AiCredentialStore(context) }
    var revision by remember { mutableIntStateOf(0) }
    val providerOrder = remember(revision) { AiConnectionPreferences.providerOrder(context) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Available AI connections", style = MaterialTheme.typography.titleMedium)
        Text(
            "These are supported developer-API connections, not automatic access to the AI apps or subscriptions installed on your phone. Add the provider's API key to authorise Yo! Coach.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        AiProviderId.entries.forEach { provider ->
            val hasSavedKey = credentialStore.read(provider.id) != null
            val isConnected = provider.id in providerOrder && hasSavedKey &&
                (!provider.requiresPaidApproval || AiConnectionPreferences.paidUsageApproved(context, provider.id))
            AiProviderConnectionCard(
                provider = provider,
                connected = isConnected,
                hasSavedKey = hasSavedKey,
                priority = providerOrder.indexOf(provider.id),
                lastPriority = providerOrder.lastIndex,
                credentialStore = credentialStore,
                onBillingApprovalChanged = { revision++ },
                onConnected = {
                    AiConnectionPreferences.setProviderEnabled(context, provider.id, true)
                    revision++
                },
                onDisconnected = {
                    credentialStore.delete(provider.id)
                    AiConnectionPreferences.setProviderEnabled(context, provider.id, false)
                    AiConnectionPreferences.setPaidUsageApproval(context, provider.id, false)
                    revision++
                },
                onMoveUp = {
                    AiConnectionPreferences.moveProvider(context, provider.id, -1)
                    revision++
                },
                onMoveDown = {
                    AiConnectionPreferences.moveProvider(context, provider.id, 1)
                    revision++
                }
            )
        }
        Text(
            "A saved key is encrypted using Android Keystore on this device. Yo! Coach does not upload keys to its own server. Provider requests go directly to the provider over HTTPS. Provider terms, retention and billing still apply.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            "Installed assistant apps cannot be scanned and granted universal model access. A provider must offer an official API or Android integration. ChatGPT, Google AI and other consumer subscriptions do not automatically include developer API credits.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AiProviderConnectionCard(
    provider: AiProviderId,
    connected: Boolean,
    hasSavedKey: Boolean,
    priority: Int,
    lastPriority: Int,
    credentialStore: AiCredentialStore,
    onBillingApprovalChanged: () -> Unit,
    onConnected: () -> Unit,
    onDisconnected: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    var apiKey by remember(provider.id) { mutableStateOf("") }
    val context = LocalContext.current
    var billingApproval by remember(provider.id) {
        mutableStateOf(AiConnectionPreferences.paidUsageApproved(context, provider.id))
    }
    var status by remember(provider.id) { mutableStateOf<String?>(null) }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(provider.displayName, style = MaterialTheme.typography.titleSmall)
                    Text(provider.description, style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    when {
                        connected -> "Selected"
                        hasSavedKey -> "Key saved, not enabled"
                        else -> "Not connected"
                    },
                    color = if (connected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Text(provider.credentialHelp, style = MaterialTheme.typography.bodySmall)
            Text(provider.billingNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (provider.requiresPaidApproval) {
                Row(Modifier.fillMaxWidth()) {
                    Checkbox(
                        checked = billingApproval,
                        onCheckedChange = {
                            billingApproval = it
                            AiConnectionPreferences.setPaidUsageApproval(context, provider.id, it)
                            onBillingApprovalChanged()
                        }
                    )
                    Text(
                        "I understand this provider's API may be billed separately and authorise its use under my provider account's billing settings.",
                        modifier = Modifier.padding(top = 10.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it; status = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(if (hasSavedKey) "Replace API key" else "Provider API key") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation()
            )
            if (status != null) {
                Text(status!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        runCatching {
                            credentialStore.save(provider.id, apiKey)
                            if (provider.requiresPaidApproval && !billingApproval) {
                                error("Confirm the provider billing notice before connecting.")
                            }
                            AiConnectionPreferences.setProviderEnabled(context, provider.id, true)
                            apiKey = ""
                            status = "Key saved securely. The connection will be verified with your first coaching request."
                            onConnected()
                        }.onFailure { status = it.message ?: "Could not save this connection." }
                    },
                    enabled = apiKey.isNotBlank() && (!provider.requiresPaidApproval || billingApproval)
                 ) { Text(if (hasSavedKey) "Update key" else "Connect") }
                if (connected) {
                    TextButton(onClick = onMoveUp, enabled = priority > 0) { Text("Move up") }
                    TextButton(onClick = onMoveDown, enabled = priority >= 0 && priority < lastPriority) { Text("Move down") }
                }
                if (hasSavedKey) {
                    TextButton(onClick = onDisconnected) { Text("Disconnect") }
                }
            }
        }
    }
}
