package com.yocoach.android.ui.profile

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yocoach.android.data.auth.GoogleSignInManager
import kotlinx.coroutines.launch

@Composable
fun GoogleAccountCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var account by remember { mutableStateOf(GoogleSignInManager.currentAccount(context)) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Google account", style = MaterialTheme.typography.titleLarge)
            if (account != null) {
                Text(
                    account?.displayName?.takeIf { it.isNotBlank() }
                        ?: account?.email
                        ?: "Signed in",
                    style = MaterialTheme.typography.titleMedium
                )
                account?.email?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                OutlinedButton(
                    onClick = {
                        busy = true
                        message = null
                        scope.launch {
                            runCatching { GoogleSignInManager.signOut(context) }
                                .onSuccess {
                                    account = null
                                    message = "Signed out. Your locally stored training and nutrition records remain on this device."
                                }
                                .onFailure {
                                    message = it.message ?: "Google Sign-Out could not be completed."
                                }
                            busy = false
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Sign out") }
                OutlinedButton(
                    onClick = { confirmDelete = true; message = null },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Delete Yo! Coach account", color = MaterialTheme.colorScheme.error) }
                Text(
                    "Account deletion permanently removes the Firebase sign-in account after fresh Google reauthentication. It does not delete your Google Account or local Yo! Coach records. No fitness or nutrition records are currently synchronised to Firestore.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    "Sign in to connect your Google account. Core workout, nutrition and progress records remain stored locally.",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (!GoogleSignInManager.isConfigured(context)) {
                    Text(
                        "Google Sign-In is implemented but needs Firebase project configuration and a Google Web client ID before it can connect.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        val activity = context.findActivity()
                        if (activity == null) {
                            message = "Open Yo! Coach from its normal app screen to sign in."
                        } else {
                            busy = true
                            message = null
                            scope.launch {
                                runCatching { GoogleSignInManager.signIn(activity) }
                                    .onSuccess {
                                        account = it
                                        message = "Google account connected."
                                    }
                                    .onFailure {
                                        message = it.message ?: "Google Sign-In could not be completed."
                                    }
                                busy = false
                            }
                        }
                    },
                    enabled = !busy && GoogleSignInManager.isConfigured(context),
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (busy) "Connecting…" else "Continue with Google") }
            }
            message?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (
                        message?.contains("could not", ignoreCase = true) == true ||
                        message?.contains("not configured", ignoreCase = true) == true ||
                        message?.contains("needs an", ignoreCase = true) == true ||
                        message?.contains("could not", ignoreCase = true) == true ||
                        message?.contains("select the same", ignoreCase = true) == true ||
                        message?.contains("required", ignoreCase = true) == true
                    ) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }
            Text(
                "Google authentication does not enable cloud backup or send health and nutrition history to Google. Those remain separate, user-controlled features.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { if (!busy) confirmDelete = false },
            title = { Text("Delete your Yo! Coach account?") },
            text = {
                Text(
                    "This permanently deletes the Firebase authentication account used to sign in to Yo! Coach. You will be asked to select and reauthenticate the same Google account. Your local workouts, nutrition, progress, photos and Coach history will remain on this device. To erase those too, use Profile → Delete all local data. This does not delete your Google Account."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !busy,
                    onClick = {
                        confirmDelete = false
                        val activity = context.findActivity()
                        if (activity == null) {
                            message = "Open Yo! Coach from its normal app screen to delete the account."
                        } else {
                            busy = true
                            message = null
                            scope.launch {
                                runCatching { GoogleSignInManager.deleteAccount(activity) }
                                    .onSuccess {
                                        account = null
                                        message = "Your Yo! Coach Firebase account has been deleted. Local app data remains on this device."
                                    }
                                    .onFailure {
                                        message = it.message ?: "Account deletion could not be completed. Your account has not been confirmed as deleted."
                                    }
                                busy = false
                            }
                        }
                    }
                ) { Text(if (busy) "Deleting…" else "Continue to Google reauthentication", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(enabled = !busy, onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
