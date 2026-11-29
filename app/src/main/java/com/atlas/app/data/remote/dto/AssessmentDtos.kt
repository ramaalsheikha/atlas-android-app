package com.atlas.app.data.remote.dto

import com.atlas.app.domain.model.CarbonInput
import com.atlas.app.domain.model.CarbonRecord
import com.atlas.app.domain.model.EsgAssessment
import com.atlas.app.domain.model.EsgInput
import com.atlas.app.domain.model.FinancialDataStatus
import com.atlas.app.domain.model.FinancialIdentity
import com.atlas.app.domain.model.FinancialIdentityInput
import com.atlas.app.domain.model.FinancialSlot

data class FinancialIdentityDto(
    val id: Int?,
    val companyId: Int?,
    val overallScore: Double?,
    val creditScore: Double?,
    val liquidityScore: Double?,
    val solvencyScore: Double?,
    val profitabilityScore: Double?,
    val riskScore: Double?,
    val fundingReadiness: String?,
    val revenue: Double?,
    val netProfit: Double?,
    val totalAssets: Double?,
    val totalLiabilities: Double?,
    val cashFlow: Double?,
    val debtRatio: Double?,
    val currentRatio: Double?,
    val aiInsights: String?,
    val riskFlags: List<String>?,
    val status: String?,
    val createdAt: String?
)

data class GenerateFinancialIdentityDto(
    val revenue: Double,
    val netProfit: Double,
    val totalAssets: Double,
    val totalLiabilities: Double,
    val cashFlow: Double
)

data class FinancialSlotDto(
    val value: Double?,
    val source: String?,
    val documentId: Int?,
    val period: String?,
    val estimated: Boolean?
)

data class FinancialDataStatusDto(
    val revenue: FinancialSlotDto?,
    val netProfit: FinancialSlotDto?,
    val totalAssets: FinancialSlotDto?,
    val totalLiabilities: FinancialSlotDto?,
    val cashFlow: FinancialSlotDto?,
    val currentAssets: FinancialSlotDto?,
    val currentLiabilities: FinancialSlotDto?,
    val complete: Boolean?,
    val periodMismatch: List<String>?
)

data class EsgAssessmentDto(
    val id: Int?,
    val companyId: Int?,
    val overallScore: Double?,
    val environmentalScore: Double?,
    val socialScore: Double?,
    val governanceScore: Double?,
    val rating: String?,
    val renewableEnergyPct: Double?,
    val wasteRecyclingPct: Double?,
    val employeeDiversityPct: Double?,
    val boardIndependencePct: Double?,
    val antiCorruptionPolicy: Boolean?,
    val recommendations: String?,
    val industryPercentile: Double?,
    val createdAt: String?
)

