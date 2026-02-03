package com.lokal.authapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokal.authapp.analytics.AnalyticsLogger
import com.lokal.authapp.data.OtpManager
import com.lokal.authapp.data.OtpValidationResult
import com.lokal.authapp.utils.EmailSender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.LoggedOut)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Transient state for error messages (e.g., Snackbar), separate from screen state
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun onEmailEntered(email: String) {
        if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _errorMessage.value = "Please enter a valid email."
            return
        }

        // Generate and Send OTP
        val otp = OtpManager.generateOtp(email)
        AnalyticsLogger.logOtpGenerated(email)
        
        // In a real app, this would send an API request.
        // Here we just proceed to OTP screen.
        // For debugging/demo purposes, we log the OTP to logcat so the user 'sees' it.
        AnalyticsLogger.logEvent("DEMO OTP for $email: $otp") 

        // Send Email
        viewModelScope.launch {
            EmailSender.sendOtpEmail(email, otp)
        }

        _uiState.value = AuthUiState.OtpSent(email)
        _errorMessage.value = null // Clear errors
    }

    fun onOtpEntered(otp: String) {
        val currentState = _uiState.value
        if (currentState !is AuthUiState.OtpSent) return

        val email = currentState.email
        
        when (val result = OtpManager.validateOtp(email, otp)) {
            is OtpValidationResult.Success -> {
                AnalyticsLogger.logOtpSuccess(email)
                val sessionStart = System.currentTimeMillis()
                _uiState.value = AuthUiState.LoggedIn(email, sessionStart)
                _errorMessage.value = null
            }
            is OtpValidationResult.Error -> {
                AnalyticsLogger.logOtpFailure(email, result.message)
                _errorMessage.value = result.message
            }
        }
    }

    fun onResendOtp() {
        val currentState = _uiState.value
        if (currentState is AuthUiState.OtpSent) {
            val email = currentState.email
            val newOtp = OtpManager.generateOtp(email)
            AnalyticsLogger.logOtpGenerated(email)
            AnalyticsLogger.logEvent("DEMO RESENT OTP for $email: $newOtp")
            
            // Send Email
            viewModelScope.launch {
                EmailSender.sendOtpEmail(email, newOtp)
            }
            
            _errorMessage.value = "OTP Resent!"
        }
    }

    fun onLogout() {
        val currentState = _uiState.value
        if (currentState is AuthUiState.LoggedIn) {
            AnalyticsLogger.logLogout(currentState.email)
            OtpManager.clearOtp(currentState.email) // Clean up
        }
        _uiState.value = AuthUiState.LoggedOut
        _errorMessage.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
