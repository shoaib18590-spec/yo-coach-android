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
import androidx.compose.ui.platform.LocalContext
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.domain.onboarding.OnboardingRules

@Composable
fun AiConnectionSetupScreen(
    automaticFallbackInitiallyEnabled: Boolean,
    onContinue: (automaticFallbackEnabled: Boolean) -> Unit
) {
    val appContext = LocalContext.current.applicationContext
    val externalAiAllowed = OnboardingRules.canUseExternalAi(ProfilePreferences.read(appContext, "age"))
    var automaticFallback by remember { mutableStateOf(automaticFallbackInitiallyEnabled && externalAiAllowed) }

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
                AiConnectionsPanel()

            }
        }

        if (externalAiAllowed) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Automatic provider fallback", style = MaterialTheme.typography.titleMedium)
                Text(
                    "When you have selected multiple compatible providers, Yo! Coach can try the next authorised provider if the current one reaches a usage or context limit, or is temporarily unavailable.",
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

        } else {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Age-appropriate AI access", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "For users aged 14–17, only compatible on-device AI is offered. External AI providers and automatic cloud-provider fallback remain disabled until age-appropriate consent, provider terms and safeguarding controls are in place.",
                        style = MaterialTheme.typography.bodyMedium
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
            onClick = { onContinue(automaticFallback && externalAiAllowed) },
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
