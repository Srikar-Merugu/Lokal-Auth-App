package com.lokal.authapp.analytics

import timber.log.Timber

/**
 * A wrapper around Timber for analytics logging as per requirements.
 * This abstracts the underlying logging library from the business logic.
 */
object AnalyticsLogger {

    fun init() {
        // Plant a debug tree. In production, this would likely be a different Tree (e.g., Crashlytics)
        Timber.plant(Timber.DebugTree())
    }

    fun logOtpGenerated(email: String) {
        Timber.d("Event: OTP Generated for email: $email")
    }

    fun logOtpSuccess(email: String) {
        Timber.i("Event: OTP Validation Success for email: $email")
    }

    fun logOtpFailure(email: String, reason: String) {
        Timber.w("Event: OTP Validation Failure for email: $email. Reason: $reason")
    }

    fun logLogout(email: String?) {
        Timber.d("Event: Logout for email: $email")
    }
    
    fun logEvent(event: String) {
        Timber.d("Event: $event")
    }
}
