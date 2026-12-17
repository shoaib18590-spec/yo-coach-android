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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.ai.GeminiApiKeyStore
import com.yocoach.android.data.ai.GeminiCoachAiProvider
import com.yocoach.android.data.ai.FallbackCoachAiProvider
import com.yocoach.android.data.local.entity.CoachMessageEntity
import com.yocoach.android.data.repository.CoachConversationRepository
import com.yocoach.android.data.repository.CoachLocalContextRepository
import com.yocoach.android.data.settings.CoachSharingPreferences
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.domain.eligibility.AgeEligibility
import com.yocoach.android.domain.coach.CoachContextCategory
import com.yocoach.android.domain.coach.CoachDataSharingConsent
import com.yocoach.android.domain.coach.CoachConversationService
import com.yocoach.android.domain.coach.CoachSendResult
import com.yocoach.android.domain.coach.CoachUserContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException

@Composable
fun CoachScreen() {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val repository = remember { CoachConversationRepository(database.coachMessageDao()) }
    val messages by repository.observeConversation().collectAsState(initial = emptyList())
    var draft by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var sharingConsent by remember { mutableStateOf(CoachSharingPreferences.read(context)) }
    var geminiKeyDraft by remember { mutableStateOf("") }
    var geminiConfigured by remember { mutableStateOf(GeminiApiKeyStore.read(context) != null) }
    var aiStatus by remember { mutableStateOf<String?>(null) }
    var sendingToAi by remember { mutableStateOf(false) }
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    LaunchedEffect(under18) {
        if (under18) {
            CoachSharingPreferences.disableAll(context)
            GeminiApiKeyStore.clear(context)
            geminiConfigured = false
            geminiKeyDraft = ""
            sharingConsent = CoachDataSharingConsent()
        }
    }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Your coach", style = MaterialTheme.typography.headlineMedium)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(when { under18 -> "AI coaching is unavailable in under-18 mode"; geminiConfigured -> "Gemini key is ready"; else -> "AI connection not active yet" }, style = MaterialTheme.typography.titleSmall)
                Text(
                    if (under18) {
                        "Your notes stay on this device. AI sharing permissions are disabled for under-18 accounts while youth privacy and safeguarding requirements are reviewed. Nothing is sent to an AI provider."
                    } else if (geminiConfigured) {
                        "Your Gemini key is encrypted on this device. No message is sent until you enable Coach messages sharing and press Send. Only the summary categories you select can accompany the message."
                    } else {
                        "Your notes stay on this device. No AI provider is configured yet. Add your own Gemini key and explicitly enable message sharing before sending anything."
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        if (!under18) Card {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("AI data-sharing permissions", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Every category starts off. Summary permissions and conversation permission are separate. Turning on a summary never gives permission to send the questions or notes you type.",
                    style = MaterialTheme.typography.bodySmall
                )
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
            }
        }
        if (!under18) {
            Card {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Gemini connection", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Connect your own Google AI Studio API key. It is encrypted with Android Keystore and excluded from backups. Requests try Gemini 4 Hydrogen first and Gemini 3.8 Flash if the first model fails. Google account quotas and pricing apply; check current free-tier limits before enabling. Yo! Coach does not include an API allowance.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    TextButton(onClick = { uriHandler.openUri("https://aistudio.google.com/apikey") }) {
                        Text("Get a Google AI Studio API key")
                    }
                    if (geminiConfigured) {
                        Text("Gemini API key saved securely on this device.", color = MaterialTheme.colorScheme.primary)
                        TextButton(onClick = {
                            GeminiApiKeyStore.clear(context)
                            geminiConfigured = false
                            aiStatus = "Gemini key removed from this device."
                        }) { Text("Remove Gemini key") }
                    } else {
                        OutlinedTextField(
                            value = geminiKeyDraft,
                            onValueChange = { geminiKeyDraft = it.take(512); aiStatus = null },
                            label = { Text("Google AI Studio API key") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                runCatching { GeminiApiKeyStore.save(context, geminiKeyDraft) }
                                    .onSuccess {
                                        geminiConfigured = true
                                        geminiKeyDraft = ""
                                        aiStatus = "Gemini key encrypted and saved. Enable Coach messages sharing before sending a message."
                                    }
                                    .onFailure { aiStatus = it.message ?: "Couldn't save the Gemini key." }
                            },
                            enabled = geminiKeyDraft.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Save Gemini key securely") }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Conversation notes", style = MaterialTheme.typography.titleMedium)
            if (messages.isNotEmpty()) {
                TextButton(onClick = {
                    scope.launch { repository.clearConversation() }
                }) { Text("Clear") }
            }
        }
        if (messages.isEmpty()) {
            Text(
                "Save a question or note you'd like to discuss with your coach later.",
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
            onValueChange = { draft = it.take(CoachConversationRepository.MAX_MESSAGE_LENGTH); error = null },
            enabled = !sendingToAi,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Write a message for Yo! Coach") },
            supportingText = { Text("${draft.length}/4,000 characters · saved locally unless you choose Send and have enabled Coach messages sharing") }
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = {
                scope.launch {
                    runCatching {
                        repository.saveUserMessage(draft, System.currentTimeMillis())
                    }.onSuccess {
                        draft = ""
                        error = null
                        aiStatus = "Note saved on this device only."
                    }.onFailure {
                        error = it.message ?: "Couldn't save this note."
                    }
                }
            },
            enabled = draft.isNotBlank() && !sendingToAi,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save note on this device") }
        if (!under18) {
            Text(
                if (!geminiConfigured) "Add a Gemini key to activate AI. Your notes can still be saved locally."
                else if (!sharingConsent.allowsChatMessages) "Enable the separate Coach messages permission to send a message. Summary permissions alone do not allow chat messages."
                else "Sending shares your message and only the summary categories you selected with Google Gemini.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = {
                    val message = draft.trim()
                    sendingToAi = true
                    aiStatus = null
                    scope.launch {
                        try {
                            val currentConsent = CoachSharingPreferences.read(context)
                            val localContext = if (currentConsent.allowsAnyContext) {
                                withContext(Dispatchers.IO) {
                                    CoachLocalContextRepository(database, context).build()
                                }
                            } else CoachUserContext()
                            val savedKey = GeminiApiKeyStore.read(context)
                            geminiConfigured = savedKey != null
                            val provider = savedKey?.let { key ->
                                FallbackCoachAiProvider(
                                    listOf(
                                        GeminiCoachAiProvider(key, GeminiCoachAiProvider.DEFAULT_MODEL),
                                        GeminiCoachAiProvider(key, "gemini-3.8-flash")
                                    )
                                )
                            }
                            val service = CoachConversationService(
                                repository = repository,
                                provider = provider,
                                currentConsent = { CoachSharingPreferences.read(context) }
                            )
                            val result = service.send(
                                content = message,
                                createdAtEpochMillis = System.currentTimeMillis(),
                                localContext = localContext
                            )
                            draft = ""
                            aiStatus = when (result) {
                                is CoachSendResult.Replied -> "Gemini replied. Your conversation is saved on this device."
                                CoachSendResult.ProviderUnavailable -> "Your message was saved locally, but Gemini is unavailable. Check your API key."
                                CoachSendResult.RateLimited -> "Your message was saved locally. Gemini's current rate limit was reached; try again later."
                                CoachSendResult.ContextSharingNotApproved -> "Your message was saved locally. Enable Coach messages sharing before sending."
                                CoachSendResult.ReplyRejected -> "Your message was saved locally, but the response did not pass Yo! Coach safety checks."
                                CoachSendResult.ProviderFailed -> "Your message was saved locally, but the Gemini request failed. Check your connection and try again."
                            }
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (failure: Exception) {
                            aiStatus = failure.message ?: "Couldn't send the message to Gemini. Your draft is still available."
                        } finally {
                            sendingToAi = false
                        }
                    }
                },
                enabled = draft.isNotBlank() && geminiConfigured && sharingConsent.allowsChatMessages && !sendingToAi,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (sendingToAi) "Sending to Gemini…" else "Send to Yo! Coach") }
        }
        aiStatus?.let { status -> Text(status, style = MaterialTheme.typography.bodySmall, color = if (status.startsWith("Your message was saved locally, but") || status.startsWith("Your message was saved locally. Gemini")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) }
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
