package com.example.acbademadminpanel.utils

import android.util.Base64
import org.json.JSONObject

object AuthManager {

    fun isTokenValidAndAdmin(token: String?): Boolean {
        if (token.isNullOrEmpty()) return false

        return try {
            val parts = token.split(".")
            if (parts.size != 3) return false

            val payload = String(Base64.decode(parts[1], Base64.URL_SAFE))
            val jsonObject = JSONObject(payload)

            val isExpired = if (jsonObject.has("exp")) {
                val exp = jsonObject.getLong("exp")
                val currentTime = System.currentTimeMillis() / 1000
                exp < currentTime
            } else {
                false
            }

            if (isExpired) return false

            val role = if (jsonObject.has("role")) {
                jsonObject.getString("role")
            } else {
                ""
            }

            role == "admin" || role == "Admin"

        } catch (e: Exception) {
            false
        }
    }
}