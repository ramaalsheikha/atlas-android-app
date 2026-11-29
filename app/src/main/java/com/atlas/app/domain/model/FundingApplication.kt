package com.atlas.app.domain.model

enum class ApplicationStatus(val label: String) {
    DRAFT("Draft"),
    SUBMITTED("Submitted"),
    UNDER_REVIEW("Under Review"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    DISBURSED("Disbursed"),
    UNKNOWN("Pending");

    companion object {
        fun fromApi(value: String?): ApplicationStatus = when (value?.lowercase()?.replace(" ", "_")) {
            "draft" -> DRAFT
            "submitted" -> SUBMITTED
            "under_review", "underreview" -> UNDER_REVIEW
            "approved" -> APPROVED
            "rejected" -> REJECTED
            "disbursed" -> DISBURSED
            else -> UNKNOWN
        }
    }
}

data class FundingApplication(
    val id: String,
    val opportunityId: String,
    val opportunityTitle: String,
    val provider: String,
    val amountLabel: String,
    val status: ApplicationStatus,
    val submittedAt: String?
)
