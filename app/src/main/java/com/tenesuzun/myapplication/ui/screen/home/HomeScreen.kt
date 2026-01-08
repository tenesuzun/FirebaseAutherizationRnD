package com.tenesuzun.myapplication.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tenesuzun.myapplication.domain.findActivity
import com.tenesuzun.myapplication.ui.screen.login.LoginUIState
import com.tenesuzun.myapplication.ui.screen.login.LoginViewModel

@Composable
fun HomeScreen(
    viewModel: LoginViewModel,
    onLogoutNavigateLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()

    // Logout sonrası Login'e dön
    LaunchedEffect(state.isLoggedIn, state.lastProvider) {
        if (!state.isLoggedIn && state.lastProvider == "signOut") {
            onLogoutNavigateLogin()
        }
    }

    val bgTop = Color(0xFFF3DFC6)
    val bgBottom = Color(0xFFD8CFF7)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .padding(horizontal = 16.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        HomeCard(
            viewModel = viewModel,
            state = state
        )
    }
}

@Composable
private fun HomeCard(
    viewModel: LoginViewModel,
    state: LoginUIState,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scroll = rememberScrollState()

    val cardShape = RoundedCornerShape(24.dp)
    val cardBorder = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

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
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .verticalScroll(scroll)
        ) {
            Text(
                text = "Home",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Signed-in user details",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(14.dp))

            if (state.loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
            }

            if (!state.message.isNullOrBlank()) {
                Text(
                    text = state.message!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
            }

            if (!state.error.isNullOrBlank()) {
                Text(
                    text = state.error!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(8.dp))
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            Spacer(Modifier.height(12.dp))

            // Debug / süreç bilgileri
            SectionTitle("Session")
            InfoRow("Last Provider", state.lastProvider ?: "-")
            InfoRow("Status", state.lastStatus ?: "-")

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            Spacer(Modifier.height(12.dp))

            // Firebase user bilgileri
            SectionTitle("User")
            InfoRow("UID", state.uid ?: "-")
            InfoRow("Email", state.email ?: "-")
            InfoRow("Display Name", state.displayName ?: "-")
            InfoRow("Photo URL", state.photoUrl ?: "-")
            InfoRow("Anonymous", state.isAnonymous.toString())
            InfoRow("Providers", state.providers.joinToString().ifBlank { "-" })

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.refreshUser() },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Refresh")
                }

                Button(
                    onClick = {
                        // Tam logout için activity varsa onu kullan
                        if (activity != null) viewModel.signOut(activity)
                        else viewModel.signOutWithoutActivity()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Logout")
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}