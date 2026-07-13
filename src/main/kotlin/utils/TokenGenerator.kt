package com.example.utils

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

object TokenGenerator {
    val secureRandom = SecureRandom()
     fun generateSecureToken(byteLength: Int = 32): String{
         val bytes = ByteArray(byteLength)
        secureRandom.nextBytes(bytes)
         return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    fun sha256(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(value.toByteArray())
        return hashBytes.joinToString("") { "%02x".format(it.toInt() and 0xFF) }
    }
}