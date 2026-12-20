package com.yocoach.android.ui.features

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private data class HelpArticle(val category: String, val question: String, val answer: String)

@Composable
fun HelpAndSupportScreen() {
    val articles = listOf(
        HelpArticle("Getting started", "How do I update my personal details?",
            "Open Profile and use the available profile controls. Your saved preferences are kept on this device."),
        HelpArticle("Training", "How do I record a workout set?",
            "Open Train, start or resume a workout, enter the set details and save the set. A set is complete only after it has been saved."),
        HelpArticle("Training", "Where can I find previous workouts?",
            "Open the workout history destination from the Train area to browse saved sessions and inspect their recorded exercises and sets."),
        HelpArticle("Nutrition", "How do I correct a food diary entry?",
            "Open Nutrition and locate the saved diary entry. Use the entry's available edit controls; check the serving size as well as the nutrition values."),
        HelpArticle("Health Connect", "Why are my steps not appearing?",
            "Step data is available only after Health Connect is installed, permission is granted and supported step records are available. Open Profile settings to review the connection and permissions."),
        HelpArticle("Privacy and AI", "Does the coach automatically change my programme?",
            "No. Programme changes must be presented for your review. You remain in control and must approve a proposed adjustment before it is applied."),
        HelpArticle("Privacy and AI", "Can paid AI use my information automatically?",
            "Paid AI is off by default. External processing requires the relevant explicit consent and data-sharing permissions. Local app features remain available where supported."),
        HelpArticle("Backup and data", "Does Yo! Coach automatically back up my data to the cloud?",
            "The app is designed around local-first storage. Do not assume that your records are backed up remotely. Use the available export controls to create a copy you manage."),
        HelpArticle("Backup and data", "How can I export my records?",
            "Adult profiles can create a manual ZIP backup from Profile > Your data and privacy. The archive is not encrypted, so keep it private. Restore is disabled for everyone, and export is unavailable in under-18 mode.")
    )
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("All") }
    var expandedQuestion by rememberSaveable { mutableStateOf<String?>(null) }
    val categories = listOf("All") + articles.map { it.category }.distinct()
    val visible = articles.filter { article ->
        (category == "All" || article.category == category) &&
            (query.isBlank() || article.question.contains(query, true) ||
                article.answer.contains(query, true) || article.category.contains(query, true))
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("YO! COACH", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Help & support", style = MaterialTheme.typography.headlineMedium)
        Text("Find practical answers about using the app and managing your data.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search help") },
            singleLine = true
        )
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            categories.forEach { item ->
                TextButton(onClick = { category = item }) {
                    Text(if (category == item) "• $item" else item,
                        color = if (category == item) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Text("${visible.size} help topics", style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (visible.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("No matching topics", style = MaterialTheme.typography.titleMedium)
                    Text("Try another search phrase or choose All categories.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick = { query = ""; category = "All" }) { Text("Clear search") }
                }
            }
        } else {
            visible.forEach { article ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(article.category.uppercase(), style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary)
                        Text(article.question, style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = {
                            expandedQuestion = if (expandedQuestion == article.question) null else article.question
                        }) { Text(if (expandedQuestion == article.question) "Hide answer" else "Read answer") }
                        if (expandedQuestion == article.question) {
                            Text(article.answer, style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
