package com.lokal.authapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun SessionScreen(
    email: String,
    sessionStartTime: Long,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // State for live duration string
    var durationText by remember { mutableStateOf("00:00") }

    // Launch a coroutine to update the timer every second
    LaunchedEffect(sessionStartTime) {
        while (true) {
            val diff = System.currentTimeMillis() - sessionStartTime
            val seconds = (diff / 1000) % 60
            val minutes = (diff / (1000 * 60)) % 60
            durationText = String.format("%02d:%02d", minutes, seconds)
            delay(1000L)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome, Session Active!",
            style = MaterialTheme.typography.headlineSmall
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "User: $email",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = durationText,
            style = MaterialTheme.typography.displayLarge
        )
        
        Text(
            text = "Session Duration",
            style = MaterialTheme.typography.labelMedium
        )

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = onLogoutClick,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Logout")
        }
    }
}
