package com.atlas.app.domain.model

data class AppConfig(
    val aiEnabled: Boolean,
    val aiReady: Boolean
)

enum class ExtractionStatus {
    PROCESSING,
    PENDING_REVIEW,
    CONFIRMED,
    FAILED,
    UNKNOWN;

    companion object {
        fun fromApi(raw: String?): ExtractionStatus = when (raw) {
            "processing" -> PROCESSING
            "pending_review" -> PENDING_REVIEW
            "confirmed" -> CONFIRMED
            "failed" -> FAILED
            else -> UNKNOWN
        }
    }
}

enum class ExtractionFieldFlag {
    VERIFIED,
    UNVERIFIED,
    MISSING,
    NONE;

    companion object {
        fun fromApi(raw: String?): ExtractionFieldFlag = when (raw) {
            "verified" -> VERIFIED
            "unverified" -> UNVERIFIED
            "null" -> MISSING
            else -> NONE
        }
    }
}

enum class ExtractionFailureKind {
    LOW_OCR_QUALITY,
    CLASSIFY_UNCERTAIN,
    GENERIC
}

sealed interface ExtractionFieldValue {
    data class TextValue(val value: String) : ExtractionFieldValue
    data class NumberValue(val value: Double, val literal: String) : ExtractionFieldValue
    data class ListValue(val values: List<String>) : ExtractionFieldValue
    data object NullValue : ExtractionFieldValue

    val displayText: String
        get() = when (this) {
            is TextValue -> value
            is NumberValue -> literal
            is ListValue -> values.joinToString(", ")
            NullValue -> ""
        }
}

data class Extraction(
    val id: Int,
    val documentId: Int,
    val status: ExtractionStatus,
    val docType: String?,
    val schemaVersion: Int?,
    val fields: Map<String, ExtractionFieldValue>,
    val fieldFlags: Map<String, ExtractionFieldFlag>,
    val warnings: List<String>,
    val confirmedFields: Map<String, ExtractionFieldValue>,
    val ocrConfidence: Double?,
    val compositeConfidence: Double? = null,
    val queuePosition: Int?,
    val error: String?,
    val confirmedAt: String?,
    val createdAt: String?
) {
    val failureKind: ExtractionFailureKind
        get() = when {
            error.orEmpty().startsWith("LOW_OCR_QUALITY") -> ExtractionFailureKind.LOW_OCR_QUALITY
            error.orEmpty().startsWith("CLASSIFY_UNCERTAIN") -> ExtractionFailureKind.CLASSIFY_UNCERTAIN
            else -> ExtractionFailureKind.GENERIC
        }
}
