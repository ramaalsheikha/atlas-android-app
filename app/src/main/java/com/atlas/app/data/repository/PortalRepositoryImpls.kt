package com.atlas.app.data.repository

import com.atlas.app.data.remote.AtlasApi
import com.atlas.app.data.remote.dto.ApplicationStatusUpdateDto
import com.atlas.app.data.remote.dto.UpdateAccountStatusDto
import com.atlas.app.data.remote.dto.UpdateProgramStatusDto
import com.atlas.app.data.remote.dto.VerificationDecisionDto
import com.atlas.app.data.remote.dto.toDomain
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.common.map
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
import com.atlas.app.domain.repository.AdminRepository
import com.atlas.app.domain.repository.AnalyticsRepository
import com.atlas.app.domain.repository.BankRepository
import com.atlas.app.domain.repository.GovRepository
import com.atlas.app.domain.repository.ProgramDraft
import com.atlas.app.domain.repository.ReviewRepository
import javax.inject.Inject
import javax.inject.Singleton
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

@Singleton
class AnalyticsRepositoryImpl @Inject constructor(
    private val api: AtlasApi
) : AnalyticsRepository {

    override suspend fun platformOverview(): DataResult<PlatformOverview> =
        safeApiCall { api.platformOverview() }.map { it.toDomain() }

    override suspend fun fundingTrends(): DataResult<List<FundingTrendPoint>> =
        safeApiCall { api.fundingTrends() }.map { list -> list.map { it.toDomain() } }

    override suspend fun scoreDistribution(): DataResult<List<ScoreBucket>> =
        safeApiCall { api.scoreDistribution() }.map { list -> list.map { it.toDomain() } }

    override suspend fun companies(): DataResult<List<Company>> =
        safeApiCall { api.companies() }.map { paged -> paged.items.orEmpty().map { it.toDomain() } }

    override suspend fun company(id: Int): DataResult<Company> =
        safeApiCall { api.company(id) }.map { it.toDomain() }
}

@Singleton
class ReviewRepositoryImpl @Inject constructor(
    private val api: AtlasApi
) : ReviewRepository {

    override suspend fun applications(status: String?): DataResult<List<ProviderApplication>> =
        safeApiCall { api.providerApplications(status = status) }
            .map { paged -> paged.items.orEmpty().map { it.toDomain() } }

    override suspend fun application(id: Int): DataResult<ProviderApplication> =
        safeApiCall { api.application(id) }.map { it.toDomain() }

    override suspend fun decide(
        id: Int,
        status: String,
        reviewNotes: String?,
        approvedAmount: Double?
    ): DataResult<ProviderApplication> = safeApiCall {
        api.updateApplication(
            id,
            ApplicationStatusUpdateDto(
                status = status,
                reviewNotes = reviewNotes?.takeIf { it.isNotBlank() },
                approvedAmount = approvedAmount
            )
        )
    }.map { it.toDomain() }
}

@Singleton
class BankRepositoryImpl @Inject constructor(
    private val api: AtlasApi
) : BankRepository {

    override suspend fun dashboard(): DataResult<BankDashboard> =
        safeApiCall { api.bankDashboard() }.map { it.toDomain() }

    override suspend fun portfolio(): DataResult<BankPortfolio> =
        safeApiCall { api.bankPortfolio() }.map { it.toDomain() }

    override suspend fun smeDiscovery(search: String?, minScore: Int?): DataResult<List<SmeDiscoveryItem>> =
        safeApiCall { api.smeDiscovery(search = search?.takeIf { it.isNotBlank() }, minScore = minScore) }
            .map { paged -> paged.items.orEmpty().map { it.toDomain() } }

    override suspend fun creditMemo(applicationId: Int): DataResult<CreditMemo> =
        safeApiCall { api.creditMemo(applicationId) }.map { it.toDomain() }
}

@Singleton
class GovRepositoryImpl @Inject constructor(
    private val api: AtlasApi
) : GovRepository {

    override suspend fun dashboard(): DataResult<GovDashboard> =
        safeApiCall { api.govDashboard() }.map { it.toDomain() }

    override suspend fun impact(): DataResult<GovImpact> =
        safeApiCall { api.govImpact() }.map { it.toDomain() }

    override suspend fun programs(): DataResult<List<FundingProgram>> =
        safeApiCall { api.programs() }.map { paged -> paged.items.orEmpty().map { it.toDomain() } }

    override suspend fun program(id: Int): DataResult<FundingProgram> =
        safeApiCall { api.program(id) }.map { it.toDomain() }

    override suspend fun createProgram(input: ProgramDraft): DataResult<FundingProgram> {
        val fields = buildMap {
            put("Name", input.name)
            put("Category", input.category)
            put("FundingType", input.fundingType)
            put("Description", input.description)
            put("Objectives", input.objectives)
            put("Organization", input.organization)
            put("Department", input.department)
            put("ManagerName", input.managerName)
            put("ManagerEmail", input.managerEmail)
            put("MaxBudget", input.maxBudget.toString())
            put("MinFunding", input.minFunding.toString())
            put("MaxFunding", input.maxFunding.toString())
            put("MaxBeneficiaries", input.maxBeneficiaries.toString())
            put("MinBusinessAgeYears", input.minBusinessAgeYears.toString())
            put("MaxEmployees", input.maxEmployees.toString())
            put("MinRevenue", input.minRevenue.toString())
            put("Industries", input.industries.joinToString(","))
            put("Governorates", input.governorates.joinToString(","))
            put("RequiredDocuments", input.requiredDocuments.joinToString(","))
            input.openDate?.let { put("OpenDate", it) }
            input.closeDate?.let { put("CloseDate", it) }
        }.filterValues { it.isNotBlank() }
            .mapValues { (_, value) -> value.toRequestBody("text/plain".toMediaType()) }

        val created = safeApiCall { api.createProgram(fields) }.map { it.toDomain() }
        if (created is DataResult.Success && input.status != "draft") {
            return updateStatus(created.data.id, input.status)
        }
        return created
    }

    override suspend fun updateStatus(id: Int, status: String): DataResult<FundingProgram> =
        safeApiCall { api.updateProgramStatus(id, UpdateProgramStatusDto(status)) }.map { it.toDomain() }
}

@Singleton
class AdminRepositoryImpl @Inject constructor(
    private val api: AtlasApi
) : AdminRepository {

    override suspend fun users(): DataResult<List<AdminUser>> =
        safeApiCall { api.adminUsers() }.map { paged -> paged.items.orEmpty().map { it.toDomain() } }

    override suspend fun updateUserStatus(accountId: Int, status: String): DataResult<AdminUser> =
        safeApiCall { api.updateUserStatus(accountId, UpdateAccountStatusDto(status)) }.map { it.toDomain() }

    override suspend fun audit(): DataResult<List<AuditEntry>> =
        safeApiCall { api.adminAudit() }.map { paged -> paged.items.orEmpty().map { it.toDomain() } }

    override suspend fun verificationQueue(): DataResult<List<VerificationQueueItem>> =
        safeApiCall { api.verificationQueue() }.map { list -> list.map { it.toDomain() } }

    override suspend fun decideVerification(
        accountId: Int,
        approve: Boolean,
        notes: String?
    ): DataResult<AdminUser> = safeApiCall {
        api.decideVerification(
            accountId,
            VerificationDecisionDto(
                action = if (approve) "approve" else "reject",
                notes = notes?.takeIf { it.isNotBlank() }
            )
        )
    }.map { it.toDomain() }

    override suspend fun systemStatus(): DataResult<SystemStatus> =
        safeApiCall { api.systemStatus() }.map { it.toDomain() }
}
