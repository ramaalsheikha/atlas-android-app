package com.atlas.app.domain.repository

import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.model.CarbonInput
import com.atlas.app.domain.model.CarbonRecord
import com.atlas.app.domain.model.EsgAssessment
import com.atlas.app.domain.model.EsgInput
import com.atlas.app.domain.model.FinancialDataStatus
import com.atlas.app.domain.model.FinancialIdentity
import com.atlas.app.domain.model.FinancialIdentityInput

interface AssessmentRepository {
    suspend fun financialIdentity(companyId: Int): DataResult<FinancialIdentity?>
    suspend fun generateFinancialIdentity(companyId: Int, input: FinancialIdentityInput): DataResult<FinancialIdentity>
    suspend fun financialDataStatus(companyId: Int): DataResult<FinancialDataStatus>
    suspend fun generateFinancialIdentityFromDocuments(companyId: Int): DataResult<FinancialIdentity>
    suspend fun esgAssessment(companyId: Int): DataResult<EsgAssessment?>
    suspend fun createEsgAssessment(companyId: Int, input: EsgInput): DataResult<EsgAssessment>
    suspend fun carbonRecord(companyId: Int): DataResult<CarbonRecord?>
    suspend fun createCarbonRecord(companyId: Int, input: CarbonInput): DataResult<CarbonRecord>
}
