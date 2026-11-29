package com.atlas.app.data.remote.dto

import com.atlas.app.domain.model.AdminUser
import com.atlas.app.domain.model.ApplicationStatus
import com.atlas.app.domain.model.AuditEntry
import com.atlas.app.domain.model.BankDashboard
import com.atlas.app.domain.model.BankPortfolio
import com.atlas.app.domain.model.CreditMemo
import com.atlas.app.domain.model.CreditMemoApplicationInfo
import com.atlas.app.domain.model.CreditMemoCompanyInfo
import com.atlas.app.domain.model.CreditMemoCredit
import com.atlas.app.domain.model.CreditMemoEsg
import com.atlas.app.domain.model.CreditMemoFinancial
import com.atlas.app.domain.model.CreditMemoRecommendation
import com.atlas.app.domain.model.FinancialRatio
import com.atlas.app.domain.model.FundingProgram
import com.atlas.app.domain.model.GovDashboard
import com.atlas.app.domain.model.GovImpact
import com.atlas.app.domain.model.GovernorateImpact
import com.atlas.app.domain.model.IdMatchRow
import com.atlas.app.domain.model.NameCount
import com.atlas.app.domain.model.PlatformOverview
import com.atlas.app.domain.model.PortfolioCompany
import com.atlas.app.domain.model.ProviderApplication
import com.atlas.app.domain.model.ProgramStatusRow
import com.atlas.app.domain.model.RiskBucket
import com.atlas.app.domain.model.RiskFactor
import com.atlas.app.domain.model.ScoreBucket
import com.atlas.app.domain.model.SmeDiscoveryItem
import com.atlas.app.domain.model.StatusCount
import com.atlas.app.domain.model.SystemStatus
import com.atlas.app.domain.model.TrendPoint
import com.atlas.app.domain.model.VerificationQueueItem

data class PlatformOverviewDto(
    val totalCompanies: Int?,
    val verifiedCompanies: Int?,
    val totalApplications: Int?,
    val approvedApplications: Int?,
    val totalFundingDisbursed: Double?,
    val avgFinancialScore: Double?,
    val avgEsgScore: Double?,
    val avgCarbonFootprint: Double?,
    val activeOpportunities: Int?,
    val approvalRate: Double?,
    val avgTimeToFunding: Double?
)

data class FundingTrendPointDto(
    val month: String?,
    val approved: Double?,
    val disbursed: Double?,
    val applications: Int?
)

data class ScoreBucketDto(
    val range: String?,
    val count: Int?
)

data class RiskBucketDto(
    val level: String?,
    val range: String?,
    val count: Int?,
    val pct: Double?
)

data class StatusCountDto(
    val status: String?,
    val count: Int?
)

data class NameCountDto(
    val name: String?,
    val count: Int?
)

data class TrendPointDto(
    val period: String?,
    val value: Double?
)

data class BankDashboardDto(
    val pendingReviewCount: Int?,
    val activeProgrammesCount: Int?,
    val approvalRate: Double?,
    val riskDistribution: List<RiskBucketDto>?,
    val statusBreakdown: List<StatusCountDto>?,
    val scoreDistribution: List<ScoreBucketDto>?
)

data class SmeDiscoveryItemDto(
    val id: Int?,
    val name: String?,
    val industry: String?,
    val governorate: String?,
    val status: String?,
    val employeeCount: Int?,
    val annualRevenue: Double?,
    val financialIdentityScore: Double?,
    val esgScore: Double?,
    val fundingReadinessScore: Double?,
    val matchScore: Double?
)

data class PortfolioCompanyDto(
    val id: Int?,
    val name: String?,
    val industry: String?,
    val governorate: String?,
    val financialIdentityScore: Double?,
    val esgScore: Double?,
    val fundingReadinessScore: Double?,
    val riskCategory: String?,
    val applicationStatus: String?,
    val requestedAmount: Double?,
    val approvedAmount: Double?
)

data class BankPortfolioDto(
    val totalRequestedAmount: Double?,
    val totalApprovedAmount: Double?,
    val approvalRate: Double?,
    val activeSmes: Int?,
    val avgFinancialScore: Double?,
    val avgEsgScore: Double?,
    val avgReadinessScore: Double?,
    val riskDistribution: List<RiskBucketDto>?,
    val companies: List<PortfolioCompanyDto>?
)

