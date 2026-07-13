package com.example.auth

import java.util.concurrent.ConcurrentHashMap

object TokenBlackList {
   private val blacklist = ConcurrentHashMap<String, Long>()

    fun add(jti: String, expiresAtEpochMillis: Long) {

        blacklist[jti] = expiresAtEpochMillis
        cleanup()
    }

    fun isBlackListed(jti: String): Boolean{
        cleanup()
        return blacklist.contains(jti)
    }

    fun cleanup(){
        val now = System.currentTimeMillis()
        blacklist.entries.removeIf { it.value < now }
    }
}