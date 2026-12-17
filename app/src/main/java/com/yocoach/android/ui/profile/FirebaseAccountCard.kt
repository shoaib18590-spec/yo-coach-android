package com.yocoach.android.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.yocoach.android.data.auth.FirebaseAccountRepository
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.domain.onboarding.OnboardingRules
import kotlinx.coroutines.launch

@Composable
fun FirebaseAccountCard() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val repository = remember { FirebaseAccountRepository() }
    var currentUser by remember { mutableStateOf(repository.currentUser) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val age = ProfilePreferences.read(appContext, "age")
    val minorSafeguardsRequired = OnboardingRules.requiresMinorSafeguards(age)

    DisposableEffect(repository) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        repository.addAuthStateListener(listener)
        onDispose { repository.removeAuthStateListener(listener) }
    }

    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Yo! Coach account", style = MaterialTheme.typography.titleLarge)

            if (minorSafeguardsRequired) {
                Text(
                    "Online account features are not available for ages 14–17 until the required age-appropriate privacy, consent and safeguarding controls are completed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                currentUser?.let { user ->
                    Text("Currently signed in as ${user.email ?: "Google account"}.")
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                busy = true
                                message = null
                                try {
                                    repository.signOut(context)
                                    message = "Signed out."
                                } catch (_: Exception) {
                                    message = "Sign-out could not be completed. Please try again."
                                } finally {
                                    busy = false
                                }
                            }
                        },
                        enabled = !busy
                    ) { Text("Sign out") }
                }
            } else if (currentUser == null) {
                Text(
                    "Sign in with Google when you want to connect an account. Your workout, nutrition and health records remain on this device; signing in does not enable cloud synchronisation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = {
                        scope.launch {
                            busy = true
                            message = null
                            try {
                                repository.signInWithGoogle(context)
                                message = "Google account connected. Your app records remain local until cloud sync is separately enabled."
                            } catch (failure: Exception) {
                                message = failure.message?.takeIf { it.isNotBlank() }
                                    ?: "Google sign-in could not be completed. Please try again."
                            } finally {
                                busy = false
                            }
                        }
                    },
                    enabled = !busy
                ) {
                    Text(if (busy) "Connecting…" else "Continue with Google")
                }
            } else {
                val user: FirebaseUser = currentUser!!
                Text("Signed in as ${user.email ?: "Google account"}.")
                Text(
                    "Your app records remain stored locally. Cloud synchronisation is not enabled yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                busy = true
                                message = null
                                try {
                                    repository.signOut(context)
                                    message = "Signed out."
                                } catch (_: Exception) {
                                    message = "Sign-out could not be completed. Please try again."
                                } finally {
                                    busy = false
                                }
                            }
                        },
                        enabled = !busy
                    ) { Text(if (busy) "Please wait…" else "Sign out") }
                }
            }

            message?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
