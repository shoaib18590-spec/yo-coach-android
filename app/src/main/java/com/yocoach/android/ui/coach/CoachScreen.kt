package com.yocoach.android.ui.coach

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import kotlinx.coroutines.launch

@Composable
fun CoachScreen() {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val repository = remember { CoachConversationRepository(database.coachMessageDao()) }
    val messages by repository.observeConversation().collectAsState(initial = emptyList())
    var draft by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Your coach", style = MaterialTheme.typography.headlineMedium)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("AI connection not active yet", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Your coach conversation is being prepared. Notes you save here stay on this device. Nothing is sent to an AI provider until a secure connection and your explicit data-sharing approval are in place.",
                    style = MaterialTheme.typography.bodySmall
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
            Text("Save a question or note you'd like to discuss with your coach later.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { message ->
                    CoachNoteBubble(message)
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
