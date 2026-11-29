package com.atlas.app.domain.repository

import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.model.AdminUser
import com.atlas.app.domain.model.AuditEntry
import com.atlas.app.domain.model.BankDashboard
import com.atlas.app.domain.model.BankPortfolio
import com.atlas.app.domain.model.Company
import com.atlas.app.domain.model.CreditMemo
import com.atlas.app.domain.model.FundingProgram
import com.atlas.app.domain.model.FundingTrendPoint
import com.atlas.app.domain.model.GovDashboard
import com.atlas.app.domain.model.GovImpact
import com.atlas.app.domain.model.PlatformOverview
import com.atlas.app.domain.model.ProviderApplication
import com.atlas.app.domain.model.ScoreBucket
import com.atlas.app.domain.model.SmeDiscoveryItem
import com.atlas.app.domain.model.SystemStatus
import com.atlas.app.domain.model.VerificationQueueItem

interface AnalyticsRepository {
    suspend fun platformOverview(): DataResult<PlatformOverview>
    suspend fun fundingTrends(): DataResult<List<FundingTrendPoint>>
    suspend fun scoreDistribution(): DataResult<List<ScoreBucket>>
    suspend fun companies(): DataResult<List<Company>>
    suspend fun company(id: Int): DataResult<Company>
}

interface ReviewRepository {
    suspend fun applications(status: String? = null): DataResult<List<ProviderApplication>>
    suspend fun application(id: Int): DataResult<ProviderApplication>
    suspend fun decide(
        id: Int,
        status: String,
        reviewNotes: String?,
        approvedAmount: Double?
    ): DataResult<ProviderApplication>
}

interface BankRepository {
    suspend fun dashboard(): DataResult<BankDashboard>
    suspend fun portfolio(): DataResult<BankPortfolio>
    suspend fun smeDiscovery(search: String?, minScore: Int?): DataResult<List<SmeDiscoveryItem>>
    suspend fun creditMemo(applicationId: Int): DataResult<CreditMemo>
}

interface GovRepository {
    suspend fun dashboard(): DataResult<GovDashboard>
    suspend fun impact(): DataResult<GovImpact>
    suspend fun programs(): DataResult<List<FundingProgram>>
    suspend fun program(id: Int): DataResult<FundingProgram>
    suspend fun createProgram(input: ProgramDraft): DataResult<FundingProgram>
    suspend fun updateStatus(id: Int, status: String): DataResult<FundingProgram>
}

data class ProgramDraft(
    val name: String,
    val category: String,
    val fundingType: String,
    val description: String,
    val objectives: String,
    val organization: String,
    val department: String,
    val managerName: String,
    val managerEmail: String,
    val maxBudget: Double,
    val minFunding: Double,
    val maxFunding: Double,
    val maxBeneficiaries: Int,
    val minBusinessAgeYears: Int,
    val maxEmployees: Int,
    val minRevenue: Double,
    val industries: List<String>,
    val governorates: List<String>,
    val requiredDocuments: List<String>,
    val openDate: String?,
    val closeDate: String?,
    val status: String
)

interface AdminRepository {
    suspend fun users(): DataResult<List<AdminUser>>
    suspend fun updateUserStatus(accountId: Int, status: String): DataResult<AdminUser>
    suspend fun audit(): DataResult<List<AuditEntry>>
    suspend fun verificationQueue(): DataResult<List<VerificationQueueItem>>
    suspend fun decideVerification(
        accountId: Int,
        approve: Boolean,
        notes: String?
    ): DataResult<AdminUser>
    suspend fun systemStatus(): DataResult<SystemStatus>
}