data class CreditMemoCompanyDto(
    val id: Int?,
    val name: String?,
    val registrationNumber: String?,
    val companyType: String?,
    val industry: String?,
    val governorate: String?,
    val foundedYear: Int?,
    val employeeCount: Int?,
    val annualRevenue: Double?,
    val description: String?,
    val verificationStatus: String?,
    val fundingReadinessScore: Double?
)

data class CreditMemoApplicationDto(
    val id: Int?,
    val opportunityTitle: String?,
    val type: String?,
    val requestedAmount: Double?,
    val currency: String?,
    val purpose: String?,
    val status: String?,
    val aiRiskScore: Double?,
    val submittedAt: String?
)

data class FinancialRatioDto(
    val name: String?,
    val value: Double?,
    val benchmark: String?,
    val status: String?
)

data class CreditMemoFinancialDto(
    val revenue: Double?,
    val netProfit: Double?,
    val totalAssets: Double?,
    val totalLiabilities: Double?,
    val equity: Double?,
    val cashFlow: Double?,
    val ratios: List<FinancialRatioDto>?,
    val aiInsights: String?
)

data class CreditMemoCreditDto(
    val creditScore: Double?,
    val financialScore: Double?,
    val riskCategory: String?,
    val probabilityOfDefault: Double?,
    val lossGivenDefault: Double?,
    val expectedLoss: Double?,
    val fundingCapacityEstimate: Double?
)

data class CreditMemoEsgDto(
    val overallScore: Double?,
    val environmentalScore: Double?,
    val socialScore: Double?,
    val governanceScore: Double?,
    val rating: String?,
    val industryPercentile: Double?
)

data class RiskFactorDto(
    val category: String?,
    val level: String?,
    val detail: String?
)

data class CreditMemoRecommendationDto(
    val decision: String?,
    val confidence: Double?,
    val recommendedAmount: Double?,
    val tenorMonths: Int?,
    val graceMonths: Int?,
    val interestRate: Double?,
    val monthlyInstallment: Double?,
    val totalCostOfFinance: Double?,
    val riskCategory: String?
)

data class CreditMemoDto(
    val reference: String?,
    val generatedAt: String?,
    val company: CreditMemoCompanyDto?,
    val application: CreditMemoApplicationDto?,
    val financial: CreditMemoFinancialDto?,
    val credit: CreditMemoCreditDto?,
    val esg: CreditMemoEsgDto?,
    val strengths: List<String>?,
    val riskFactors: List<RiskFactorDto>?,
    val recommendation: CreditMemoRecommendationDto?
)

data class ProgramStatusRowDto(
    val id: Int?,
    val name: String?,
    val status: String?,
    val appliedCount: Int?,
    val approvedCount: Int?,
    val maxBudget: Double?,
    val approvedAmount: Double?,
    val budgetUtilization: Double?
)

data class GovDashboardDto(
    val activeProgrammes: Int?,
    val openApplications: Int?,
    val approvedSmes: Int?,
    val fundingDistributed: Double?,
    val remainingBudget: Double?,
    val programmes: List<ProgramStatusRowDto>?,
    val byGovernorate: List<NameCountDto>?,
    val bySector: List<NameCountDto>?
)

data class GovernorateImpactDto(
    val governorate: String?,
    val smes: Int?,
    val funding: Double?,
    val jobs: Int?,
    val womenLed: Int?,
    val youthLed: Int?
)

data class GovImpactDto(
    val smesSupported: Int?,
    val fundingDistributed: Double?,
    val jobsSupported: Int?,
    val avgEsgScore: Double?,
    val womenLedCount: Int?,
    val youthLedCount: Int?,
    val governoratesReached: Int?,
    val byGovernorate: List<GovernorateImpactDto>?,
    val sectorDistribution: List<NameCountDto>?,
    val esgTrend: List<TrendPointDto>?,
    val carbonReductionTrend: List<TrendPointDto>?
)

