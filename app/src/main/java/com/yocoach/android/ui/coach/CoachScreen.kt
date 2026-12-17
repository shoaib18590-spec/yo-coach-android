package com.yocoach.android.ui.coach

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yocoach.android.data.ai.GeminiApiKeyStore
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.repository.CoachConversationRepository
import com.yocoach.android.data.settings.CoachSharingPreferences
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.domain.eligibility.AgeEligibility
import kotlinx.coroutines.launch

@Composable
fun CoachScreen() {
    val context = LocalContext.current.applicationContext
    val database = remember { DatabaseProvider.get(context) }
    val repository = remember { CoachConversationRepository(database.coachMessageDao()) }
    val messages by repository.observeConversation().collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    var draft by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var savedNotice by remember { mutableStateOf<String?>(null) }

    // AI release is deliberately disabled until privacy, safeguarding, terms and cost
    // controls are reviewed. Remove any previous local key or sharing permissions.
    LaunchedEffect(Unit) {
        CoachSharingPreferences.disableAll(context)
        GeminiApiKeyStore.clear(context)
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
                    else "AI connection is not enabled yet",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    if (under18) {
                        "AI sharing is disabled for under-18 accounts. Your coach notes stay on this device. Involve a parent or guardian in exercise and wellbeing decisions."
                    } else {
                        "The Gemini adapter and encrypted key storage are prepared, but outbound AI requests are disabled until provider terms, UK data-protection, safeguarding and cost controls have been reviewed. No message, profile, health or nutrition data is sent to an AI provider in this build."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text("Conversation notes", style = MaterialTheme.typography.titleMedium)
        if (messages.isEmpty()) {
            Text(
                "Save questions, training reflections or topics to discuss. These notes remain local and are not sent to an AI service.",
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
            supportingText = { Text("${draft.length}/4,000 characters · stored on this device only") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        Button(
            onClick = {
                scope.launch {
                    runCatching {
                        repository.saveUserMessage(draft, System.currentTimeMillis())
                    }.onSuccess {
                        draft = ""
                        error = null
                        savedNotice = "Note saved on this device."
                    }.onFailure {
                        error = it.message ?: "Couldn't save this note."
                    }
                }
            },
            enabled = draft.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save note on this device") }
        savedNotice?.let {
            Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
        }
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}
