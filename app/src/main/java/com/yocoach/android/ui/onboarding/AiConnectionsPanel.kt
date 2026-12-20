package com.yocoach.android.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import com.yocoach.android.BuildConfig
import com.yocoach.android.data.settings.AiConnectionPreferences
import com.yocoach.android.data.settings.AiCredentialStore
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.domain.coach.AiProviderId
import com.yocoach.android.domain.coach.CoachAiReleasePolicy
import com.yocoach.android.domain.coach.ON_DEVICE_GEMINI_NANO_PROVIDER_ID
import com.yocoach.android.domain.eligibility.AgeEligibility
import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.Feature
import com.google.mlkit.genai.common.ExperimentalGenAiApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

@Composable
fun AiConnectionsPanel() {
    val context = LocalContext.current
    val credentialStore = remember { AiCredentialStore(context) }
    var revision by remember { mutableIntStateOf(0) }
    val providerOrder = remember(revision) { AiConnectionPreferences.providerOrder(context) }
    val adultEligible = AgeEligibility.isAdult(ProfilePreferences.read(context, "age"))
    val availableExternalProviders = if (adultEligible) {
        AiProviderId.entries.filter { provider ->
            CoachAiReleasePolicy.isProviderAllowed(
                providerId = provider.id,
                isDebugBuild = BuildConfig.DEBUG,
                externalAiEnabled = BuildConfig.EXTERNAL_AI_ENABLED
            )
        }
    } else {
        emptyList()
    }
    val externalProvidersAllowed = availableExternalProviders.isNotEmpty()
    val onDeviceProviderAllowed = adultEligible && CoachAiReleasePolicy.isProviderAllowed(
        providerId = ON_DEVICE_GEMINI_NANO_PROVIDER_ID,
        isDebugBuild = BuildConfig.DEBUG,
        externalAiEnabled = BuildConfig.EXTERNAL_AI_ENABLED
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Available AI connections", style = MaterialTheme.typography.titleMedium)
        if (onDeviceProviderAllowed) {
            OnDeviceGeminiNanoConnectionCard(
                externalProvidersAllowed = externalProvidersAllowed,
                onProviderOrderChanged = { revision++ }
            )
        }
        if (externalProvidersAllowed) {
            Text(
                "These are supported developer-API connections, not automatic access to the AI apps or subscriptions installed on your phone. Add the provider's API key to authorise Yo! Coach.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else if (adultEligible) {
            Text(
                "No AI provider is enabled in this release. Google Gemini Developer API and Gemini Nano are not approved for this 14+ consumer app under Google's current terms; Groq is not available for consumer use, and OpenRouter is disabled until its routed model terms are reviewed. OpenAI API may be enabled only after owner approval, age-assurance, privacy, semantic response-safety and cost review.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text(
                "AI connections are unavailable for under-18 profiles. Google GenAI cannot be used in this 14+ app under current terms, and external providers remain adult-only. Non-AI features remain available; no AI provider receives your data. Existing AI credentials are cleared when under-18 mode is activated.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        availableExternalProviders.forEach { provider ->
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
        if (externalProvidersAllowed) {
            Text(
                "A saved key is encrypted using Android Keystore on this device. Yo! Coach does not upload keys to its own server. Provider requests go directly to the provider over HTTPS. Provider terms, retention and billing still apply. A rooted or compromised phone may expose a key while it is being used, so revoke a key if the device is lost or compromised.",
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
    val uriHandler = LocalUriHandler.current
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
            TextButton(onClick = { uriHandler.openUri(provider.keyCreationUrl) }) { Text("Get API key") }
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

@OptIn(ExperimentalGenAiApi::class)
@Composable
private fun OnDeviceGeminiNanoConnectionCard(
    externalProvidersAllowed: Boolean,
    onProviderOrderChanged: () -> Unit
) {
    val context = LocalContext.current
    val model = remember { runCatching { Generation.getClient() }.getOrNull() }
    val scope = rememberCoroutineScope()
    var featureStatus by remember { mutableIntStateOf(-1) }
    var downloading by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Checking whether this phone supports on-device AI...") }
    val selected = ON_DEVICE_GEMINI_NANO_PROVIDER_ID in AiConnectionPreferences.providerOrder(context)

    LaunchedEffect(model) {
        if (model == null) {
            featureStatus = FeatureStatus.UNAVAILABLE
            AiConnectionPreferences.setOnDeviceAiAvailable(context, false)
            statusText = if (externalProvidersAllowed) {
                "On-device AI could not be started on this phone. You can still connect a cloud provider."
            } else {
                "On-device AI could not be started on this phone. External AI is disabled for under-18 profiles."
            }
            return@LaunchedEffect
        }
        try {
            featureStatus = model.checkStatus()
            if (featureStatus == FeatureStatus.AVAILABLE &&
                Feature.SYSTEM_PROMPT !in model.getAvailableFeatures()
            ) {
                featureStatus = FeatureStatus.UNAVAILABLE
                statusText = "This phone's on-device model does not support the system instructions required for safe coaching."
            } else {
                statusText = when (featureStatus) {
                FeatureStatus.AVAILABLE -> "Ready. Prompts are processed on this phone and are not sent to a cloud AI provider."
                FeatureStatus.DOWNLOADABLE -> "Available to download on this phone. The model download may be large; Wi-Fi is recommended."
                FeatureStatus.DOWNLOADING -> "The on-device model is currently downloading."
                    else -> "Gemini Nano is not supported or is not currently available on this phone."
                }
            }
            AiConnectionPreferences.setOnDeviceAiAvailable(
                context, featureStatus == FeatureStatus.AVAILABLE
            )
        } catch (_: Exception) {
            featureStatus = FeatureStatus.UNAVAILABLE
            AiConnectionPreferences.setOnDeviceAiAvailable(context, false)
            statusText = if (externalProvidersAllowed) {
                "Could not check on-device AI availability. You can still connect a cloud provider."
            } else {
                "Could not check on-device AI availability. External AI is disabled for under-18 profiles."
            }
        }
    }
    DisposableEffect(model) {
        onDispose { model?.close() }
    }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("On-device AI · Gemini Nano", style = MaterialTheme.typography.titleSmall)
            Text(
                "Uses Android AICore on supported phones. No API key or subscription is needed. Once ready, prompts are processed locally. The initial model download may use internet.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(statusText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                if (externalProvidersAllowed) {
                    "Gemini Nano has per-app usage limits and a smaller context window than many cloud models. A cloud provider higher in your priority list will receive requests first. If automatic fallback is on, a selected cloud provider may also receive your prompt when this model cannot respond. Put Gemini Nano first and turn fallback off to keep requests on-device only."
                } else {
                    "External AI is disabled for this profile. If Gemini Nano is selected, prompts stay on this phone. If it is unavailable, no cloud fallback is attempted."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (downloading) {
                CircularProgressIndicator()
            } else if (featureStatus == FeatureStatus.DOWNLOADABLE) {
                Button(
                    onClick = {
                        scope.launch {
                            val activeModel = model ?: return@launch
                            downloading = true
                            try {
                                activeModel.download().collect { downloadStatus ->
                                    when (downloadStatus) {
                                        is DownloadStatus.DownloadStarted -> statusText = "Starting on-device model download..."
                                        is DownloadStatus.DownloadProgress -> statusText = "Downloading the on-device model..."
                                        DownloadStatus.DownloadCompleted -> statusText = "Download complete. Preparing the model..."
                                        is DownloadStatus.DownloadFailed -> throw downloadStatus.e
                                    }
                                }
                                featureStatus = activeModel.checkStatus()
                                val available = featureStatus == FeatureStatus.AVAILABLE
                                AiConnectionPreferences.setOnDeviceAiAvailable(context, available)
                                if (available) {
                                    AiConnectionPreferences.setProviderEnabled(context, ON_DEVICE_GEMINI_NANO_PROVIDER_ID, true)
                                    onProviderOrderChanged()
                                    statusText = "Ready and added to your AI priority list. This AI stays on your phone."
                                } else {
                                    statusText = "The model download finished, but the device has not made it available yet."
                                }
                            } catch (_: Exception) {
                                statusText = "The model could not be downloaded. You can try again later or use another AI."
                            } finally {
                                downloading = false
                            }
                        }
                    }
                ) { Text("Download on-device model") }
            } else if (featureStatus == FeatureStatus.AVAILABLE) {
                Button(
                    onClick = {
                        AiConnectionPreferences.setProviderEnabled(
                            context, ON_DEVICE_GEMINI_NANO_PROVIDER_ID, !selected
                        )
                        onProviderOrderChanged()
                    }
                ) { Text(if (selected) "Remove from AI priority list" else "Add to AI priority list") }
                if (selected) {
                    Text("Selected priority: ${AiConnectionPreferences.providerOrder(context).indexOf(ON_DEVICE_GEMINI_NANO_PROVIDER_ID) + 1}", style = MaterialTheme.typography.labelSmall)
                }
            } else if (selected) {
                Button(
                    onClick = {
                        AiConnectionPreferences.setProviderEnabled(context, ON_DEVICE_GEMINI_NANO_PROVIDER_ID, false)
                        onProviderOrderChanged()
                    }
                ) { Text("Remove from AI priority list") }
            }
        }
    }
}
