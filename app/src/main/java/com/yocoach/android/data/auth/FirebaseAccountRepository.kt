package com.yocoach.android.data.auth

import android.content.Context
import android.annotation.SuppressLint
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

/**
 * Firebase account sign-in using Android Credential Manager.
 *
 * This class authenticates the user only. It deliberately does not upload profile,
 * health, nutrition or workout records. Cloud synchronisation requires a separate
 * explicit consent flow and data-protection review.
 */
class FirebaseAccountRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    val currentUser: FirebaseUser?
        get() = auth.currentUser

    fun addAuthStateListener(listener: FirebaseAuth.AuthStateListener) {
        auth.addAuthStateListener(listener)
    }

    fun removeAuthStateListener(listener: FirebaseAuth.AuthStateListener) {
        auth.removeAuthStateListener(listener)
    }

    @SuppressLint("CredentialManagerSignInWithGoogle")
    suspend fun signInWithGoogle(activityContext: Context): FirebaseUser {
        val webClientId = readWebClientId(activityContext)
        val credentialManager = CredentialManager.create(activityContext)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(false)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val result = try {
            credentialManager.getCredential(activityContext, request)
        } catch (noCredential: NoCredentialException) {
            throw IllegalStateException(
                "No Google account is available. Add a Google account to this device and try again.",
                noCredential
            )
        }
        val credential = result.credential
        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            throw IllegalStateException("Google did not return a supported sign-in credential.")
        }

        val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
        val firebaseCredential = GoogleAuthProvider.getCredential(googleCredential.idToken, null)
        return auth.signInWithCredential(firebaseCredential).await().user
            ?: throw IllegalStateException("Firebase completed sign-in without returning an account.")
    }

    suspend fun signOut(activityContext: Context) {
        auth.signOut()
        runCatching {
            CredentialManager.create(activityContext)
                .clearCredentialState(ClearCredentialStateRequest())
        }
    }

    @SuppressLint("DiscouragedApi")
    private fun readWebClientId(context: Context): String {
        val resourceId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        require(resourceId != 0) {
            "Google sign-in setup is not finished. The Firebase app configuration must be refreshed after adding the Android signing SHA-1 fingerprint."
        }
        return context.getString(resourceId).takeIf(String::isNotBlank)
            ?: throw IllegalStateException("Firebase did not provide a Google web client ID.")
    }
}
