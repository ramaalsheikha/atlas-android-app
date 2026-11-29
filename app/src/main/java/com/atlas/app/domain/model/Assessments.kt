package com.atlas.app.domain.model

data class FinancialIdentity(
    val id: Int,
    val companyId: Int,
    val overallScore: Double,
    val creditScore: Double,
    val liquidityScore: Double,
    val solvencyScore: Double,
    val profitabilityScore: Double,
    val riskScore: Double,
    val fundingReadiness: String,
    val revenue: Double,
    val netProfit: Double,
    val totalAssets: Double,
    val totalLiabilities: Double,
    val cashFlow: Double,
    val debtRatio: Double,
    val currentRatio: Double,
    val aiInsights: String,
    val riskFlags: List<String> = emptyList(),
    val createdAt: String? = null
)

data class FinancialIdentityInput(
    val revenue: Double,
    val netProfit: Double,
    val totalAssets: Double,
    val totalLiabilities: Double,
    val cashFlow: Double
)

data class FinancialSlot(
    val value: Double?,
    val source: String?,
    val documentId: Int?,
    val period: String?,
    val estimated: Boolean
) {
    val filled: Boolean get() = value != null
}

data class FinancialDataStatus(
    val revenue: FinancialSlot,
    val netProfit: FinancialSlot,
    val totalAssets: FinancialSlot,
    val totalLiabilities: FinancialSlot,
    val cashFlow: FinancialSlot,
    val currentAssets: FinancialSlot,
    val currentLiabilities: FinancialSlot,
    val complete: Boolean,
    val periodMismatch: List<String>
) {
    val requiredSlots: List<FinancialSlot>
        get() = listOf(revenue, netProfit, totalAssets, totalLiabilities, cashFlow)

    val hasAnyData: Boolean
        get() = listOf(
            revenue, netProfit, totalAssets, totalLiabilities,
            cashFlow, currentAssets, currentLiabilities
        ).any { it.filled }
}

data class EsgAssessment(
    val id: Int,
    val companyId: Int,
    val overallScore: Double,
    val environmentalScore: Double,
    val socialScore: Double,
    val governanceScore: Double,
    val rating: String,
    val renewableEnergyPct: Double?,
    val wasteRecyclingPct: Double?,
    val employeeDiversityPct: Double?,
    val boardIndependencePct: Double?,
    val antiCorruptionPolicy: Boolean,
    val recommendations: String,
    val industryPercentile: Double,
    val createdAt: String?
)

data class EsgInput(
    val renewableEnergyPct: Double?,
    val wasteRecyclingPct: Double?,
    val waterUsageReduction: Double?,
    val employeeDiversityPct: Double?,
    val employeeTrainingHours: Double?,
    val communityInvestment: Double?,
    val boardIndependencePct: Double?,
    val antiCorruptionPolicy: Boolean,
    val transparencyReport: Boolean
)

data class CarbonRecord(
    val id: Int,
    val companyId: Int,
    val year: Int,
    val totalEmissions: Double,
    val scope1Emissions: Double,
    val scope2Emissions: Double,
    val scope3Emissions: Double,
    val netZeroTarget: Int,
    val netZeroProgress: Double,
    val reductionFromPriorYear: Double?,
    val offsetCredits: Double?,
    val recommendations: String,
    val createdAt: String?
)

data class CarbonInput(
    val year: Int,
    val scope1Emissions: Double,
    val scope2Emissions: Double,
    val scope3Emissions: Double,
    val netZeroTarget: Int?
)

object EsgRating {
    fun letter(score: Double?): String? = when {
        score == null -> null
        score >= 85.0 -> "AAA"
        score >= 75.0 -> "AA"
        score >= 65.0 -> "A"
        score >= 55.0 -> "BBB"
        score >= 45.0 -> "BB"
        score >= 35.0 -> "B"
        else -> "CCC"
    }
}
