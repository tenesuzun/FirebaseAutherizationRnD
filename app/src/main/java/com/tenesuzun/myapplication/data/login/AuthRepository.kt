package com.tenesuzun.myapplication.data.login

import android.app.Activity
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.gms.tasks.Task
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import com.tenesuzun.myapplication.R

class AuthRepository(
    private val auth: FirebaseAuth,
) {
    /**
     * KURAL: Eğer kullanıcı zaten login ise -> Google credential'ı aynı kullanıcıya LINK et.
     * Böylece duplicate (ayrı UID) oluşmaz.
     */
    suspend fun signInWithGoogle(activity: Activity): Result<Unit> = runCatching {
        val credentialManager = CredentialManager.create(activity)

        val googleIdOption = GetGoogleIdOption.Builder()
            .setServerClientId(activity.getString(R.string.default_web_client_id))
            .setFilterByAuthorizedAccounts(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val result = credentialManager.getCredential(activity, request)
        val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
        val idToken = googleIdTokenCredential.idToken

        val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)

        val current = auth.currentUser
        if (current == null) {
            // ilk login / normal giriş
            auth.signInWithCredential(firebaseCredential).await()
        } else {
            // zaten loginli -> link (duplicate önleme)
            val alreadyLinked = current.providerData.any { it.providerId == "google.com" }
            if (!alreadyLinked) {
                current.linkWithCredential(firebaseCredential).await()
            }
        }
    }

    suspend fun signInWithEmail(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    suspend fun signUpWithEmail(email: String, password: String): Result<Unit> = runCatching {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    fun currentUser(): FirebaseUser? = auth.currentUser

    suspend fun signOut(activity: Activity): Result<Unit> = runCatching {
        auth.signOut()
        val credentialManager = CredentialManager.create(activity)
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
    }
}

private suspend fun <T> Task<T>.await(): T =
    suspendCancellableCoroutine { cont ->
        addOnSuccessListener { cont.resume(it) }
        addOnFailureListener { cont.resumeWithException(it) }
        addOnCanceledListener { cont.cancel() }
    }