package com.yocoach.android.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.yocoach.android.BuildConfig

@Composable
fun PrivacyPolicyCard() {
    val uriHandler = LocalUriHandler.current
    val policyUrl = BuildConfig.PRIVACY_POLICY_URL.trim()
    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Privacy policy", style = MaterialTheme.typography.titleLarge)
            Text(
                if (policyUrl.isBlank()) {
                    "The public privacy notice is being prepared. It must be published and configured before release."
                } else {
                    "Read how Yo! Coach stores local records and uses Health Connect. External AI is disabled by default; any future owner-approved adult-only build would require separate consent for selected context categories."
                },
                style = MaterialTheme.typography.bodyMedium
            )
            Button(
                onClick = { if (policyUrl.isNotBlank()) uriHandler.openUri(policyUrl) },
                enabled = policyUrl.startsWith("https://"),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Read privacy policy") }
        }
    }
}
