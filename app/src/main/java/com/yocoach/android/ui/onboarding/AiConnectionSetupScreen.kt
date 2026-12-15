package com.yocoach.android.ui.onboarding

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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AiConnectionSetupScreen(
    automaticFallbackInitiallyEnabled: Boolean,
    onContinue: (automaticFallbackEnabled: Boolean) -> Unit
) {
    var automaticFallback by remember { mutableStateOf(automaticFallbackInitiallyEnabled) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Let's set up your AI coach", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Choose how Yo! Coach should work with AI. You stay in control of which services can receive your coaching requests.",
            style = MaterialTheme.typography.bodyLarge
        )

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Connect compatible AI services", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Yo! Coach will list AI services only when an official, supported connection is available. You will be able to select more than one, authorise each connection and choose their priority.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Android does not provide a universal Health Connect-style permission for every installed AI app. Simply having Gemini, ChatGPT or another assistant installed does not let Yo! Coach use its subscription or private model. We will never pretend an unsupported app is connected.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "No compatible external AI connection is enabled in this version. You can finish setup now and connect supported services later as they become available.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Automatic backup between your AIs", style = MaterialTheme.typography.titleMedium)
                Text(
                    "When you have selected multiple compatible providers, Yo! Coach can move to the next one if the current provider reaches a usage limit or is temporarily unavailable.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("Automatically switch providers", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "On by default. Only your selected providers are eligible.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = automaticFallback,
                        onCheckedChange = { automaticFallback = it }
                    )
                }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Your privacy and costs", style = MaterialTheme.typography.titleMedium)
                Text(
                    "No AI receives your personal information until you connect it and grant the relevant sharing permissions. Yo! Coach will not trigger paid usage or charges without your explicit approval.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Your programmes, food diary, progress records and coaching history remain in Yo! Coach if you change or disconnect an AI provider.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Button(
            onClick = { onContinue(automaticFallback) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save and continue")
        }
        Text(
            "You can continue using Yo! Coach without connecting an AI service.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
