package com.atlas.app.data.remote.dto

import com.atlas.app.domain.model.DealActivity
import com.atlas.app.domain.model.DealFundingStatus
import com.atlas.app.domain.model.DealProvider
import com.atlas.app.domain.model.DealRoom
import com.atlas.app.domain.model.DealSignature
import com.atlas.app.domain.model.DealStatus
import com.atlas.app.domain.model.DealSummary

data class DealSummaryDto(
    val amount: Double?,
    val currency: String?,
    val fundingType: String?,
    val opportunityTitle: String?,
    val companyName: String?
)

data class DealProviderDto(
    val name: String?,
    val description: String?
)

data class DealSignatureDto(
    val party: String?,
    val signerName: String?,
    val organization: String?,
    val role: String?,
    val signedAt: String?
)

data class DealActivityDto(
    val actor: String?,
    val activity: String?,
    val createdAt: String?
)

data class DealRoomDto(
    val applicationId: Int?,
    val status: String?,
    val summary: DealSummaryDto?,
    val provider: DealProviderDto?,
    val agreementUrl: String?,
    val agreementFileName: String?,
    val signatures: List<DealSignatureDto>?,
    val activities: List<DealActivityDto>?,
    val fundingStatus: String?,
    val canUploadAgreement: Boolean?,
    val canProviderSign: Boolean?,
    val canSmeSign: Boolean?,
    val canComplete: Boolean?
)

fun DealRoomDto.toDomain(): DealRoom = DealRoom(
    applicationId = applicationId ?: 0,
    status = DealStatus.fromApi(status),
    summary = DealSummary(
        amount = summary?.amount ?: 0.0,
        currency = summary?.currency.orEmpty(),
        fundingType = summary?.fundingType.orEmpty(),
        opportunityTitle = summary?.opportunityTitle.orEmpty(),
        companyName = summary?.companyName.orEmpty()
    ),
    provider = DealProvider(
        name = provider?.name.orEmpty(),
        description = provider?.description.orEmpty()
    ),
    agreementUrl = agreementUrl?.takeIf { it.isNotBlank() },
    agreementFileName = agreementFileName?.takeIf { it.isNotBlank() },
    signatures = signatures.orEmpty().map {
        DealSignature(
            party = it.party.orEmpty(),
            signerName = it.signerName.orEmpty(),
            organization = it.organization.orEmpty(),
            role = it.role.orEmpty(),
            signedAt = it.signedAt.orEmpty()
        )
    },
    activities = activities.orEmpty().map {
        DealActivity(
            actor = it.actor.orEmpty(),
            activity = it.activity.orEmpty(),
            createdAt = it.createdAt.orEmpty()
        )
    },
    fundingStatus = DealFundingStatus.fromApi(fundingStatus),
    canSmeSign = canSmeSign ?: false
)
