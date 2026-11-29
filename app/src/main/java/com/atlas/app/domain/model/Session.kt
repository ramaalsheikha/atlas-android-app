package com.atlas.app.domain.model

data class Session(
    val accountId: Int,
    val email: String,
    val token: String,
    val refreshToken: String = "",
    val role: UserRole = UserRole.SME,
    val providerLabel: String = "Company"
)

sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(
        val token: String,
        val role: UserRole,
        val providerLabel: String,
        val email: String
    ) : SessionState
}

data class RegistrationResult(
    val accountId: Int,
    val message: String
)
