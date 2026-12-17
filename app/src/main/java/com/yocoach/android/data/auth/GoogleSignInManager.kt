package com.yocoach.android.data.auth

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.yocoach.android.BuildConfig
import kotlinx.coroutines.tasks.await

/** Firebase Google authentication using Credential Manager. No client secret is stored in the app. */
object GoogleSignInManager {
    data class Account(val displayName: String?, val email: String?)

    fun isConfigured(): Boolean =
        BuildConfig.FIREBASE_API_KEY.isNotBlank() &&
            BuildConfig.FIREBASE_APP_ID.isNotBlank() &&
            BuildConfig.FIREBASE_PROJECT_ID.isNotBlank() &&
            BuildConfig.GOOGLE_WEB_CLIENT_ID.isNotBlank()

    private fun auth(context: Context): FirebaseAuth? {
        if (!isConfigured()) return null
        return runCatching {
            val appContext = context.applicationContext
            val app = FirebaseApp.getApps(appContext).firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
                ?: FirebaseApp.initializeApp(
                    appContext,
                    FirebaseOptions.Builder()
                        .setApiKey(BuildConfig.FIREBASE_API_KEY)
                        .setApplicationId(BuildConfig.FIREBASE_APP_ID)
                        .setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
                        .build()
                )
            FirebaseAuth.getInstance(app)
        }.getOrNull()
    }

    fun currentAccount(context: Context): Account? =
        auth(context)?.currentUser?.let { Account(it.displayName, it.email) }

    suspend fun signIn(activity: Activity): Account {
        val firebaseAuth = auth(activity)
            ?: throw IllegalStateException(
                "Google Sign-In is not configured. Add the Firebase API key, Firebase app ID, Firebase project ID and Google Web client ID to the protected build environment."
            )
        val googleOption = GetGoogleIdOption.Builder()
            .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
            .setFilterByAuthorizedAccounts(false)
            .setAutoSelectEnabled(false)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()
        val response = CredentialManager.create(activity).getCredential(activity, request)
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

    fun signOut(context: Context) {
        auth(context)?.signOut()
    }
}
