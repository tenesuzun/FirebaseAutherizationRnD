package com.tenesuzun.myapplication.ui.screen.login

data class LoginUIState(
    val loading: Boolean = false,
    val error: String? = null,
    val isLoggedIn: Boolean = false,

    // Debug/teyit alanları
    val lastProvider: String? = null,       // "google" / "email" / "phone" vs.
    val lastStatus: String? = null,         // "SUCCESS" / "FAIL"
    val message: String? = null,            // okunaklı mesaj
    val uid: String? = null,
    val email: String? = null,
    val displayName: String? = null,
    val photoUrl: String? = null,
    val providers: List<String> = emptyList(),
    val isAnonymous: Boolean = false,
)