data class FundingProgramDto(
    val id: Int?,
    val name: String?,
    val category: String?,
    val fundingType: String?,
    val description: String?,
    val objectives: String?,
    val organization: String?,
    val department: String?,
    val managerName: String?,
    val managerEmail: String?,
    val maxBudget: Double?,
    val minFunding: Double?,
    val maxFunding: Double?,
    val maxBeneficiaries: Int?,
    val fundingSource: String?,
    val disbursementMethod: String?,
    val graceMonths: Int?,
    val interestRate: Double?,
    val minBusinessAgeYears: Int?,
    val maxEmployees: Int?,
    val minRevenue: Double?,
    val womenOwned: Boolean?,
    val youthOwned: Boolean?,
    val startupsEligible: Boolean?,
    val industries: String?,
    val governorates: String?,
    val requiredDocuments: String?,
    val openDate: String?,
    val closeDate: String?,
    val status: String?,
    val createdAt: String?
)

data class UpdateProgramStatusDto(
    val status: String
)

data class AdminUserDto(
    val accountId: Int?,
    val email: String?,
    val accountType: String?,
    val accountStatus: String?,
    val profileName: String?,
    val createdAt: String?
)

data class UpdateAccountStatusDto(
    val status: String
)

data class AuditEntryDto(
    val id: Int?,
    val accountId: Int?,
    val action: String?,
    val entityType: String?,
    val entityId: Int?,
    val detail: String?,
    val timestamp: String?
)

data class IdMatchRowDto(
    val field: String?,
    val entered: String?,
    val extracted: String?,
    val match: Boolean?
)

data class VerificationQueueItemDto(
    val accountId: Int?,
    val email: String?,
    val accountType: String?,
    val profileName: String?,
    val submittedAt: String?,
    val documents: List<DocumentDto>?,
    val ownerIdMatch: List<IdMatchRowDto>?,
    val officerIdMatch: List<IdMatchRowDto>?
)

data class VerificationDecisionDto(
    val action: String,
    val notes: String? = null
)

data class SystemStatusDto(
    val databaseReachable: Boolean?,
    val startedAt: String?,
    val uptimeSeconds: Double?,
    val counts: Map<String, Double>?,
    val lastAuditEventAt: String?
)

data class ApplicationStatusUpdateDto(
    val status: String,
    val reviewNotes: String? = null,
    val approvedAmount: Double? = null
)

data class ProviderApplicationDto(
    val id: Int?,
    val companyId: Int?,
    val companyName: String?,
    val opportunityId: Int?,
    val opportunityTitle: String?,
    val type: String?,
    val requestedAmount: Double?,
    val currency: String?,
    val purpose: String?,
    val status: String?,
    val aiRiskScore: Double?,
    val reviewNotes: String?,
    val approvedAmount: Double?,
    val submittedAt: String?,
    val createdAt: String?
)

fun ProviderApplicationDto.toDomain(): ProviderApplication = ProviderApplication(
    id = id ?: 0,
    companyId = companyId ?: 0,
    companyName = companyName.orEmpty().ifBlank { "Company #${companyId ?: 0}" },
    opportunityTitle = opportunityTitle.orEmpty(),
    type = type.orEmpty(),
    requestedAmount = requestedAmount ?: 0.0,
    currency = currency ?: "JOD",
    purpose = purpose,
    status = ApplicationStatus.fromApi(status),
    aiRiskScore = aiRiskScore,
    reviewNotes = reviewNotes,
    approvedAmount = approvedAmount,
    submittedAt = submittedAt ?: createdAt
)

fun PlatformOverviewDto.toDomain(): PlatformOverview = PlatformOverview(
    totalCompanies = totalCompanies ?: 0,
    verifiedCompanies = verifiedCompanies ?: 0,
    totalApplications = totalApplications ?: 0,
    approvedApplications = approvedApplications ?: 0,
    totalFundingDisbursed = totalFundingDisbursed ?: 0.0,
    avgFinancialScore = avgFinancialScore ?: 0.0,
    avgEsgScore = avgEsgScore ?: 0.0,
    avgCarbonFootprint = avgCarbonFootprint ?: 0.0,
    activeOpportunities = activeOpportunities ?: 0,
    approvalRate = approvalRate ?: 0.0,
    avgTimeToFunding = avgTimeToFunding ?: 0.0
)

