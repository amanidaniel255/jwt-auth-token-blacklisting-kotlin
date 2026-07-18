package com.example.email

import com.example.config.EmailConfig
import jakarta.mail.Message
import jakarta.mail.PasswordAuthentication
import jakarta.mail.Session
import jakarta.mail.Transport
import jakarta.mail.internet.InternetAddress
import jakarta.mail.internet.MimeMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Properties

class SmtpEmailService: EmailService {
    override suspend fun sendVerificationEmail(to: String, name: String, token: String) {
        val verifyLink = "${EmailConfig.frontendBaseUrl}/verify-email?token=$token"
        val body = """
            Hi $name
            Welcome to the library management system
            Please verify your account by clicking the link below
            $verifyLink
            This link expired in 24 hours
            If you did not create an account with us, ignore this email
        """.trimIndent()

        sendEmail(
            to = to,
            body = body,
            subject = "Verify Your Email Address"
        )

    }

    override suspend fun sendPasswordResetEmail(to: String, name: String, token: String) {
        val resetLink = "${EmailConfig.frontendBaseUrl}/reset-password?token=$token"
        val body = """
            Hi $name
            We received a request to reset your password
            Please click the link below to reset your password
            $resetLink
            This link will expire in 1 hour
            If you did not request a password reset kindly ignore this email
        """.trimIndent()
        sendEmail(
            to = to,
            subject = "Password Reset",
            body = body
        )

    }

    private suspend fun sendEmail(to: String, body: String, subject: String) = withContext(Dispatchers.IO){
        val props = Properties().apply {
            put("mail.smtp.auth", "true")
            put("mail.smtp.starttls", "true")
            put("mail.smtp.host", EmailConfig.host)
            put("mail.smtp.port", EmailConfig.port.toString())
        }
        val session = Session.getInstance(
            props,
            object : jakarta.mail.Authenticator(){
                override fun getPasswordAuthentication(): PasswordAuthentication {
                    return PasswordAuthentication(
                        EmailConfig.username,
                        EmailConfig.password
                    )
                }
            }
        )

        val message = MimeMessage(session).apply {
            setFrom(InternetAddress(EmailConfig.fromAddress))
            setRecipients(Message.RecipientType.TO, InternetAddress.parse(to))
            setSubject(subject)
            setText(body)
        }
        Transport.send(message)
    }
}