package com.tenesuzun.myapplication.ui.screen.login

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.tenesuzun.myapplication.data.login.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import com.facebook.FacebookSdk;
import com.facebook.appevents.AppEventsLogger;



class LoginViewModel(
    private val repo: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUIState())
    val uiState = _uiState.asStateFlow()

    init {
        val u = repo.currentUser()
        _uiState.update { s ->
            if (u == null) s else s.copy(
                isLoggedIn = true,
                lastProvider = "auto_session",
                lastStatus = "SUCCESS",
                message = "Oturum bulundu (auto login)",
                uid = u.uid,
                email = u.email,
                displayName = u.displayName,
                photoUrl = u.photoUrl?.toString(),
                providers = u.providerData.mapNotNull { it.providerId }.distinct(),
                isAnonymous = u.isAnonymous
            )
        }
    }


    fun onGoogleClick(activity: Activity) = viewModelScope.launch {
        _uiState.update {
            it.copy(
                loading = true,
                error = null,
                lastProvider = "google",
                lastStatus = null,
                message = "Google login başlatıldı..."
            )
        }

        repo.signInWithGoogle(activity)
            .onSuccess {
                val u = repo.currentUser()
                _uiState.update { s ->
                    s.copy(
                        loading = false,
                        isLoggedIn = (u != null),
                        lastStatus = "SUCCESS",
                        message = if (u != null) "Google ile giriş OK ✅ (Firebase user bulundu)" else "Giriş OK ama user null?",
                        uid = u?.uid,
                        email = u?.email,
                        displayName = u?.displayName,
                        photoUrl = u?.photoUrl?.toString(),
                        providers = u?.providerData?.mapNotNull { it.providerId }?.distinct().orEmpty(),
                        isAnonymous = u?.isAnonymous ?: false
                    )
                }
            }
            .onFailure { e ->
                val msg = when (e) {
                    is FirebaseAuthUserCollisionException ->
                        "Bu Google hesabı başka bir Firebase hesabına bağlı (collision). Önce o hesapla giriş yapıp Google’u LINK etmelisin."
                    else -> e.message ?: "Bilinmeyen hata"
                }
                _uiState.update { s ->
                    s.copy(
                        loading = false,
                        isLoggedIn = repo.currentUser() != null,
                        lastStatus = "FAIL",
                        error = msg,
                        message = "Google login FAIL ❌"
                    )
                }
            }
    }

    fun onFacebookAccessToken(accessToken: String) = viewModelScope.launch {
        _uiState.update {
            it.copy(
                loading = true,
                error = null,
                lastProvider = "facebook",
                lastStatus = null,
                message = "Facebook login devam ediyor..."
            )
        }

        repo.signInWithFacebook(accessToken)
            .onSuccess {
                val u = repo.currentUser()
                _uiState.update { s ->
                    s.copy(
                        loading = false,
                        isLoggedIn = (u != null),
                        lastStatus = "SUCCESS",
                        message = if (u != null) "Facebook ile giriş başarılı" else "Giriş başarılı ama user null?",
                        uid = u?.uid,
                        email = u?.email,
                        displayName = u?.displayName,
                        photoUrl = u?.photoUrl?.toString(),
                        providers = u?.providerData?.mapNotNull { it.providerId }?.distinct().orEmpty(),
                        isAnonymous = u?.isAnonymous ?: false
                    )
                }
            }
            .onFailure { e ->
                _uiState.update { s ->
                    s.copy(
                        loading = false,
                        lastStatus = "FAIL",
                        error = e.message,
                        message = "Facebook login başarısız"
                    )
                }
            }
    }

    fun onFacebookCanceled() {
        _uiState.update {
            it.copy(
                loading = false,
                lastProvider = "facebook",
                lastStatus = "CANCEL",
                message = "Facebook login iptal edildi"
            )
        }
    }

    fun onFacebookError(msg: String) {
        _uiState.update {
            it.copy(
                loading = false,
                lastProvider = "facebook",
                lastStatus = "FAIL",
                error = msg,
                message = "Facebook login başarısız"
            )
        }
    }


    fun onEmailLoginClick(email: String, password: String) = viewModelScope.launch {
        _uiState.update {
            it.copy(
                loading = true,
                error = null,
                lastProvider = "email",
                lastStatus = null,
                message = "Email login başlatıldı..."
            )
        }

        repo.signInWithEmail(email, password)
            .onSuccess {
                val u = repo.currentUser()
                _uiState.update { s ->
                    s.copy(
                        loading = false,
                        isLoggedIn = (u != null),
                        lastStatus = "SUCCESS",
                        message = if (u != null) "Email ile giriş OK ✅" else "Giriş OK ama user null?",
                        uid = u?.uid,
                        email = u?.email,
                        displayName = u?.displayName,
                        photoUrl = u?.photoUrl?.toString(),
                        providers = u?.providerData?.mapNotNull { it.providerId }?.distinct().orEmpty(),
                        isAnonymous = u?.isAnonymous ?: false
                    )
                }
            }
            .onFailure { e ->
                _uiState.update { s ->
                    s.copy(
                        loading = false,
                        lastStatus = "FAIL",
                        error = e.message,
                        message = "Email login FAIL ❌"
                    )
                }
            }
    }

    fun signOut(activity: Activity) = viewModelScope.launch {
        _uiState.update { it.copy(loading = true, error = null, lastProvider = "signOut", message = "Logout...") }
        repo.signOut(activity)
            .onSuccess {
                _uiState.update { LoginUIState(lastProvider = "signOut", lastStatus = "SUCCESS", message = "Logout OK ✅") }
            }
            .onFailure { e ->
                _uiState.update { it.copy(loading = false, lastStatus = "FAIL", error = e.message, message = "Logout FAIL ❌") }
            }
    }

    fun signOutWithoutActivity() {
        // Firebase signOut
        com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
        _uiState.value = LoginUIState(lastProvider = "signOut", lastStatus = "SUCCESS", message = "Logout OK ✅")
    }

    fun refreshUser() = viewModelScope.launch {
        val u = repo.currentUser()
        if (u == null) {
            _uiState.update { it.copy(isLoggedIn = false, message = "User null") }
            return@launch
        }

        _uiState.update { it.copy(loading = true, message = "Reload...") }

        runCatching { u.reload().await() }
            .onSuccess {
                val updated = repo.currentUser()
                _uiState.update { s ->
                    s.copy(
                        loading = false,
                        lastStatus = "SUCCESS",
                        message = "Reload OK ✅",
                        uid = updated?.uid,
                        email = updated?.email,
                        displayName = updated?.displayName,
                        photoUrl = updated?.photoUrl?.toString(),
                        providers = updated?.providerData?.mapNotNull { it.providerId }?.distinct().orEmpty(),
                        isAnonymous = updated?.isAnonymous ?: false,
                        isLoggedIn = updated != null
                    )
                }
            }
            .onFailure { e ->
                _uiState.update { s ->
                    s.copy(loading = false, lastStatus = "FAIL", error = e.message, message = "Reload FAIL ❌")
                }
            }
    }

    fun setMessage(msg: String) {
        _uiState.update { it.copy(message = msg, error = null) }
    }
}