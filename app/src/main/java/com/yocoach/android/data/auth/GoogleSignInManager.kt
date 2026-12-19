package com.yocoach.android.data.auth

import android.app.Activity
import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.yocoach.android.BuildConfig
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.domain.eligibility.AgeEligibility
import com.yocoach.android.domain.auth.AccountLifecycleRules
import kotlinx.coroutines.tasks.await

/** Firebase Google authentication using Credential Manager. No client secret is stored in the app. */
object GoogleSignInManager {
    data class Account(val displayName: String?, val email: String?)

    fun isConfigured(context: Context): Boolean =
        auth(context) != null && webClientId(context).isNotBlank()

    private fun webClientId(context: Context): String {
        BuildConfig.GOOGLE_WEB_CLIENT_ID.takeIf { it.isNotBlank() && !it.contains("\${escaped}") }?.let { return it }
        return runCatching {
            val resourceId = context.resources.getIdentifier(
                "default_web_client_id", "string", context.packageName
            )
            if (resourceId == 0) "" else context.getString(resourceId).trim()
        }.getOrDefault("")
    }

    private fun auth(context: Context): FirebaseAuth? = runCatching {
        val appContext = context.applicationContext
        val app = FirebaseApp.getApps(appContext).firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
            ?: FirebaseApp.initializeApp(appContext)
            ?: if (
                listOf(BuildConfig.FIREBASE_API_KEY, BuildConfig.FIREBASE_APP_ID, BuildConfig.FIREBASE_PROJECT_ID)
                    .all { it.isNotBlank() && !it.contains("\${escaped}") }
            ) {
                FirebaseApp.initializeApp(
                    appContext,
                    FirebaseOptions.Builder()
                        .setApiKey(BuildConfig.FIREBASE_API_KEY)
                        .setApplicationId(BuildConfig.FIREBASE_APP_ID)
                        .setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
                        .build()
                )
            } else null
        app?.let { FirebaseAuth.getInstance(it) }
    }.getOrNull()

    fun currentAccount(context: Context): Account? =
        auth(context)?.currentUser?.let { Account(it.displayName, it.email) }

    suspend fun signIn(activity: Activity): Account {
        val age = ProfilePreferences.read(activity, "age")
        check(AccountLifecycleRules.canManageGoogleAccount(age, ProfilePreferences.readFlag(activity, "onboarding_completed"))) {
            "Google Sign-In is available only for eligible adult profiles."
        }
        val firebaseAuth = auth(activity)
            ?: throw IllegalStateException(
                "Firebase is not configured. Add the matching google-services.json or the Firebase build values."
            )
        val webClientId = webClientId(activity).takeIf { it.isNotBlank() }
            ?: throw IllegalStateException(
                "Google Sign-In needs an OAuth Web client ID. Enable Google as a Firebase sign-in provider and add its Web client ID."
            )
        val googleOption = GetGoogleIdOption.Builder()
            .setServerClientId(webClientId)
            .setFilterByAuthorizedAccounts(false)
            .setAutoSelectEnabled(false)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()
        val response = try {
            CredentialManager.create(activity).getCredential(activity, request)
        } catch (exception: NoCredentialException) {
            throw IllegalStateException(
                "No eligible Google account is available on this device. Add a Google account or choose another sign-in method.",
                exception
            )
        }
        val credential = response.credential
        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            throw IllegalStateException("Google did not return a supported sign-in credential.")
        }
        val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
        val firebaseCredential = GoogleAuthProvider.getCredential(googleCredential.idToken, null)
        val result = firebaseAuth.signInWithCredential(firebaseCredential).await()
        val user = result.user ?: throw IllegalStateException("Firebase did not return an authenticated account.")
        return Account(user.displayName, user.email)
    }

    /**
     * Permanently deletes the signed-in Yo! Coach Firebase Authentication account.
     * Google requires a recent sign-in, so the user must complete a fresh Google
     * credential flow and reauthenticate the exact account before deletion.
     *
     * This does not delete the user's Google Account or local Yo! Coach records.
     * The app currently has no Firestore personal-record sync/repository.
     */
    suspend fun deleteAccount(activity: Activity) {
        val age = ProfilePreferences.read(activity, "age")
        check(AgeEligibility.isAdult(age) && ProfilePreferences.readFlag(activity, "onboarding_completed")) {
            "Google account deletion is available only for eligible adult profiles."
        }
        val firebaseAuth = auth(activity)
            ?: throw IllegalStateException("Firebase is not configured. The account cannot be managed from this installation.")
        val user = firebaseAuth.currentUser
            ?: throw IllegalStateException("There is no signed-in Yo! Coach Google account to delete.")
        val email = user.email?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("The signed-in account has no email address for secure reauthentication.")
        val clientId = webClientId(activity).takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Google Sign-In needs its OAuth Web client ID before account deletion can continue.")

        val option = GetGoogleIdOption.Builder()
            .setServerClientId(clientId)
            .setFilterByAuthorizedAccounts(false)
            .setAutoSelectEnabled(false)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()
        val response = try {
            CredentialManager.create(activity).getCredential(activity, request)
        } catch (exception: NoCredentialException) {
            throw IllegalStateException(
                "A Google account is required to confirm deletion. Add or select the account used by Yo! Coach and try again.",
                exception
            )
        }
        val credential = response.credential
        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            throw IllegalStateException("Google did not return a supported reauthentication credential.")
        }
        val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
        require(AccountLifecycleRules.isSameGoogleAccount(email, googleCredential.id)) {
            "Select the same Google account currently connected to Yo! Coach ($email) to confirm deletion."
        }
        val firebaseCredential = GoogleAuthProvider.getCredential(googleCredential.idToken, null)
        user.reauthenticate(firebaseCredential).await()
        user.delete().await()
        firebaseAuth.signOut()
        clearCredentialState(activity)
    }

    /** Clears only the Firebase session without initialising Firebase or suspending. */
    fun signOutFirebaseSession(context: Context) {
        val app = FirebaseApp.getApps(context.applicationContext)
            .firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
        app?.let { FirebaseAuth.getInstance(it).signOut() }
    }

    suspend fun signOut(context: Context) {
        signOutFirebaseSession(context)
        clearCredentialState(context)
    }

    private suspend fun clearCredentialState(context: Context) {
        runCatching {
            CredentialManager.create(context)
                .clearCredentialState(ClearCredentialStateRequest())
        }
    }
}
