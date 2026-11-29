package com.atlas.app.domain.model

data class NotificationItem(
    val id: Int,
    val title: String,
    val message: String,
    val type: String,
    val read: Boolean,
    val createdAt: String?
)

data class DocumentItem(
    val id: Int,
    val name: String,
    val type: String,
    val status: DocumentStatus,
    val extractionStatus: ExtractionStatus,
    val fileUrl: String,
    val fileSize: Long?,
    val verifiedAt: String?,
    val createdAt: String?
)

enum class DocumentStatus(val label: String) {
    PENDING("Processing"),
    VERIFIED("Verified"),
    REJECTED("Rejected"),
    UNKNOWN("Pending");

    companion object {
        fun fromApi(value: String?): DocumentStatus = when (value?.lowercase()) {
            "pending" -> PENDING
            "verified" -> VERIFIED
            "rejected" -> REJECTED
            else -> UNKNOWN
        }
    }
}