fun FundingTrendPointDto.toDomain(): com.atlas.app.domain.model.FundingTrendPoint =
    com.atlas.app.domain.model.FundingTrendPoint(
        month = month.orEmpty(),
        approved = approved ?: 0.0,
        disbursed = disbursed ?: 0.0,
        applications = applications ?: 0
    )

fun ScoreBucketDto.toDomain(): ScoreBucket = ScoreBucket(
    range = range.orEmpty(),
    count = count ?: 0
)

fun RiskBucketDto.toDomain(): RiskBucket = RiskBucket(
    level = level.orEmpty(),
    range = range.orEmpty(),
    count = count ?: 0,
    pct = pct ?: 0.0
)

fun StatusCountDto.toDomain(): StatusCount = StatusCount(
    status = status.orEmpty(),
    count = count ?: 0
)

fun NameCountDto.toDomain(): NameCount = NameCount(
    name = name.orEmpty(),
    count = count ?: 0
)

fun TrendPointDto.toDomain(): TrendPoint = TrendPoint(
    period = period.orEmpty(),
    value = value ?: 0.0
)

fun BankDashboardDto.toDomain(): BankDashboard = BankDashboard(
    pendingReviewCount = pendingReviewCount ?: 0,
    activeProgrammesCount = activeProgrammesCount ?: 0,
    approvalRate = approvalRate ?: 0.0,
    riskDistribution = riskDistribution.orEmpty().map { it.toDomain() },
    statusBreakdown = statusBreakdown.orEmpty().map { it.toDomain() },
    scoreDistribution = scoreDistribution.orEmpty().map { it.toDomain() }
)

fun SmeDiscoveryItemDto.toDomain(): SmeDiscoveryItem = SmeDiscoveryItem(
    id = id ?: 0,
    name = name.orEmpty(),
    industry = industry.orEmpty(),
    governorate = governorate.orEmpty(),
    status = status.orEmpty(),
    employeeCount = employeeCount,
    annualRevenue = annualRevenue,
    financialIdentityScore = financialIdentityScore ?: 0.0,
    esgScore = esgScore ?: 0.0,
    fundingReadinessScore = fundingReadinessScore ?: 0.0,
    matchScore = matchScore ?: 0.0
)

fun PortfolioCompanyDto.toDomain(): PortfolioCompany = PortfolioCompany(
    id = id ?: 0,
    name = name.orEmpty(),
    industry = industry.orEmpty(),
    governorate = governorate.orEmpty(),
    financialIdentityScore = financialIdentityScore ?: 0.0,
    esgScore = esgScore ?: 0.0,
    fundingReadinessScore = fundingReadinessScore ?: 0.0,
    riskCategory = riskCategory.orEmpty(),
    applicationStatus = applicationStatus,
    requestedAmount = requestedAmount ?: 0.0,
    approvedAmount = approvedAmount ?: 0.0
)

fun BankPortfolioDto.toDomain(): BankPortfolio = BankPortfolio(
    totalRequestedAmount = totalRequestedAmount ?: 0.0,
    totalApprovedAmount = totalApprovedAmount ?: 0.0,
    approvalRate = approvalRate ?: 0.0,
    activeSmes = activeSmes ?: 0,
    avgFinancialScore = avgFinancialScore ?: 0.0,
    avgEsgScore = avgEsgScore ?: 0.0,
    avgReadinessScore = avgReadinessScore ?: 0.0,
    riskDistribution = riskDistribution.orEmpty().map { it.toDomain() },
    companies = companies.orEmpty().map { it.toDomain() }
)

