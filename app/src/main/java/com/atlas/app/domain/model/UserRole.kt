package com.atlas.app.domain.model

enum class UserRole {
    ADMIN,
    BANK,
    SME,
    GOV;

    companion object {
        fun fromClaim(claim: String?): UserRole {
            val value = claim.orEmpty().lowercase()
            return when {
                value.contains("bank") -> BANK
                value.contains("funding") || value == "6" -> GOV
                value.contains("gov") -> GOV
                value.contains("admin") -> ADMIN
                else -> SME
            }
        }

        fun providerLabel(claim: String?): String {
            val value = claim.orEmpty().lowercase()
            return when {
                value.contains("bank") -> "Bank"
                value.contains("funding") || value == "6" -> "Funding Institution"
                value.contains("gov") -> "Government Fund"
                value.contains("admin") -> "Platform Admin"
                else -> "Company"
            }
        }
    }
}
