package com.atlas.app.domain.model

data class PlatformOverview(
    val totalCompanies: Int,
    val verifiedCompanies: Int,
    val totalApplications: Int,
    val approvedApplications: Int,
    val totalFundingDisbursed: Double,
    val avgFinancialScore: Double,
    val avgEsgScore: Double,
    val avgCarbonFootprint: Double,
    val activeOpportunities: Int,
    val approvalRate: Double,
    val avgTimeToFunding: Double
)

data class FundingTrendPoint(
    val month: String,
    val approved: Double,
    val disbursed: Double,
    val applications: Int
)

data class ScoreBucket(
    val range: String,
    val count: Int
)

data class RiskBucket(
    val level: String,
    val range: String,
    val count: Int,
    val pct: Double
)

data class StatusCount(
    val status: String,
    val count: Int
)

data class NameCount(
    val name: String,
    val count: Int
)

data class TrendPoint(
    val period: String,
    val value: Double
)

data class BankDashboard(
    val pendingReviewCount: Int,
    val activeProgrammesCount: Int,
    val approvalRate: Double,
    val riskDistribution: List<RiskBucket>,
    val statusBreakdown: List<StatusCount>,
    val scoreDistribution: List<ScoreBucket>
)

data class SmeDiscoveryItem(
    val id: Int,
    val name: String,
    val industry: String,
    val governorate: String,
    val status: String,
    val employeeCount: Int?,
    val annualRevenue: Double?,
    val financialIdentityScore: Double,
    val esgScore: Double,
    val fundingReadinessScore: Double,
    val matchScore: Double
)

data class PortfolioCompany(
    val id: Int,
    val name: String,
    val industry: String,
    val governorate: String,
    val financialIdentityScore: Double,
    val esgScore: Double,
    val fundingReadinessScore: Double,
    val riskCategory: String,
    val applicationStatus: String?,
    val requestedAmount: Double,
    val approvedAmount: Double
)

data class BankPortfolio(
    val totalRequestedAmount: Double,
    val totalApprovedAmount: Double,
    val approvalRate: Double,
    val activeSmes: Int,
    val avgFinancialScore: Double,
    val avgEsgScore: Double,
    val avgReadinessScore: Double,
    val riskDistribution: List<RiskBucket>,
    val companies: List<PortfolioCompany>
)

data class CreditMemoCompanyInfo(
    val id: Int,
    val name: String,
    val registrationNumber: String,
    val industry: String,
    val governorate: String,
    val employeeCount: Int?,
    val annualRevenue: Double?,
    val verificationStatus: String,
    val fundingReadinessScore: Double
)

data class CreditMemoApplicationInfo(
    val id: Int,
    val opportunityTitle: String,
    val type: String,
    val requestedAmount: Double,
    val currency: String,
    val purpose: String?,
    val status: String,
    val aiRiskScore: Double,
    val submittedAt: String?
)

data class FinancialRatio(
    val name: String,
    val value: Double,
    val benchmark: String,
    val status: String
)

data class CreditMemoFinancial(
    val revenue: Double,
    val netProfit: Double,
    val totalAssets: Double,
    val totalLiabilities: Double,
    val equity: Double,
    val cashFlow: Double,
    val ratios: List<FinancialRatio>,
    val aiInsights: String
)

data class CreditMemoCredit(
    val creditScore: Double,
    val financialScore: Double,
    val riskCategory: String,
    val probabilityOfDefault: Double,
    val lossGivenDefault: Double,
    val expectedLoss: Double,
    val fundingCapacityEstimate: Double
)

data class CreditMemoEsg(
    val overallScore: Double,
    val environmentalScore: Double,
    val socialScore: Double,
    val governanceScore: Double,
    val rating: String,
    val industryPercentile: Double
)

data class RiskFactor(
    val category: String,
    val level: String,
    val detail: String
)

data class CreditMemoRecommendation(
    val decision: String,
    val confidence: Double,
    val recommendedAmount: Double,
    val tenorMonths: Int,
    val graceMonths: Int,
    val interestRate: Double,
    val monthlyInstallment: Double,
    val totalCostOfFinance: Double,
    val riskCategory: String
)

data class CreditMemo(
    val reference: String,
    val generatedAt: String,
    val company: CreditMemoCompanyInfo,
    val application: CreditMemoApplicationInfo,
    val financial: CreditMemoFinancial,
    val credit: CreditMemoCredit,
    val esg: CreditMemoEsg,
    val strengths: List<String>,
    val riskFactors: List<RiskFactor>,
    val recommendation: CreditMemoRecommendation
)

data class ProgramStatusRow(
    val id: Int,
    val name: String,
    val status: String,
    val appliedCount: Int,
    val approvedCount: Int,
    val maxBudget: Double,
    val approvedAmount: Double,
    val budgetUtilization: Double
)

data class GovDashboard(
    val activeProgrammes: Int,
    val openApplications: Int,
    val approvedSmes: Int,
    val fundingDistributed: Double,
    val remainingBudget: Double,
    val programmes: List<ProgramStatusRow>,
    val byGovernorate: List<NameCount>,
    val bySector: List<NameCount>
)

data class GovernorateImpact(
    val governorate: String,
    val smes: Int,
    val funding: Double,
    val jobs: Int,
    val womenLed: Int,
    val youthLed: Int
)

data class GovImpact(
    val smesSupported: Int,
    val fundingDistributed: Double,
    val jobsSupported: Int,
    val avgEsgScore: Double,
    val womenLedCount: Int,
    val youthLedCount: Int,
    val governoratesReached: Int,
    val byGovernorate: List<GovernorateImpact>,
    val sectorDistribution: List<NameCount>,
    val esgTrend: List<TrendPoint>,
    val carbonReductionTrend: List<TrendPoint>
)

data class FundingProgram(
    val id: Int,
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
    val womenOwned: Boolean,
    val youthOwned: Boolean,
    val startupsEligible: Boolean,
    val industries: String,
    val governorates: String,
    val requiredDocuments: String,
    val openDate: String?,
    val closeDate: String?,
    val status: String
)

data class ProviderApplication(
    val id: Int,
    val companyId: Int,
    val companyName: String,
    val opportunityTitle: String,
    val type: String,
    val requestedAmount: Double,
    val currency: String,
    val purpose: String?,
    val status: ApplicationStatus,
    val aiRiskScore: Double?,
    val reviewNotes: String?,
    val approvedAmount: Double?,
    val submittedAt: String?
)

data class AdminUser(
    val accountId: Int,
    val email: String,
    val accountType: String,
    val accountStatus: String,
    val profileName: String?,
    val createdAt: String
)

data class AuditEntry(
    val id: Int,
    val accountId: Int?,
    val action: String,
    val entityType: String,
    val entityId: Int?,
    val detail: String?,
    val timestamp: String
)

data class IdMatchRow(
    val field: String,
    val entered: String,
    val extracted: String,
    val match: Boolean
)

data class VerificationQueueItem(
    val accountId: Int,
    val email: String,
    val accountType: String,
    val profileName: String?,
    val submittedAt: String,
    val documents: List<DocumentItem>,
    val ownerIdMatch: List<IdMatchRow>,
    val officerIdMatch: List<IdMatchRow>
)

data class SystemStatus(
    val databaseReachable: Boolean,
    val startedAt: String,
    val uptimeSeconds: Long,
    val counts: Map<String, Int>,
    val lastAuditEventAt: String?
)
