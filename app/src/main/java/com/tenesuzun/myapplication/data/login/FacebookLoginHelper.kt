package com.tenesuzun.myapplication.data.login

import android.app.Activity
import android.content.Intent
import android.util.Log
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult

object FacebookLoginHelper {

    private val callbackManager: CallbackManager = CallbackManager.Factory.create()
    fun getCallbackManager(): CallbackManager = callbackManager

    private var isRegistered = false

    private var onToken: ((String) -> Unit)? = null
    private var onCancel: (() -> Unit)? = null
    private var onError: ((Exception) -> Unit)? = null

    private fun ensureRegistered() {
        if (isRegistered) return
        isRegistered = true

        LoginManager.Companion.getInstance().registerCallback(
            callbackManager,
            object : FacebookCallback<LoginResult> {
                override fun onSuccess(result: LoginResult) {
                    Log.d("FB", "Login SUCCESS token=${result.accessToken.token.take(10)}...")

                    val token = result.accessToken?.token
                    if (token != null) onToken?.invoke(token)
                    clearCallbacks()
                }

                override fun onCancel() {
                    Log.d("FB", "Login CANCEL")

                    onCancel?.invoke()
                    clearCallbacks()
                }

                override fun onError(error: FacebookException) {
                    Log.e("FB", "Login ERROR", error)

                    onError?.invoke(error)
                    clearCallbacks()
                }
            }
        )
    }

    fun startLogin(
        activity: Activity,
        onToken: (String) -> Unit,
        onCancel: () -> Unit,
        onError: (Exception) -> Unit,
    ) {
        ensureRegistered()
        this.onToken = onToken
        this.onCancel = onCancel
        this.onError = onError

        // Firebase dokümanı ile uyumlu temel permission’lar
        LoginManager.Companion.getInstance()
            .logInWithReadPermissions(activity, listOf("email", "public_profile"))
    }

    fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        return callbackManager.onActivityResult(requestCode, resultCode, data)
    }

    fun logoutFacebook() {
        LoginManager.Companion.getInstance().logOut()
    }

    private fun clearCallbacks() {
        onToken = null
        onCancel = null
        onError = null
    }
}