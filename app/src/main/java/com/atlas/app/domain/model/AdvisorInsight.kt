package com.atlas.app.domain.model

enum class InsightType(val label: String) {
    OPPORTUNITY("Opportunity"),
    RISK("Risk Alert"),
    ACTION("Recommended Action"),
    ACHIEVEMENT("Achievement")
}

enum class InsightPriority(val label: String) {
    CRITICAL("Critical"),
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low")
}

enum class InsightAction {
    ESG,
    DOCUMENTS,
    FINANCIAL_IDENTITY,
    MARKETPLACE,
    READINESS
}

data class InsightSource(
    val docType: String,
    val documentId: Int?,
    val period: String?,
    val estimated: Boolean
)

data class AdvisorInsight(
    val id: String,
    val type: InsightType,
    val priority: InsightPriority,
    val title: String,
    val detail: String,
    val impact: String,
    val confidence: Int,
    val evidence: List<String>,
    val sources: List<InsightSource>,
    val actionLabel: String,
    val action: InsightAction
)
