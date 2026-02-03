package com.lokal.authapp.data

/**
 * Represents the OTP data associated with an email.
 *
 * @property otp The 6-digit OTP string.
 * @property expiryTime The timestamp (in millis) when this OTP expires.
 * @property attempts The number of failed attempts for this OTP.
 */
data class OtpData(
    val otp: String,
    val expiryTime: Long,
    val attempts: Int = 0
)
