package com.tenesuzun.myapplication.ui.screen.login

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tenesuzun.myapplication.domain.findActivity

@Composable
fun LoginResultScreen(
    viewModel: LoginViewModel,
    onLoggedOut: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()

    // Logout olunca geri dön
    LaunchedEffect(state.isLoggedIn) {
        if (!state.isLoggedIn && state.lastProvider == "signOut") {
            onLoggedOut()
        }
    }

    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Login Result",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(Modifier.height(12.dp))

        InfoRow("Last Provider", state.lastProvider ?: "-")
        InfoRow("Status", state.lastStatus ?: "-")
        InfoRow("Message", state.message ?: "-")
        InfoRow("UID", state.uid ?: "-")
        InfoRow("Email", state.email ?: "-")
        InfoRow("Display Name", state.displayName ?: "-")
        InfoRow("Photo URL", state.photoUrl ?: "-")
        InfoRow("Anonymous", state.isAnonymous.toString())
        InfoRow("Providers", if (state.providers.isEmpty()) "-" else state.providers.joinToString())

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { activity?.let { viewModel.signOut(it) } },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Logout")
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}