fun CreditMemoDto.toDomain(): CreditMemo = CreditMemo(
    reference = reference.orEmpty(),
    generatedAt = generatedAt.orEmpty(),
    company = CreditMemoCompanyInfo(
        id = company?.id ?: 0,
        name = company?.name.orEmpty(),
        registrationNumber = company?.registrationNumber.orEmpty(),
        industry = company?.industry.orEmpty(),
        governorate = company?.governorate.orEmpty(),
        employeeCount = company?.employeeCount,
        annualRevenue = company?.annualRevenue,
        verificationStatus = company?.verificationStatus.orEmpty(),
        fundingReadinessScore = company?.fundingReadinessScore ?: 0.0
    ),
    application = CreditMemoApplicationInfo(
        id = application?.id ?: 0,
        opportunityTitle = application?.opportunityTitle.orEmpty(),
        type = application?.type.orEmpty(),
        requestedAmount = application?.requestedAmount ?: 0.0,
        currency = application?.currency ?: "JOD",
        purpose = application?.purpose,
        status = application?.status.orEmpty(),
        aiRiskScore = application?.aiRiskScore ?: 0.0,
        submittedAt = application?.submittedAt
    ),
    financial = CreditMemoFinancial(
        revenue = financial?.revenue ?: 0.0,
        netProfit = financial?.netProfit ?: 0.0,
        totalAssets = financial?.totalAssets ?: 0.0,
        totalLiabilities = financial?.totalLiabilities ?: 0.0,
        equity = financial?.equity ?: 0.0,
        cashFlow = financial?.cashFlow ?: 0.0,
        ratios = financial?.ratios.orEmpty().map {
            FinancialRatio(
                name = it.name.orEmpty(),
                value = it.value ?: 0.0,
                benchmark = it.benchmark.orEmpty(),
                status = it.status.orEmpty()
            )
        },
        aiInsights = financial?.aiInsights.orEmpty()
    ),
    credit = CreditMemoCredit(
        creditScore = credit?.creditScore ?: 0.0,
        financialScore = credit?.financialScore ?: 0.0,
        riskCategory = credit?.riskCategory.orEmpty(),
        probabilityOfDefault = credit?.probabilityOfDefault ?: 0.0,
        lossGivenDefault = credit?.lossGivenDefault ?: 0.0,
        expectedLoss = credit?.expectedLoss ?: 0.0,
        fundingCapacityEstimate = credit?.fundingCapacityEstimate ?: 0.0
    ),
    esg = CreditMemoEsg(
        overallScore = esg?.overallScore ?: 0.0,
        environmentalScore = esg?.environmentalScore ?: 0.0,
        socialScore = esg?.socialScore ?: 0.0,
        governanceScore = esg?.governanceScore ?: 0.0,
        rating = esg?.rating.orEmpty(),
        industryPercentile = esg?.industryPercentile ?: 0.0
    ),
    strengths = strengths.orEmpty(),
    riskFactors = riskFactors.orEmpty().map {
        RiskFactor(
            category = it.category.orEmpty(),
            level = it.level.orEmpty(),
            detail = it.detail.orEmpty()
        )
    },
    recommendation = CreditMemoRecommendation(
        decision = recommendation?.decision.orEmpty(),
        confidence = recommendation?.confidence ?: 0.0,
        recommendedAmount = recommendation?.recommendedAmount ?: 0.0,
        tenorMonths = recommendation?.tenorMonths ?: 0,
        graceMonths = recommendation?.graceMonths ?: 0,
        interestRate = recommendation?.interestRate ?: 0.0,
        monthlyInstallment = recommendation?.monthlyInstallment ?: 0.0,
        totalCostOfFinance = recommendation?.totalCostOfFinance ?: 0.0,
        riskCategory = recommendation?.riskCategory.orEmpty()
    )
)

fun ProgramStatusRowDto.toDomain(): ProgramStatusRow = ProgramStatusRow(
    id = id ?: 0,
    name = name.orEmpty(),
    status = status.orEmpty(),
    appliedCount = appliedCount ?: 0,
    approvedCount = approvedCount ?: 0,
    maxBudget = maxBudget ?: 0.0,
    approvedAmount = approvedAmount ?: 0.0,
    budgetUtilization = budgetUtilization ?: 0.0
)

fun GovDashboardDto.toDomain(): GovDashboard = GovDashboard(
    activeProgrammes = activeProgrammes ?: 0,
    openApplications = openApplications ?: 0,
    approvedSmes = approvedSmes ?: 0,
    fundingDistributed = fundingDistributed ?: 0.0,
    remainingBudget = remainingBudget ?: 0.0,
    programmes = programmes.orEmpty().map { it.toDomain() },
    byGovernorate = byGovernorate.orEmpty().map { it.toDomain() },
    bySector = bySector.orEmpty().map { it.toDomain() }
)

