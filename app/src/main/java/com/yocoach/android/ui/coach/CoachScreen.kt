package com.yocoach.android.ui.coach

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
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
import com.yocoach.android.BuildConfig
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.local.entity.CoachMessageEntity
import com.yocoach.android.data.repository.CoachConversationRepository
import com.yocoach.android.data.repository.CoachLocalContextRepository
import com.yocoach.android.data.settings.AiCredentialStore
import com.yocoach.android.domain.coach.AiProviderId
import com.yocoach.android.domain.coach.CoachConversationService
import com.yocoach.android.domain.coach.ConsentGatedCoachAiProvider
import com.yocoach.android.domain.coach.CoachPromptBuilder
import com.yocoach.android.domain.coach.CoachSendResult
import com.yocoach.android.domain.coach.HttpCoachAiProvider
import com.yocoach.android.domain.coach.MultiProviderCoachAiProvider
import com.yocoach.android.domain.coach.PaidAiRoutingPolicy
import com.yocoach.android.domain.coach.OnDeviceGeminiNanoCoachAiProvider
import com.yocoach.android.domain.coach.ON_DEVICE_GEMINI_NANO_PROVIDER_ID
import com.yocoach.android.data.settings.CoachSharingPreferences
import com.yocoach.android.data.settings.AiConnectionPreferences
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.domain.eligibility.AgeEligibility
import com.yocoach.android.ui.onboarding.AiConnectionsPanel
import com.yocoach.android.domain.coach.CoachContextCategory
import com.yocoach.android.domain.coach.CoachDataSharingConsent
import kotlinx.coroutines.launch

