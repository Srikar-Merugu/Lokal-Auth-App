package com.lokal.authapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lokal.authapp.analytics.AnalyticsLogger
import com.lokal.authapp.ui.LoginScreen
import com.lokal.authapp.ui.OtpScreen
import com.lokal.authapp.ui.SessionScreen
import com.lokal.authapp.viewmodel.AuthUiState
import com.lokal.authapp.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Timber/Analytics
        AnalyticsLogger.init()

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AuthApp(authViewModel)
                }
            }
        }
    }
}

@Composable
fun AuthApp(viewModel: AuthViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Effect to show snackbar on error
    LaunchedEffect(errorMessage) {
        errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        
        // Navigation based on State (State Hoisting)
        // Note: For simple auth flows, switching destinations based on state is often cleaner 
        // than manual direct navigation calls, ensuring back stack correctness.
        
        // We use a simple NavHost strategy but drive navigation commands via state observation if needed, 
        // or let the UI state dictate the screen content directly. 
        // However, a hybrid approach with Navigation Compose is requested.
        
        // Let's use standard NavHost but control verification navigation via side-effects or observing state changes.
        
        // Observe State Changes to Navigate
        LaunchedEffect(uiState) {
            when (val state = uiState) {
                is AuthUiState.LoggedOut -> {
                    // Ensure we are at start
                   navController.navigate("login") {
                       popUpTo(0) // Clear back stack
                   }
                }
                is AuthUiState.OtpSent -> {
                    if (navController.currentDestination?.route != "otp") {
                        navController.navigate("otp")
                    }
                }
                is AuthUiState.LoggedIn -> {
                    if (navController.currentDestination?.route != "session") {
                        navController.navigate("session") {
                            popUpTo(0) // Clear back stack so back button exits app
                        }
                    }
                }
                else -> { /* No op */ }
            }
        }

        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("login") {
                LoginScreen(
                    onLoginClick = { email ->
                        viewModel.onEmailEntered(email)
                    }
                )
            }
            
            composable("otp") {
                val state = uiState
                if (state is AuthUiState.OtpSent) {
                    OtpScreen(
                        email = state.email,
                        onVerifyClick = { otp ->
                            viewModel.onOtpEntered(otp)
                        },
                        onResendClick = {
                            viewModel.onResendOtp()
                        }
                    )
                } else {
                    // Fallback if state is lost or valid logic not met (shouldn't happen with correct flow)
                     Text("Invalid State for OTP")
                }
            }
            
            composable("session") {
                 val state = uiState
                if (state is AuthUiState.LoggedIn) {
                    SessionScreen(
                        email = state.email,
                        sessionStartTime = state.sessionStartTime,
                        onLogoutClick = {
                            viewModel.onLogout()
                        }
                    )
                } else {
                    Text("Invalid State for Session")
                }
            }
        }
    }
}
