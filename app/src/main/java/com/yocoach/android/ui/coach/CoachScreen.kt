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
import com.yocoach.android.data.local.entity.CoachMessageEntity
import com.yocoach.android.data.repository.CoachConversationRepository
import com.yocoach.android.data.settings.CoachSharingPreferences
import com.yocoach.android.data.settings.AiConnectionPreferences
import com.yocoach.android.domain.coach.CoachContextCategory
import com.yocoach.android.domain.coach.CoachDataSharingConsent
import kotlinx.coroutines.launch

@Composable
fun CoachScreen() {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val repository = remember { CoachConversationRepository(database.coachMessageDao()) }
    val messages by repository.observeConversation().collectAsState(initial = emptyList())
    var draft by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var sharingConsent by remember { mutableStateOf(CoachSharingPreferences.read(context)) }
    var automaticFallback by remember { mutableStateOf(AiConnectionPreferences.automaticFallbackEnabled(context)) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Your coach", style = MaterialTheme.typography.headlineMedium)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("AI connection not active yet", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Your notes stay on this device. The secure AI connection is not active, so nothing is currently sent to an AI provider. These optional permissions control what could be shared if a secure connection is added later.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Card {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("AI connection preferences", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Compatible AI services will appear here when official connection adapters are available. You will be able to select multiple services and set their priority.",
                    style = MaterialTheme.typography.bodySmall
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("Automatically switch providers", style = MaterialTheme.typography.bodyMedium)
                        Text("Move to another selected provider after a quota limit or temporary outage.", style = MaterialTheme.typography.bodySmall)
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
                Text("No external AI provider is connected in this build.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Card {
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
            onValueChange = { draft = it; error = null },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Write a note for your coach") },
            supportingText = { Text("${draft.length}/4,000 characters · saved locally only") }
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
                    }.onFailure {
                        error = it.message ?: "Couldn't save this note."
                    }
                }
            },
            enabled = draft.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save note on this device") }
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
