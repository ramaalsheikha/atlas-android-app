package com.atlas.app.domain.model

enum class DealStatus {
    AWAITING_AGREEMENT,
    AGREEMENT_UPLOADED,
    PROVIDER_SIGNED,
    SIGNED,
    COMPLETED,
    UNKNOWN;

    companion object {
        fun fromApi(value: String?): DealStatus = when (value?.lowercase()) {
            "awaiting_agreement" -> AWAITING_AGREEMENT
            "agreement_uploaded" -> AGREEMENT_UPLOADED
            "provider_signed" -> PROVIDER_SIGNED
            "signed" -> SIGNED
            "completed" -> COMPLETED
            else -> UNKNOWN
        }
    }
}

enum class DealFundingStatus {
    PENDING_SIGNATURES,
    AWAITING_TRANSFER,
    FUNDS_TRANSFERRED,
    UNKNOWN;

    companion object {
        fun fromApi(value: String?): DealFundingStatus = when (value?.lowercase()) {
            "pending_signatures" -> PENDING_SIGNATURES
            "awaiting_transfer" -> AWAITING_TRANSFER
            "funds_transferred" -> FUNDS_TRANSFERRED
            else -> UNKNOWN
        }
    }
}

data class DealSummary(
    val amount: Double,
    val currency: String,
    val fundingType: String,
    val opportunityTitle: String,
    val companyName: String
)

data class DealProvider(
    val name: String,
    val description: String
)

data class DealSignature(
    val party: String,
    val signerName: String,
    val organization: String,
    val role: String,
    val signedAt: String
)

data class DealActivity(
    val actor: String,
    val activity: String,
    val createdAt: String
)

data class DealRoom(
    val applicationId: Int,
    val status: DealStatus,
    val summary: DealSummary,
    val provider: DealProvider,
    val agreementUrl: String?,
    val agreementFileName: String?,
    val signatures: List<DealSignature>,
    val activities: List<DealActivity>,
    val fundingStatus: DealFundingStatus,
    val canSmeSign: Boolean
)
