package com.atlas.app.data.remote.dto

import com.atlas.app.data.auth.JwtDecoder
import com.atlas.app.domain.model.RegistrationResult
import com.atlas.app.domain.model.Session
import com.atlas.app.domain.model.UserRole

data class LoginRequestDto(
    val email: String,
    val password: String
)

data class AuthResponseDto(
    val accountId: Int?,
    val email: String?,
    val token: String?,
    val expiresAt: String?,
    val refreshToken: String?,
    val refreshTokenExpiresAt: String?
)

data class RefreshRequestDto(
    val refreshToken: String
)

data class RegistrationResponseDto(
    val accountId: Int?,
    val accountStatus: Int?,
    val message: String?
)

data class RegisterFundingInstitutionDto(
    val organizationName: String,
    val website: String?,
    val contactPersonName: String,
    val email: String,
    val phoneNumber: String,
    val password: String,
    val confirmPassword: String,
    val termsAccepted: Boolean
)

data class ApiErrorDto(
    val message: String?
)

fun AuthResponseDto.toDomain(fallbackEmail: String): Session? {
    val jwt = token ?: return null
    val claims = JwtDecoder.decode(jwt)
    return Session(
        accountId = accountId ?: claims?.accountId ?: 0,
        email = email ?: claims?.email ?: fallbackEmail,
        token = jwt,
        refreshToken = refreshToken.orEmpty(),
        role = UserRole.fromClaim(claims?.role),
        providerLabel = UserRole.providerLabel(claims?.role)
    )
}

fun RegistrationResponseDto.toDomain(): RegistrationResult = RegistrationResult(
    accountId = accountId ?: 0,
    message = message ?: "Account created successfully."
)