@Composable
fun CoachScreen(initialTopic: String? = null, onOpenSuggestedTopics: () -> Unit = {}, showConnections: Boolean = true, showConversation: Boolean = true, onOpenChat: () -> Unit = {}, onOpenConnections: () -> Unit = {}, onOpenPlanApprovals: () -> Unit = {}, onOpenWeeklyReview: () -> Unit = {}) {
    val context = LocalContext.current
    val adultEligible = AgeEligibility.isAdult(ProfilePreferences.read(context, "age"))
    val database = remember { DatabaseProvider.get(context) }
    val repository = remember { CoachConversationRepository(database.coachMessageDao()) }
    val messages by repository.observeConversation().collectAsState(initial = emptyList())
    var draft by remember(initialTopic) { mutableStateOf(initialTopic?.let { "I would like help with $it." } ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    var sharingConsent by remember { mutableStateOf(CoachSharingPreferences.read(context)) }
    var automaticFallback by remember { mutableStateOf(AiConnectionPreferences.automaticFallbackEnabled(context)) }
    var sending by remember { mutableStateOf(false) }
    var sendStatus by remember { mutableStateOf<String?>(null) }
    val credentialStore = remember { AiCredentialStore(context) }
    val localContextRepository = remember { CoachLocalContextRepository(database, context) }
    val aiProvider = remember {
        MultiProviderCoachAiProvider(
            providerOrder = {
                AgeEligibility.allowedProviderIds(
                    ProfilePreferences.read(context, "age"),
                    AiConnectionPreferences.providerOrder(context)
                )
            },
            credentialAvailable = { id ->
                val provider = AiProviderId.fromId(id)
                if (id == ON_DEVICE_GEMINI_NANO_PROVIDER_ID) {
                    AiConnectionPreferences.onDeviceAiAvailable(context)
                } else {
                    AgeEligibility.isAdult(ProfilePreferences.read(context, "age")) &&
                        provider != null && credentialStore.read(id) != null &&
                        PaidAiRoutingPolicy.isAllowed(
                            requiresPaidApproval = provider.requiresPaidApproval,
                            paidServicesEnabled = AiConnectionPreferences.paidAiServicesEnabled(context),
                            providerUsageApproved = AiConnectionPreferences.paidUsageApproved(context, id)
                        )
                }
            },
            automaticFallbackEnabled = { AiConnectionPreferences.automaticFallbackEnabled(context) },
            providerFactory = { id ->
                if (id == ON_DEVICE_GEMINI_NANO_PROVIDER_ID) {
                    OnDeviceGeminiNanoCoachAiProvider()
                } else if (AgeEligibility.isAdult(ProfilePreferences.read(context, "age"))) {
                    val provider = AiProviderId.fromId(id)
                    val key = credentialStore.read(id)
                    if (provider != null && !key.isNullOrBlank()) {
                        ConsentGatedCoachAiProvider(HttpCoachAiProvider(provider, key)) {
                            AgeEligibility.isAdult(ProfilePreferences.read(context, "age")) &&
                                CoachSharingPreferences.read(context).allowsChatMessages &&
                                PaidAiRoutingPolicy.isAllowed(
                                    requiresPaidApproval = provider.requiresPaidApproval,
                                    paidServicesEnabled = AiConnectionPreferences.paidAiServicesEnabled(context),
                                    providerUsageApproved = AiConnectionPreferences.paidUsageApproved(context, id)
                                )
                        }
                    } else null
                } else {
                    null
                }
            }
        )
    }
    val conversationService = remember {
        CoachConversationService(repository, aiProvider) { CoachSharingPreferences.read(context) }
    }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Your coach", style = MaterialTheme.typography.headlineMedium, color = com.yocoach.android.ui.theme.YoCoachCategoryColors.coach)
            TextButton(onClick = onOpenSuggestedTopics) { Text("Suggested topics") }
        }
        if (showConnections) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Your AI connections", style = MaterialTheme.typography.titleSmall)
                Text(
                    if (adultEligible) {
                        "Connect one or more supported providers below. Requests are sent directly to the provider you selected, using your own API credentials. Your notes remain local unless you enable coach-message sharing."
                    } else {
                        "AI responses are unavailable for under-18 profiles in this release. Your messages remain stored on this device, and no AI provider receives them."
                    },
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "AI guidance can be inaccurate and is not medical care. Do not train through pain or use Coach to diagnose symptoms. Seek qualified help for concerning health or injury questions. Yo! Coach will not change your programme or settings without your approval.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Card {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("AI connection preferences", style = MaterialTheme.typography.titleMedium)
                AiConnectionsPanel()
                if (adultEligible) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f).padding(end = 12.dp)) {
                            Text("Automatically switch providers", style = MaterialTheme.typography.bodyMedium)
                            Text("Move to another selected provider after a quota or context limit, or a temporary outage.", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = automaticFallback,
                            onCheckedChange = { enabled ->
                                automaticFallback = enabled
                                AiConnectionPreferences.saveSetup(
                                    context,
                                    enabled,
                                    AiConnectionPreferences.selectedProviderIds(context)
                                )
                            }
                        )
                    }
                } else {
                    Text(
                        "AI provider routing is disabled for under-18 profiles. No AI service receives your messages or personal summaries.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Card {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("AI data-sharing permissions", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (adultEligible) {
                        "Every category starts off. Summary permissions and conversation permission are separate. Turning on a summary never gives permission to send the questions or notes you type."
                    } else {
                        "AI responses are unavailable for under-18 profiles in this release. No AI provider receives your messages or personal summaries."
                    },
                    style = MaterialTheme.typography.bodySmall
                )
                if (adultEligible) {
                    CoachContextCategory.entries.forEach { category ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(category.title, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    category.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = sharingConsent.allows(category),
                                onCheckedChange = { enabled ->
                                    CoachSharingPreferences.setEnabled(context, category, enabled)
                                    val updated = sharingConsent.enabledCategories.toMutableSet()
                                    if (enabled) updated.add(category) else updated.remove(category)
                                    sharingConsent = CoachDataSharingConsent(updated)
                                }
                            )
                        }
                    }
                    TextButton(
                        onClick = {
                            CoachSharingPreferences.disableAll(context)
                            sharingConsent = CoachDataSharingConsent()
                        },
                        enabled = sharingConsent.enabledCategories.isNotEmpty()
                    ) { Text("Turn all sharing off") }
                    Text(
                        when {
                            sharingConsent.allowsChatMessages ->
                                "Coach-message sharing is enabled. Only the selected summary categories may accompany those messages. You can switch this permission off at any time."
                            sharingConsent.allowsAnyContext ->
                                "Your selected summaries are saved on this device, but AI cannot receive your coach messages until the separate Coach messages permission is enabled."
                            else ->
                                "No conversation or personal-summary sharing is permitted."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        "All AI data-sharing permissions are disabled for under-18 profiles. These controls cannot be enabled until an age-appropriate, contractually approved AI provider is available.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(if (adultEligible) "Your coach is learning your routine" else "Your routine notes stay on this device", style = MaterialTheme.typography.titleSmall)
                Text(
                    if (adultEligible) {
                        "You can start chatting straight away. A week of consistent logs can reveal early patterns; a month gives a steadier picture across training, nutrition, hydration and recovery. Only the sharing categories you enable can accompany a Coach message."
                    } else {
                        "You can save notes locally. AI replies are unavailable for under-18 profiles in this release, and no provider receives these notes."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        }
        if (showConversation && !showConnections) {
            TextButton(onClick = onOpenConnections) { Text("Manage AI connections and sharing") }
        }
        if (!showConversation) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Your coach is ready", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (adultEligible) {
                            "Ask questions, review your progress or explore suggested topics. Messages are saved locally and shared only with the permissions you choose."
                        } else {
                            "You can save notes locally. AI replies are unavailable for under-18 profiles in this release, and no provider receives your messages."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedButton(onClick = onOpenPlanApprovals, modifier = Modifier.fillMaxWidth()) {
                        Text("Plan approvals")
                    }
                    OutlinedButton(onClick = onOpenWeeklyReview, modifier = Modifier.fillMaxWidth()) {
                        Text("Weekly review")
                    }
                    Button(onClick = onOpenChat, modifier = Modifier.fillMaxWidth()) { Text(if (adultEligible) "Open Coach Chat" else "Open Coach Notes") }
                }
            }
        }
        if (showConversation) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Conversation", style = MaterialTheme.typography.titleMedium)
            if (messages.isNotEmpty()) {
                TextButton(onClick = {
                    scope.launch { repository.clearConversation() }
                }) { Text("Clear") }
            }
        }
        if (messages.isEmpty()) {
            Text(
                "Send a message to your coach. It will be saved on this device, and shared only when you enable Coach messages permission.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                messages.takeLast(20).forEach { message ->
                    CoachNoteBubble(message)
                }
                if (messages.size > 20) {
                    Text(
                        "Showing the 20 most recent notes.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        OutlinedTextField(
            value = draft,
            onValueChange = { draft = it.take(CoachPromptBuilder.MAX_HISTORY_MESSAGE_LENGTH); error = null; sendStatus = null },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Message your coach") },
            supportingText = { Text("${draft.length}/4,000 characters · messages are stored on this device") }
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        sendStatus?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }
        Button(
            onClick = {
                val message = draft.trim()
                scope.launch {
                    sending = true
                    error = null
                    sendStatus = null
                    try {
                        val contextSnapshot = runCatching { localContextRepository.build() }
                            .getOrDefault(com.yocoach.android.domain.coach.CoachUserContext())
                        when (conversationService.send(message, System.currentTimeMillis(), contextSnapshot)) {
                            is CoachSendResult.Replied -> {
                                draft = ""
                                sendStatus = "Yo! Coach has replied."
                            }
                            CoachSendResult.ContextSharingNotApproved -> {
                                draft = ""
                                sendStatus = when {
                                    AgeEligibility.isUnder18(ProfilePreferences.read(context, "age")) ->
                                        "Your message was saved locally. AI replies are unavailable for under-18 profiles in this release."
                                    !BuildConfig.DEBUG && !BuildConfig.EXTERNAL_AI_ENABLED ->
                                        "Your message was saved locally. AI connections are disabled in this release; no provider received it."
                                    else ->
                                        "Your message was saved locally. Coach-message permission is off or was revoked before the AI request. Re-enable it if you want an AI reply."
                                }
                            }
                            CoachSendResult.ProviderUnavailable -> {
                                draft = ""
                                sendStatus = when {
                                    AgeEligibility.isUnder18(ProfilePreferences.read(context, "age")) ->
                                        "Your message was saved locally. No AI provider is available for under-18 profiles in this release."
                                    !BuildConfig.DEBUG && !BuildConfig.EXTERNAL_AI_ENABLED ->
                                        "Your message was saved locally. AI connections are disabled in this release; no provider received it."
                                    else ->
                                        "Your message was saved locally. Connect an approved AI provider above, or check that your selected primary provider is ready."
                                }
                            }
                            CoachSendResult.ReplyRejected -> {
                                draft = ""
                                sendStatus = "Your message was saved, but the AI returned an empty or invalid response, so it was not saved."
                            }
                            CoachSendResult.ProviderFailed -> {
                                draft = ""
                                sendStatus = "Your message was saved. The AI provider could not complete this request. Check its credentials, usage/context limit or provider status."
                            }
                        }
                    } catch (failure: Exception) {
                        error = failure.message ?: "Couldn't send this message."
                    } finally {
                        sending = false
                    }
                }
            },
            enabled = draft.isNotBlank() && !sending,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (sending) CircularProgressIndicator() else Text("Send to Yo! Coach")
        }
        }
    }
}

@Composable
private fun CoachNoteBubble(message: CoachMessageEntity) {
    val isUser = message.role == "USER"
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isUser) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (isUser) "You" else "Yo! Coach", style = MaterialTheme.typography.labelMedium)
            Text(message.content, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
