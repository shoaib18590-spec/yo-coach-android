package com.yocoach.android.ui.coach

import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.yocoach.android.data.ai.FallbackCoachAiProvider
import com.yocoach.android.data.ai.GeminiApiKeyStore
import com.yocoach.android.data.ai.CoachAiProviderRegistry
import com.yocoach.android.data.ai.LocalCoachAiUsageLimiter
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.repository.CoachConversationRepository
import com.yocoach.android.data.repository.CoachLocalContextRepository
import com.yocoach.android.data.settings.CoachSharingPreferences
import com.yocoach.android.data.settings.CoachProviderPreferences
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.domain.coach.CoachAiReleasePolicy
import com.yocoach.android.domain.coach.CoachAiUsageRules
import com.yocoach.android.domain.coach.CoachContextCategory
import com.yocoach.android.domain.coach.CoachConversationService
import com.yocoach.android.domain.coach.CoachDataSharingConsent
import com.yocoach.android.domain.coach.CoachSendResult
import com.yocoach.android.domain.eligibility.AgeEligibility
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun CoachScreen() {
    val context = LocalContext.current.applicationContext
    val database = remember { DatabaseProvider.get(context) }
    val repository = remember { CoachConversationRepository(database.coachMessageDao()) }
    val messages by repository.observeConversation().collectAsStateWithLifecycle(initialValue = emptyList())
    val localContextRepository = remember { CoachLocalContextRepository(database, context) }
    val usageLimiter = remember { LocalCoachAiUsageLimiter(context) }
    val scope = rememberCoroutineScope()
    val savedAge = ProfilePreferences.read(context, "age")
    val under18 = AgeEligibility.isUnder18(savedAge)
    val adultEligible = AgeEligibility.isAdult(savedAge)
    var draft by rememberSaveable { mutableStateOf("") }
    var keyDraft by rememberSaveable(adultEligible) { mutableStateOf("") }
    var hasGeminiKey by remember(adultEligible) { mutableStateOf(adultEligible && GeminiApiKeyStore.read(context) != null) }
    var keyVersion by remember { mutableStateOf(0) }
    var geminiEnabled by remember(adultEligible) { mutableStateOf(adultEligible && CoachProviderPreferences.isEnabled(context, CoachProviderPreferences.GEMINI)) }
    var consent by remember(adultEligible) { mutableStateOf(if (adultEligible) CoachSharingPreferences.read(context) else CoachDataSharingConsent()) }
    var error by remember { mutableStateOf<String?>(null) }
    var savedNotice by remember { mutableStateOf<String?>(null) }

    val provider = remember(hasGeminiKey, keyVersion, adultEligible, geminiEnabled) {
        val enabledIds = if (adultEligible && geminiEnabled) {
            CoachProviderPreferences.enabledProviders(context)
        } else {
            emptySet()
        }
        val adapters = CoachAiProviderRegistry.createEnabledProviders(
            enabledProviderIds = enabledIds,
            geminiApiKey = if (adultEligible) GeminiApiKeyStore.read(context) else null
        )
        adapters.takeIf { it.isNotEmpty() }?.let(::FallbackCoachAiProvider)
    }
    val conversationService = remember(repository, provider) {
        CoachConversationService(
            repository = repository,
            provider = provider,
            currentConsent = { CoachSharingPreferences.read(context) },
            aiEnabled = { CoachAiReleasePolicy.ENABLED },
            isAiEligible = { AgeEligibility.isAdult(ProfilePreferences.read(context, "age")) },
            usageLimiter = usageLimiter
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Yo! Coach", style = MaterialTheme.typography.headlineMedium)
        Card {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (under18) "AI coaching is unavailable in under-18 mode"
                    else if (!adultEligible) "Confirm an eligible adult profile first"
                    else if (CoachAiReleasePolicy.ENABLED) "AI coaching is available when configured"
                    else "AI connection is not enabled yet",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    if (under18) {
                        "AI sharing is disabled for under-18 accounts. Your coach notes stay on this device. Involve a parent or guardian in exercise and wellbeing decisions."
                    } else if (!adultEligible) {
                        "AI setup is hidden until an eligible adult age is confirmed in your profile. Your notes remain on this device."
                    } else if (CoachAiReleasePolicy.ENABLED) {
                        "Gemini requests use your own API key. Only the categories you explicitly enable and your message are sent. Workout changes remain proposals and require your approval."
                    } else {
                        "The Gemini adapter and encrypted key storage are prepared, but outbound AI requests remain disabled until provider terms, UK data-protection, safeguarding and cost controls have been reviewed. Nothing is sent to an AI provider in this build."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (adultEligible) {
            Text("AI provider", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("Gemini", style = MaterialTheme.typography.bodyMedium)
                    Text("Use the integrated Gemini adapter when it is configured. Other providers will appear here only when their adapters are implemented.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = geminiEnabled,
                    onCheckedChange = { enabled ->
                        runCatching { CoachProviderPreferences.setEnabled(context, CoachProviderPreferences.GEMINI, enabled) }
                            .onSuccess { geminiEnabled = enabled; error = null }
                            .onFailure { error = it.message ?: "Couldn't save provider selection." }
                    }
                )
            }
            Text(
                "Gemini is the first integrated provider. Other services can be added through explicit provider adapters. Android has no universal way to grant an app access to every AI app installed on the phone.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = keyDraft,
                onValueChange = { keyDraft = it.take(512); error = null },
                label = { Text("Gemini API key") },
                supportingText = { Text("Stored encrypted on this device. Never share your key with anyone.") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        runCatching { GeminiApiKeyStore.save(context, keyDraft) }
                            .onSuccess {
                                hasGeminiKey = true
                                keyVersion += 1
                                keyDraft = ""
                                error = null
                                savedNotice = "Gemini key saved securely on this device."
                            }
                            .onFailure { error = it.message ?: "Couldn't save the Gemini key." }
                    },
                    enabled = keyDraft.isNotBlank()
                ) { Text("Save key") }
                if (hasGeminiKey) {
                    Button(onClick = {
                        runCatching { GeminiApiKeyStore.clear(context) }
                            .onSuccess {
                                hasGeminiKey = false
                                keyVersion += 1
                                keyDraft = ""
                                error = null
                                savedNotice = "Gemini key cleared from this device."
                            }
                            .onFailure { error = it.message ?: "Couldn't clear the Gemini key." }
                    }) { Text("Remove key") }
                }
            }
            Text(
                if (hasGeminiKey) "Gemini key is saved." else "No Gemini key is saved.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text("Choose what Yo! Coach may share", style = MaterialTheme.typography.titleMedium)
            Text(
                "Every category is optional. Conversation messages are a separate permission. You can switch any permission off at any time.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            CoachContextCategory.entries.forEach { category ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(category.title, style = MaterialTheme.typography.bodyMedium)
                        Text(category.description, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = consent.allows(category),
                        onCheckedChange = { enabled ->
                            CoachSharingPreferences.setEnabled(context, category, enabled)
                            consent = CoachSharingPreferences.read(context)
                            error = null
                        }
                    )
                }
            }
            Text(
                "Yo! Coach also caps requests at ${CoachAiUsageRules.MAX_REQUESTS_PER_DAY} per local day with a ${CoachAiUsageRules.MIN_INTERVAL_MILLIS / 1_000}-second minimum gap. This is an app safety limit, not a billing guarantee. Google may apply its own Gemini limits or charges.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!CoachAiReleasePolicy.ENABLED) {
                Text(
                    "Provider setup and sharing choices are saved locally, but sending is locked until the release checks are complete.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text("Conversation notes", style = MaterialTheme.typography.titleMedium)
        if (messages.isEmpty()) {
            Text(
                "Save questions, training reflections or topics to discuss. Notes remain on this device unless you later choose to send a message while AI is enabled.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            messages.forEach { message ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            if (message.role == "USER") "You" else "Yo! Coach",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(message.content)
                    }
                }
            }
        }

        OutlinedTextField(
            value = draft,
            onValueChange = { draft = it.take(CoachConversationRepository.MAX_MESSAGE_LENGTH); error = null },
            label = { Text("Write a note for Yo! Coach") },
            supportingText = { Text("${draft.length}/4,000 characters · stored on this device") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        Button(
            onClick = {
                scope.launch {
                    runCancellable { repository.saveUserMessage(draft, System.currentTimeMillis()) }
                        .onSuccess {
                            draft = ""
                            error = null
                            savedNotice = "Note saved on this device."
                        }
                        .onFailure { error = it.message ?: "Couldn't save this note." }
                }
            },
            enabled = draft.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save note on this device") }

        if (adultEligible) {
            Button(
                onClick = {
                    scope.launch {
                        val localContext = runCancellable { localContextRepository.build() }.getOrElse {
                            error = it.message ?: "Couldn't prepare your local coaching context."
                            return@launch
                        }
                        when (conversationService.send(draft, System.currentTimeMillis(), localContext)) {
                            is CoachSendResult.Replied -> {
                                draft = ""
                                error = null
                                savedNotice = "Yo! Coach replied."
                            }
                            CoachSendResult.ProviderUnavailable -> {
                                draft = ""
                                error = "AI is unavailable or not configured. Your message remains saved locally."
                            }
                            CoachSendResult.RateLimited -> {
                                draft = ""
                                error = "The Gemini usage limit was reached. Your message remains saved locally."
                            }
                            CoachSendResult.UsageLimitReached -> {
                                draft = ""
                                error = "Yo! Coach's local daily request limit or minimum gap was reached. Your message remains saved locally."
                            }
                            CoachSendResult.ContextSharingNotApproved -> {
                                draft = ""
                                error = "Enable conversation-message sharing before sending. Your message remains saved locally."
                            }
                            CoachSendResult.ReplyRejected -> {
                                draft = ""
                                error = "The provider response did not pass the app's safety checks."
                            }
                            CoachSendResult.ProviderFailed -> {
                                draft = ""
                                error = "Couldn't get a response from Gemini. Your message remains saved locally."
                            }
                        }
                    }
                },
                enabled = draft.isNotBlank() && hasGeminiKey && geminiEnabled && consent.allowsChatMessages && CoachAiReleasePolicy.ENABLED,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Send to Yo! Coach") }
        }
        savedNotice?.let {
            Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
        }
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}

private suspend fun <T> runCancellable(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (failure: Exception) {
    Result.failure(failure)
}
