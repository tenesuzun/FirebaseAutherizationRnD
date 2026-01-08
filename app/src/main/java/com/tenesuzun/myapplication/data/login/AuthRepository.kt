package com.tenesuzun.myapplication.data.login

import android.app.Activity
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.tenesuzun.myapplication.R
import kotlinx.coroutines.tasks.await
import com.facebook.FacebookSdk;
import com.facebook.appevents.AppEventsLogger;
import com.google.firebase.auth.FacebookAuthProvider


class AuthRepository(
    private val auth: FirebaseAuth,
) {
    fun currentUser(): FirebaseUser? = auth.currentUser

    /**
     * KURAL: Eğer kullanıcı zaten login ise -> Google credential'ı aynı kullanıcıya LINK et.
     * Böylece duplicate (ayrı UID) oluşmaz.
     */
    suspend fun signInWithGoogle(activity: Activity): Result<Unit> = runCatching {
        val credentialManager = CredentialManager.create(activity)

        val googleIdOption = GetGoogleIdOption.Builder()
            .setServerClientId(activity.getString(R.string.default_web_client_id))
            .setFilterByAuthorizedAccounts(false)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .setPreferImmediatelyAvailableCredentials(false)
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
            if (!alreadyLinked) current.linkWithCredential(firebaseCredential).await()
        }
    }

    suspend fun signInWithFacebook(accessToken: String): Result<Unit> = runCatching {
        val credential = FacebookAuthProvider.getCredential(accessToken)

        val current = auth.currentUser
        if (current == null) {
            auth.signInWithCredential(credential).await()
        } else {
            val alreadyLinked = current.providerData.any { it.providerId == "facebook.com" }
            if (!alreadyLinked) current.linkWithCredential(credential).await()
        }
    }

    suspend fun signInWithEmail(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    suspend fun signUpWithEmail(email: String, password: String): Result<Unit> = runCatching {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    suspend fun signOut(activity: Activity): Result<Unit> = runCatching {
        auth.signOut()
        FacebookLoginHelper.logoutFacebook() // facebook oturumu da temizlenmiş olacak
        val credentialManager = CredentialManager.create(activity)
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
    }
}