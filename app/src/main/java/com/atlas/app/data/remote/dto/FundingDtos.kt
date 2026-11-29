package com.atlas.app.data.remote.dto

import com.atlas.app.domain.model.ApplicationStatus
import com.atlas.app.domain.model.FundingApplication
import com.atlas.app.domain.model.MatchCriterion
import com.atlas.app.domain.model.MatchedOpportunity
import com.atlas.app.domain.model.Opportunity
import com.atlas.app.domain.model.OpportunityDetail

data class OpportunityDto(
    val id: String?,
    val title: String?,
    val provider: String?,
    val type: String?,
    val currency: String?,
    val amountLabel: String?,
    val applicantCount: Int?,
    val description: String?,
    val status: String?,
    val deadline: String?
)

data class OpportunityDetailDto(
    val id: String?,
    val title: String?,
    val provider: String?,
    val type: String?,
    val currency: String?,
    val amountLabel: String?,
    val minRevenue: String?,
    val eligibility: String?,
    val industries: List<String>?,
    val description: String?,
    val deadline: String?
)

data class MatchCriterionDto(
    val label: String?,
    val met: Boolean?
)

data class MatchedOpportunityDto(
    val id: String?,
    val title: String?,
    val provider: String?,
    val type: String?,
    val currency: String?,
    val amountLabel: String?,
    val applicantCount: Int?,
    val matchLabel: String?,
    val matchScore: Int?,
    val criteria: List<MatchCriterionDto>?,
    val approvalProbability: Int?
)

data class ApplicationDto(
    val id: Int?,
    val opportunityId: Int?,
    val opportunityTitle: String?,
    val companyName: String?,
    val type: String?,
    val requestedAmount: Double?,
    val currency: String?,
    val status: String?,
    val submittedAt: String?,
    val createdAt: String?
)

data class CreateApplicationDto(
    val opportunityId: String
)

fun OpportunityDto.toDomain(): Opportunity = Opportunity(
    id = id.orEmpty(),
    title = title.orEmpty(),
    provider = provider.orEmpty(),
    type = type.orEmpty(),
    currency = currency.orEmpty(),
    amountLabel = amountLabel.orEmpty(),
    applicantCount = applicantCount ?: 0,
    description = description.orEmpty(),
    status = status.orEmpty(),
    deadline = deadline
)

fun OpportunityDetailDto.toDomain(): OpportunityDetail = OpportunityDetail(
    id = id.orEmpty(),
    title = title.orEmpty(),
    provider = provider.orEmpty(),
    type = type.orEmpty(),
    currency = currency.orEmpty(),
    amountLabel = amountLabel.orEmpty(),
    minRevenue = minRevenue.orEmpty(),
    eligibility = eligibility.orEmpty(),
    industries = industries.orEmpty(),
    description = description,
    deadline = deadline
)

fun MatchedOpportunityDto.toDomain(): MatchedOpportunity = MatchedOpportunity(
    id = id.orEmpty(),
    title = title.orEmpty(),
    provider = provider.orEmpty(),
    type = type.orEmpty(),
    currency = currency.orEmpty(),
    amountLabel = amountLabel.orEmpty(),
    applicantCount = applicantCount ?: 0,
    matchLabel = matchLabel.orEmpty(),
    matchScore = matchScore ?: 0,
    criteria = criteria.orEmpty().map { MatchCriterion(it.label.orEmpty(), it.met ?: false) },
    approvalProbability = approvalProbability ?: 0
)

fun ApplicationDto.toDomain(): FundingApplication = FundingApplication(
    id = id?.toString().orEmpty(),
    opportunityId = opportunityId?.toString().orEmpty(),
    opportunityTitle = opportunityTitle.orEmpty(),
    provider = type.orEmpty().replace('_', ' ').replaceFirstChar { it.uppercase() },
    amountLabel = requestedAmount
        ?.let { "${currency ?: "JOD"} ${String.format(java.util.Locale.US, "%,.0f", it)}" }
        .orEmpty(),
    status = ApplicationStatus.fromApi(status),
    submittedAt = submittedAt ?: createdAt
)
