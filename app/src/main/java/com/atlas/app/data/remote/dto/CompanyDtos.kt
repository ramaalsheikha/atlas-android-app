package com.atlas.app.data.remote.dto

import com.atlas.app.domain.model.ActivityItem
import com.atlas.app.domain.model.Company
import com.atlas.app.domain.model.CompanySummary
import com.atlas.app.domain.model.CompositeRisk
import com.atlas.app.domain.model.DocumentItem
import com.atlas.app.domain.model.DocumentStatus
import com.atlas.app.domain.model.ExtractionStatus
import com.atlas.app.domain.model.NotificationItem
import com.atlas.app.domain.model.ReadinessBreakdown
import com.atlas.app.domain.model.ReadinessBreakdownCategory
import com.atlas.app.domain.model.ReadinessCheck
import com.atlas.app.domain.model.ReadinessStatus

data class CompanyDto(
    val id: Int?,
    val accountId: Int?,
    val name: String?,
    val registrationNumber: String?,
    val industry: String?,
    val sector: String?,
    val country: String?,
    val governorate: String?,
    val companyType: String?,
    val foundedYear: Int?,
    val employeeCount: Int?,
    val annualRevenue: Double?,
    val website: String?,
    val description: String?,
    val womenLed: Boolean?,
    val youthLed: Boolean?,
    val status: String?,
    val fundingReadinessScore: Double?,
    val financialIdentityScore: Double?,
    val esgScore: Double?,
    val phone: String?,
    val address: String?
)

data class CompanySummaryDto(
    val companyId: Int?,
    val financialIdentityScore: Double?,
    val fundingReadinessScore: Double?,
    val esgScore: Double?,
    val carbonFootprint: Double?,
    val activeApplications: Int?,
    val matchedOpportunities: Int?,
    val pendingDocuments: Int?,
    val recentActivity: List<ActivityItemDto>?,
    val readinessBreakdown: ReadinessBreakdownDto?,
    val compositeRisk: CompositeRiskDto?
)

data class ReadinessBreakdownDto(
    val overallScore: Int?,
    val projectedScore: Int?,
    val tier: String?,
    val categories: List<ReadinessCategoryDto>?
)

data class ReadinessCategoryDto(
    val key: String?,
    val score: Double?,
    val maxScore: Double?,
    val status: String?,
    val checks: List<ReadinessCheckDto>?
)

data class ReadinessCheckDto(
    val key: String?,
    val met: Boolean?
)

data class CompositeRiskDto(
    val companyId: Int?,
    val compositeRiskScore: Double?,
    val financialRisk: Double?,
    val operationalRisk: Double?,
    val complianceRisk: Double?,
    val marketRisk: Double?,
    val riskBand: String?,
    val triggers: List<String>?
)

data class ActivityItemDto(
    val id: Int?,
    val type: String?,
    val description: String?,
    val createdAt: String?
)

data class DocumentDto(
    val id: Int?,
    val accountId: Int?,
    val companyId: Int?,
    val name: String?,
    val type: String?,
    val status: String?,
    val extractionStatus: String?,
    val fileUrl: String?,
    val fileSize: Long?,
    val verifiedAt: String?,
    val createdAt: String?
)

data class PagedResultDto<T>(
    val items: List<T>?,
    val total: Int?,
    val page: Int?,
    val pageSize: Int?
)

data class NotificationDto(
    val id: Int?,
    val title: String?,
    val message: String?,
    val type: String?,
    val read: Boolean?,
    val relatedEntityType: String?,
    val relatedEntityId: Int?,
    val createdAt: String?
)

data class MarkNotificationReadDto(
    val read: Boolean = true
)

fun CompanyDto.toDomain(): Company = Company(
    id = id ?: 0,
    accountId = accountId ?: 0,
    name = name.orEmpty(),
    registrationNumber = registrationNumber.orEmpty(),
    industry = industry.orEmpty(),
    sector = sector.orEmpty(),
    country = country.orEmpty(),
    governorate = governorate.orEmpty(),
    companyType = companyType.orEmpty(),
    foundedYear = foundedYear,
    employeeCount = employeeCount,
    annualRevenue = annualRevenue,
    website = website.orEmpty(),
    description = description.orEmpty(),
    womenLed = womenLed,
    youthLed = youthLed,
    status = status.orEmpty(),
    fundingReadinessScore = fundingReadinessScore,
    financialIdentityScore = financialIdentityScore,
    esgScore = esgScore,
    phone = phone.orEmpty(),
    address = address.orEmpty()
)

fun CompanySummaryDto.toDomain(): CompanySummary = CompanySummary(
    companyId = companyId ?: 0,
    financialIdentityScore = financialIdentityScore,
    fundingReadinessScore = fundingReadinessScore,
    esgScore = esgScore,
    carbonFootprint = carbonFootprint,
    activeApplications = activeApplications ?: 0,
    matchedOpportunities = matchedOpportunities ?: 0,
    pendingDocuments = pendingDocuments ?: 0,
    recentActivity = recentActivity.orEmpty().map { it.toDomain() },
    readinessBreakdown = readinessBreakdown?.toDomain(),
    compositeRisk = compositeRisk?.toDomain()
)

fun ReadinessBreakdownDto.toDomain(): ReadinessBreakdown = ReadinessBreakdown(
    overallScore = overallScore ?: 0,
    projectedScore = projectedScore ?: 0,
    tier = tier.orEmpty(),
    categories = categories.orEmpty().map { it.toDomain() }
)

fun ReadinessCategoryDto.toDomain(): ReadinessBreakdownCategory = ReadinessBreakdownCategory(
    key = key.orEmpty(),
    score = score ?: 0.0,
    maxScore = maxScore ?: 0.0,
    status = ReadinessStatus.fromApi(status),
    checks = checks.orEmpty().map { ReadinessCheck(key = it.key.orEmpty(), met = it.met ?: false) }
)

fun CompositeRiskDto.toDomain(): CompositeRisk = CompositeRisk(
    companyId = companyId ?: 0,
    compositeRiskScore = compositeRiskScore ?: 0.0,
    financialRisk = financialRisk ?: 0.0,
    operationalRisk = operationalRisk ?: 0.0,
    complianceRisk = complianceRisk ?: 0.0,
    marketRisk = marketRisk ?: 0.0,
    riskBand = riskBand.orEmpty(),
    triggers = triggers.orEmpty()
)

fun ActivityItemDto.toDomain(): ActivityItem = ActivityItem(
    id = id ?: 0,
    type = type.orEmpty(),
    description = description.orEmpty(),
    createdAt = createdAt
)

fun DocumentDto.toDomain(): DocumentItem = DocumentItem(
    id = id ?: 0,
    name = name.orEmpty(),
    type = type.orEmpty(),
    status = DocumentStatus.fromApi(status),
    extractionStatus = ExtractionStatus.fromApi(extractionStatus),
    fileUrl = fileUrl.orEmpty(),
    fileSize = fileSize,
    verifiedAt = verifiedAt,
    createdAt = createdAt
)

fun NotificationDto.toDomain(): NotificationItem = NotificationItem(
    id = id ?: 0,
    title = title.orEmpty(),
    message = message.orEmpty(),
    type = type.orEmpty(),
    read = read ?: false,
    createdAt = createdAt
)