data class CreateEsgAssessmentDto(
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

data class CarbonRecordDto(
    val id: Int?,
    val companyId: Int?,
    val year: Int?,
    val totalEmissions: Double?,
    val scope1Emissions: Double?,
    val scope2Emissions: Double?,
    val scope3Emissions: Double?,
    val netZeroTarget: Int?,
    val netZeroProgress: Double?,
    val reductionFromPriorYear: Double?,
    val offsetCredits: Double?,
    val recommendations: String?,
    val createdAt: String?
)

data class CreateCarbonRecordDto(
    val year: Int,
    val scope1Emissions: Double,
    val scope2Emissions: Double,
    val scope3Emissions: Double,
    val netZeroTarget: Int?
)

fun FinancialIdentityDto.toDomain(): FinancialIdentity = FinancialIdentity(
    id = id ?: 0,
    companyId = companyId ?: 0,
    overallScore = overallScore ?: 0.0,
    creditScore = creditScore ?: 0.0,
    liquidityScore = liquidityScore ?: 0.0,
    solvencyScore = solvencyScore ?: 0.0,
    profitabilityScore = profitabilityScore ?: 0.0,
    riskScore = riskScore ?: 0.0,
    fundingReadiness = fundingReadiness.orEmpty(),
    revenue = revenue ?: 0.0,
    netProfit = netProfit ?: 0.0,
    totalAssets = totalAssets ?: 0.0,
    totalLiabilities = totalLiabilities ?: 0.0,
    cashFlow = cashFlow ?: 0.0,
    debtRatio = debtRatio ?: 0.0,
    currentRatio = currentRatio ?: 0.0,
    aiInsights = aiInsights.orEmpty(),
    riskFlags = riskFlags.orEmpty(),
    createdAt = createdAt
)

fun FinancialSlotDto?.toDomain(): FinancialSlot = FinancialSlot(
    value = this?.value,
    source = this?.source,
    documentId = this?.documentId,
    period = this?.period,
    estimated = this?.estimated ?: false
)

fun FinancialDataStatusDto.toDomain(): FinancialDataStatus = FinancialDataStatus(
    revenue = revenue.toDomain(),
    netProfit = netProfit.toDomain(),
    totalAssets = totalAssets.toDomain(),
    totalLiabilities = totalLiabilities.toDomain(),
    cashFlow = cashFlow.toDomain(),
    currentAssets = currentAssets.toDomain(),
    currentLiabilities = currentLiabilities.toDomain(),
    complete = complete ?: false,
    periodMismatch = periodMismatch.orEmpty()
)

fun FinancialIdentityInput.toDto(): GenerateFinancialIdentityDto = GenerateFinancialIdentityDto(
    revenue = revenue,
    netProfit = netProfit,
    totalAssets = totalAssets,
    totalLiabilities = totalLiabilities,
    cashFlow = cashFlow
)

fun EsgAssessmentDto.toDomain(): EsgAssessment = EsgAssessment(
    id = id ?: 0,
    companyId = companyId ?: 0,
    overallScore = overallScore ?: 0.0,
    environmentalScore = environmentalScore ?: 0.0,
    socialScore = socialScore ?: 0.0,
    governanceScore = governanceScore ?: 0.0,
    rating = rating.orEmpty(),
    renewableEnergyPct = renewableEnergyPct,
    wasteRecyclingPct = wasteRecyclingPct,
    employeeDiversityPct = employeeDiversityPct,
    boardIndependencePct = boardIndependencePct,
    antiCorruptionPolicy = antiCorruptionPolicy ?: false,
    recommendations = recommendations.orEmpty(),
    industryPercentile = industryPercentile ?: 0.0,
    createdAt = createdAt
)

fun EsgInput.toDto(): CreateEsgAssessmentDto = CreateEsgAssessmentDto(
    renewableEnergyPct = renewableEnergyPct,
    wasteRecyclingPct = wasteRecyclingPct,
    waterUsageReduction = waterUsageReduction,
    employeeDiversityPct = employeeDiversityPct,
    employeeTrainingHours = employeeTrainingHours,
    communityInvestment = communityInvestment,
    boardIndependencePct = boardIndependencePct,
    antiCorruptionPolicy = antiCorruptionPolicy,
    transparencyReport = transparencyReport
)

fun CarbonRecordDto.toDomain(): CarbonRecord = CarbonRecord(
    id = id ?: 0,
    companyId = companyId ?: 0,
    year = year ?: 0,
    totalEmissions = totalEmissions ?: 0.0,
    scope1Emissions = scope1Emissions ?: 0.0,
    scope2Emissions = scope2Emissions ?: 0.0,
    scope3Emissions = scope3Emissions ?: 0.0,
    netZeroTarget = netZeroTarget ?: 0,
    netZeroProgress = netZeroProgress ?: 0.0,
    reductionFromPriorYear = reductionFromPriorYear,
    offsetCredits = offsetCredits,
    recommendations = recommendations.orEmpty(),
    createdAt = createdAt
)

fun CarbonInput.toDto(): CreateCarbonRecordDto = CreateCarbonRecordDto(
    year = year,
    scope1Emissions = scope1Emissions,
    scope2Emissions = scope2Emissions,
    scope3Emissions = scope3Emissions,
    netZeroTarget = netZeroTarget
)
