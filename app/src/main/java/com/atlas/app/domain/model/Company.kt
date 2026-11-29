package com.atlas.app.domain.model

data class Company(
    val id: Int,
    val accountId: Int,
    val name: String,
    val registrationNumber: String,
    val industry: String,
    val sector: String,
    val country: String,
    val governorate: String,
    val companyType: String,
    val foundedYear: Int?,
    val employeeCount: Int?,
    val annualRevenue: Double?,
    val website: String,
    val description: String,
    val womenLed: Boolean?,
    val youthLed: Boolean?,
    val status: String,
    val fundingReadinessScore: Double?,
    val financialIdentityScore: Double?,
    val esgScore: Double?,
    val phone: String,
    val address: String
) {
    val isVerified: Boolean get() = status == "verified"
}

data class CompanySummary(
    val companyId: Int,
    val financialIdentityScore: Double?,
    val fundingReadinessScore: Double?,
    val esgScore: Double?,
    val carbonFootprint: Double?,
    val activeApplications: Int,
    val matchedOpportunities: Int,
    val pendingDocuments: Int,
    val recentActivity: List<ActivityItem>,
    val readinessBreakdown: ReadinessBreakdown? = null,
    val compositeRisk: CompositeRisk? = null
)

data class ActivityItem(
    val id: Int,
    val type: String,
    val description: String,
    val createdAt: String?
)
