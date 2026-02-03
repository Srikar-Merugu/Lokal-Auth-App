package com.lokal.authapp.utils

import com.lokal.authapp.analytics.AnalyticsLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Properties
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.PasswordAuthentication
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

object EmailSender {

    suspend fun sendOtpEmail(recipientEmail: String, otp: String) {
        withContext(Dispatchers.IO) {
            try {
                if (Credentials.SENDER_EMAIL.contains("your_email")) {
                    AnalyticsLogger.logEvent("Email Sender skipped: Credentials not set.")
                    return@withContext
                }

                val props = Properties().apply {
                    put("mail.smtp.auth", "true")
                    put("mail.smtp.starttls.enable", "true")
                    put("mail.smtp.host", "smtp.gmail.com")
                    put("mail.smtp.port", "587")
                }

                val session = Session.getInstance(props, object : Authenticator() {
                    override fun getPasswordAuthentication(): PasswordAuthentication {
                        return PasswordAuthentication(Credentials.SENDER_EMAIL, Credentials.SENDER_PASSWORD)
                    }
                })

                val message = MimeMessage(session).apply {
                    setFrom(InternetAddress(Credentials.SENDER_EMAIL))
                    setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail))
                    subject = "LOKAL Auth App: Your OTP"
                    setText("Your OTP for login is: $otp\n\nThis code expires in 60 seconds.")
                }

                Transport.send(message)
                AnalyticsLogger.logEvent("Email Sent Successfully to $recipientEmail")

            } catch (e: Exception) {
                e.printStackTrace()
                AnalyticsLogger.logEvent("Failed to send email: ${e.message}")
            }
        }
    }
}
