package com.lokal.authapp.viewmodel

/**
 * Represents the various UI states for the Authentication flow.
 */
sealed interface AuthUiState {
    /**
     * Initial state when the user is not logged in.
     */
    data object LoggedOut : AuthUiState

    /**
     * State when OTP has been sent and the user needs to enter it.
     * @property email The email address to which OTP was sent.
     */
    data class OtpSent(val email: String) : AuthUiState

    /**
     * State when the user has successfully logged in.
     * @property email The logged-in user's email.
     * @property sessionStartTime The timestamp when the session started.
     */
    data class LoggedIn(val email: String, val sessionStartTime: Long) : AuthUiState

    /**
     * Generic error state (e.g. for showing snackbars). 
     * Note: Input errors are often handled by specific fields in the other states or side effects,
     * but this can be used for general errors.
     */
    data class Error(val message: String) : AuthUiState
}