fun GovImpactDto.toDomain(): GovImpact = GovImpact(
    smesSupported = smesSupported ?: 0,
    fundingDistributed = fundingDistributed ?: 0.0,
    jobsSupported = jobsSupported ?: 0,
    avgEsgScore = avgEsgScore ?: 0.0,
    womenLedCount = womenLedCount ?: 0,
    youthLedCount = youthLedCount ?: 0,
    governoratesReached = governoratesReached ?: 0,
    byGovernorate = byGovernorate.orEmpty().map {
        GovernorateImpact(
            governorate = it.governorate.orEmpty(),
            smes = it.smes ?: 0,
            funding = it.funding ?: 0.0,
            jobs = it.jobs ?: 0,
            womenLed = it.womenLed ?: 0,
            youthLed = it.youthLed ?: 0
        )
    },
    sectorDistribution = sectorDistribution.orEmpty().map { it.toDomain() },
    esgTrend = esgTrend.orEmpty().map { it.toDomain() },
    carbonReductionTrend = carbonReductionTrend.orEmpty().map { it.toDomain() }
)

fun FundingProgramDto.toDomain(): FundingProgram = FundingProgram(
    id = id ?: 0,
    name = name.orEmpty(),
    category = category.orEmpty(),
    fundingType = fundingType.orEmpty(),
    description = description.orEmpty(),
    objectives = objectives.orEmpty(),
    organization = organization.orEmpty(),
    department = department.orEmpty(),
    managerName = managerName.orEmpty(),
    managerEmail = managerEmail.orEmpty(),
    maxBudget = maxBudget ?: 0.0,
    minFunding = minFunding ?: 0.0,
    maxFunding = maxFunding ?: 0.0,
    maxBeneficiaries = maxBeneficiaries ?: 0,
    minBusinessAgeYears = minBusinessAgeYears ?: 0,
    maxEmployees = maxEmployees ?: 0,
    minRevenue = minRevenue ?: 0.0,
    womenOwned = womenOwned ?: false,
    youthOwned = youthOwned ?: false,
    startupsEligible = startupsEligible ?: false,
    industries = industries.orEmpty(),
    governorates = governorates.orEmpty(),
    requiredDocuments = requiredDocuments.orEmpty(),
    openDate = openDate,
    closeDate = closeDate,
    status = status.orEmpty().ifBlank { "draft" }
)

fun AdminUserDto.toDomain(): AdminUser = AdminUser(
    accountId = accountId ?: 0,
    email = email.orEmpty(),
    accountType = accountType.orEmpty(),
    accountStatus = accountStatus.orEmpty(),
    profileName = profileName,
    createdAt = createdAt.orEmpty()
)

fun AuditEntryDto.toDomain(): AuditEntry = AuditEntry(
    id = id ?: 0,
    accountId = accountId,
    action = action.orEmpty(),
    entityType = entityType.orEmpty(),
    entityId = entityId,
    detail = detail,
    timestamp = timestamp.orEmpty()
)

fun VerificationQueueItemDto.toDomain(): VerificationQueueItem = VerificationQueueItem(
    accountId = accountId ?: 0,
    email = email.orEmpty(),
    accountType = accountType.orEmpty(),
    profileName = profileName,
    submittedAt = submittedAt.orEmpty(),
    documents = documents.orEmpty().map { it.toDomain() },
    ownerIdMatch = ownerIdMatch.orEmpty().map { it.toDomain() },
    officerIdMatch = officerIdMatch.orEmpty().map { it.toDomain() }
)

fun IdMatchRowDto.toDomain(): IdMatchRow = IdMatchRow(
    field = field.orEmpty(),
    entered = entered.orEmpty(),
    extracted = extracted.orEmpty(),
    match = match ?: false
)

fun SystemStatusDto.toDomain(): SystemStatus = SystemStatus(
    databaseReachable = databaseReachable ?: false,
    startedAt = startedAt.orEmpty(),
    uptimeSeconds = (uptimeSeconds ?: 0.0).toLong(),
    counts = counts.orEmpty().mapValues { it.value.toInt() },
    lastAuditEventAt = lastAuditEventAt
)
