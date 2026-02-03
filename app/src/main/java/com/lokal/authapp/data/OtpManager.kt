package com.lokal.authapp.data

import kotlin.random.Random

/**
 * Singleton object to manage OTP logic and storage.
 * Simulates a backend service for local-only assignment.
 */
object OtpManager {

    private const val OTP_LENGTH = 6
    private const val OPT_EXPIRY_MS = 60 * 1000L // 60 seconds
    private const val MAX_ATTEMPTS = 3

    // In-memory storage: Email -> OtpData
    private val otpStorage = mutableMapOf<String, OtpData>()

    /**
     * Generates a new OTP for the given email.
     * Invalidates any previous OTP for this email.
     *
     * @param email The user's email.
     * @return The generated 6-digit OTP.
     */
    fun generateOtp(email: String): String {
        // Generate 6-digit numeric OTP
        val otp = (100000..999999).random().toString()
        
        val expiryTime = System.currentTimeMillis() + OPT_EXPIRY_MS
        
        // Store new OTP, resetting attempts
        otpStorage[email] = OtpData(
            otp = otp,
            expiryTime = expiryTime,
            attempts = 0
        )
        
        return otp
    }

    /**
     * Validates the entered OTP for the given email.
     *
     * @param email The user's email.
     * @param enteredOtp The OTP entered by the user.
     * @return [OtpValidationResult] indicating success or specific failure reason.
     */
    fun validateOtp(email: String, enteredOtp: String): OtpValidationResult {
        val otpData = otpStorage[email] ?: return OtpValidationResult.Error("No OTP found for this email")

        // Check expiry
        if (System.currentTimeMillis() > otpData.expiryTime) {
           // otpStorage.remove(email) // Optional: Clear expired OTP immediately? 
           // Better to keep it until re-generated or explicitly cleared to show "Expired" message vs "Invalid"
           return OtpValidationResult.Error("OTP Expired")
        }

        // Check attempts
        if (otpData.attempts >= MAX_ATTEMPTS) {
            return OtpValidationResult.Error("Max attempts reached. Please resend OTP.")
        }

        // Check match
        if (otpData.otp == enteredOtp) {
            // Success! Clear OTP to prevent replay (optional, but good practice for one-time use)
            otpStorage.remove(email)
            return OtpValidationResult.Success
        } else {
            // Increment attempts
            val newAttempts = otpData.attempts + 1
            otpStorage[email] = otpData.copy(attempts = newAttempts)
            
            return if (newAttempts >= MAX_ATTEMPTS) {
                 OtpValidationResult.Error("Max attempts reached. Please resend OTP.")
            } else {
                 OtpValidationResult.Error("Incorrect OTP. Attempts left: ${MAX_ATTEMPTS - newAttempts}")
            }
        }
    }

    /**
     * Clears OTP data for a user (e.g. on manual logout if we want to clean up, though usually tied to login flow).
     */
    fun clearOtp(email: String) {
        otpStorage.remove(email)
    }
}

/**
 * Sealed class for validation results to allow structured handling in ViewModel.
 */
sealed class OtpValidationResult {
    object Success : OtpValidationResult()
    data class Error(val message: String) : OtpValidationResult()
}
