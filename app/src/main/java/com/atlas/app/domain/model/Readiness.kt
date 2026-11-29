package com.atlas.app.domain.model

enum class ReadinessStatus(val label: String) {
    STRONG("Strong"),
    GOOD("Good"),
    NEEDS_WORK("Needs Work"),
    CRITICAL("Critical");

    companion object {
        fun fromApi(raw: String?): ReadinessStatus = when (raw) {
            "strong" -> STRONG
            "good" -> GOOD
            "needs_work" -> NEEDS_WORK
            "critical" -> CRITICAL
            else -> NEEDS_WORK
        }
    }
}

enum class ChecklistImpact(val label: String) {
    HIGH("high"),
    MEDIUM("medium"),
    LOW("low")
}

data class ChecklistItem(
    val label: String,
    val met: Boolean,
    val impact: ChecklistImpact
)

enum class ReadinessAction {
    FINANCIAL_IDENTITY,
    DOCUMENTS,
    PROFILE,
    ESG
}

data class ReadinessCategory(
    val id: String,
    val label: String,
    val score: Int,
    val maxScore: Int,
    val status: ReadinessStatus,
    val items: List<ChecklistItem>,
    val insight: String,
    val actionLabel: String,
    val action: ReadinessAction
)

data class ReadinessReport(
    val overallScore: Int,
    val tierLabel: String,
    val headline: String,
    val categories: List<ReadinessCategory>
)

data class ReadinessCheck(
    val key: String,
    val met: Boolean
)

data class ReadinessBreakdownCategory(
    val key: String,
    val score: Double,
    val maxScore: Double,
    val status: ReadinessStatus,
    val checks: List<ReadinessCheck>
)

data class ReadinessBreakdown(
    val overallScore: Int,
    val projectedScore: Int,
    val tier: String,
    val categories: List<ReadinessBreakdownCategory>
)

data class CompositeRisk(
    val companyId: Int,
    val compositeRiskScore: Double,
    val financialRisk: Double,
    val operationalRisk: Double,
    val complianceRisk: Double,
    val marketRisk: Double,
    val riskBand: String,
    val triggers: List<String>
)
