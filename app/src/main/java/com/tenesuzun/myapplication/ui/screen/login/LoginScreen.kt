@file:OptIn(ExperimentalMaterial3Api::class)

package com.tenesuzun.myapplication.ui.screen.login

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginResult
import com.facebook.login.widget.LoginButton
import com.tenesuzun.myapplication.R
import com.tenesuzun.myapplication.domain.findActivity
import com.tenesuzun.myapplication.data.login.FacebookLoginHelper

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit,
) {
    val bgTop = Color(0xFFF3DFC6)     // warm beige
    val bgBottom = Color(0xFFD8CFF7)  // light purple

    // Facebook için
    val callbackManager = remember { CallbackManager.Factory.create() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(bgTop, bgBottom)
                )
            )
            .statusBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        LoginCard(viewModel = viewModel, onLoginSuccess = onLoginSuccess, callbackManager = callbackManager)
    }
}

@Composable
private fun LoginCard(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit,
    callbackManager: CallbackManager = remember { CallbackManager.Factory.create() }
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var rememberMe by rememberSaveable { mutableStateOf(false) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    val cardShape = RoundedCornerShape(24.dp)
    val fieldShape = RoundedCornerShape(16.dp)

    // theme ile daha uyumlu border/outline
    val cardBorder = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val fieldBorder = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)

    // Activity viewmodel'da field olarak tutulmayacak. Google signin Api'si activity değil context alırsa activity yok diye hata verebilir.
    /**
     * Google login / Credential Manager gibi akışlar:
     *
     * UI gösterir (hesap seçici, consent vs.)
     *
     * Activity lifecycle’ına ve window token’a ihtiyaç duyar
     *
     * Bu yüzden çoğu API Activity ister. Context verirsen:
     *
     * ya zaten compile etmez
     *
     * ya da runtime’da “no Activity found / needs Activity context” gibi patlar.
     *
     * Kural: UI/permission/credential/intent sonucu dönen akışlar → Activity (veya en azından UI Context) ister.
     */
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn) onLoginSuccess()
    }

    if (state.loading) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
    }
    state.message?.let {
        Text(it, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(6.dp))
    }
    state.error?.let {
        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(6.dp))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .border(1.dp, cardBorder, cardShape),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color(0xCCFFFFFF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top "logo" placeholder
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF5B7CFF)),
                contentAlignment = Alignment.Center
            ) {
                Text("★", color = Color.White, style = MaterialTheme.typography.titleLarge)
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Login",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Enter your email and password to log in",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(22.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                shape = fieldShape,
                singleLine = true,
                leadingIcon = { Icon(Icons.Outlined.MailOutline, contentDescription = null) },
                placeholder = { Text("Email") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = fieldBorder,
                    unfocusedBorderColor = fieldBorder,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                shape = fieldShape,
                singleLine = true,
                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            painter = if (passwordVisible)
                                painterResource(R.drawable.ic_visibility_on)
                            else
                                painterResource(R.drawable.ic_visibility_off),
                            contentDescription = null
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                placeholder = { Text("Password") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = fieldBorder,
                    unfocusedBorderColor = fieldBorder,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Checkbox(
                        checked = rememberMe,
                        onCheckedChange = { rememberMe = it }
                    )
                    Text(
                        text = "Remember me",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                TextButton(onClick = { /* no-op */ }) {
                    Text(
                        text = "Forgot Password ?",
                        color = Color(0xFF2F6BFF),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = { viewModel.onEmailLoginClick(email, password) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2F6BFF))
            ) {
                Text(
                    text = "Log In",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                Text(
                    text = "  Or login with  ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SocialOutlinedButton(
                    text = "Google",
                    modifier = Modifier.weight(1f),
                    onClick = { activity?.let { viewModel.onGoogleClick(activity = activity) } }
                )
//                FacebookLoginButtonWrapper(
//                    modifier = Modifier.weight(1f),
//                    callbackManager = callbackManager,
//                    onLoginSuccess = { loginResult ->
//                        viewModel.onFacebookLoginSuccess(loginResult)
//                    },
//                    onLoginError = { error ->
//                        viewModel.onFacebookLoginError(error)
//                    },
//                    onLoginCancel = {
//                        viewModel.onFacebookLoginCancel()
//                    }
//                )
                SocialOutlinedButton(
                    text = "Facebook",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val a = activity ?: return@SocialOutlinedButton
                        viewModel.setMessage("Facebook Login Başlatıldı")

                        FacebookLoginHelper.startLogin(
                            activity = a,
                            onToken = { token -> viewModel.onFacebookAccessToken(token) },
                            onCancel = { viewModel.onFacebookCanceled() },
                            onError = { e -> viewModel.onFacebookError(e.message ?: "Facebook error") }
                        )
                    }
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Don’t have an account? ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = { /* no-op */ }, contentPadding = PaddingValues(0.dp)) {
                    Text(
                        text = "Sign Up",
                        color = Color(0xFF2F6BFF),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }
    }
}

@Composable
private fun SocialOutlinedButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
        border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(width = 1.dp),
        contentPadding = PaddingValues(horizontal = 12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun FacebookLoginButtonWrapper(
    modifier: Modifier = Modifier,
    callbackManager: CallbackManager,
    onLoginSuccess: (LoginResult) -> Unit,
    onLoginError: (FacebookException) -> Unit,
    onLoginCancel: () -> Unit
) {
    AndroidView(
        modifier = modifier.height(54.dp),
        factory = { context ->
            LoginButton(context).apply {
                // Set permissions
                setPermissions("email", "public_profile")

                // Register callback
                registerCallback(callbackManager, object : FacebookCallback<LoginResult> {
                    override fun onSuccess(result: LoginResult) {
                        onLoginSuccess(result)
                    }

                    override fun onCancel() {
                        onLoginCancel()
                    }

                    override fun onError(error: FacebookException) {
                        onLoginError(error)
                    }
                })
            }
        }
    )
}