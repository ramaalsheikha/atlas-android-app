package com.atlas.app.data.repository

import com.atlas.app.data.remote.AtlasApi
import com.atlas.app.data.remote.dto.toDomain
import com.atlas.app.data.remote.dto.toDto
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.common.map
import com.atlas.app.domain.model.CarbonInput
import com.atlas.app.domain.model.CarbonRecord
import com.atlas.app.domain.model.EsgAssessment
import com.atlas.app.domain.model.EsgInput
import com.atlas.app.domain.model.FinancialDataStatus
import com.atlas.app.domain.model.FinancialIdentity
import com.atlas.app.domain.model.FinancialIdentityInput
import com.atlas.app.domain.repository.AssessmentRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AssessmentRepositoryImpl @Inject constructor(
    private val api: AtlasApi
) : AssessmentRepository {

    override suspend fun financialIdentity(companyId: Int): DataResult<FinancialIdentity?> =
        safeApiCallOptional { api.financialIdentity(companyId) }.map { it?.toDomain() }

    override suspend fun generateFinancialIdentity(
        companyId: Int,
        input: FinancialIdentityInput
    ): DataResult<FinancialIdentity> =
        safeApiCall { api.generateFinancialIdentity(companyId, input.toDto()) }
            .map { it.toDomain() }

    override suspend fun financialDataStatus(companyId: Int): DataResult<FinancialDataStatus> =
        safeApiCall { api.financialDataStatus(companyId) }.map { it.toDomain() }

    override suspend fun generateFinancialIdentityFromDocuments(companyId: Int): DataResult<FinancialIdentity> =
        safeApiCall { api.generateFinancialIdentityFromDocuments(companyId) }.map { it.toDomain() }

    override suspend fun esgAssessment(companyId: Int): DataResult<EsgAssessment?> =
        safeApiCallOptional { api.esgAssessment(companyId) }.map { it?.toDomain() }

    override suspend fun createEsgAssessment(
        companyId: Int,
        input: EsgInput
    ): DataResult<EsgAssessment> =
        safeApiCall { api.createEsgAssessment(companyId, input.toDto()) }
            .map { it.toDomain() }

    override suspend fun carbonRecord(companyId: Int): DataResult<CarbonRecord?> =
        safeApiCallOptional { api.carbonRecord(companyId) }.map { it?.toDomain() }

    override suspend fun createCarbonRecord(
        companyId: Int,
        input: CarbonInput
    ): DataResult<CarbonRecord> =
        safeApiCall { api.createCarbonRecord(companyId, input.toDto()) }
            .map { it.toDomain() }
}
