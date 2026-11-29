package com.atlas.app.domain.repository

import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.model.BankRegistration
import com.atlas.app.domain.model.FundingInstitutionRegistration
import com.atlas.app.domain.model.GovernmentRegistration
import com.atlas.app.domain.model.RegistrationResult
import com.atlas.app.domain.model.Session
import com.atlas.app.domain.model.SmeRegistration

interface AuthRepository {
    suspend fun login(email: String, password: String): DataResult<Session>
    suspend fun registerSme(registration: SmeRegistration): DataResult<RegistrationResult>
    suspend fun registerBank(registration: BankRegistration): DataResult<RegistrationResult>
    suspend fun registerGovernment(registration: GovernmentRegistration): DataResult<RegistrationResult>
    suspend fun registerFundingInstitution(
        registration: FundingInstitutionRegistration
    ): DataResult<RegistrationResult>
    suspend fun signOut()
}
