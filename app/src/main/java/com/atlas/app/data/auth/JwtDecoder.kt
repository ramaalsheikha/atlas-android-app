package com.atlas.app.data.auth

import android.util.Base64
import org.json.JSONObject

data class JwtClaims(
    val role: String?,
    val accountId: Int?,
    val email: String?,
    val expiresAtEpochSeconds: Long?
)

object JwtDecoder {

    fun decode(token: String?): JwtClaims? {
        if (token.isNullOrBlank()) return null
        val parts = token.split(".")
        if (parts.size != 3) return null
        val payload = try {
            val bytes = Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            JSONObject(String(bytes, Charsets.UTF_8))
        } catch (e: Exception) {
            return null
        }

        val role = claim(payload, listOf("role", "accountType", "roles"))
        val accountId = claim(payload, listOf("accountId", "nameid", "sub", "id"))?.toIntOrNull()
        val email = claim(payload, listOf("email", "emailaddress"))
        val exp = payload.optLong("exp", 0L).takeIf { it > 0L }

        return JwtClaims(role = role, accountId = accountId, email = email, expiresAtEpochSeconds = exp)
    }

    private fun claim(payload: JSONObject, keys: List<String>): String? {
        for (key in keys) {
            payload.opt(key)?.let { return stringify(it) }
            val match = payload.keys().asSequence().firstOrNull {
                it.equals(key, ignoreCase = true) || it.lowercase().endsWith("/${key.lowercase()}")
            }
            if (match != null) payload.opt(match)?.let { return stringify(it) }
        }
        return null
    }

    private fun stringify(value: Any): String? = when (value) {
        is org.json.JSONArray -> if (value.length() > 0) value.opt(0)?.toString() else null
        else -> value.toString().takeIf { it.isNotBlank() && it != "null" }
    }
}
