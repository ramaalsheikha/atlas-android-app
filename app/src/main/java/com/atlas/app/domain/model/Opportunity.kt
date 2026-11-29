package com.atlas.app.domain.model

data class Opportunity(
    val id: String,
    val title: String,
    val provider: String,
    val type: String,
    val currency: String,
    val amountLabel: String,
    val applicantCount: Int,
    val description: String,
    val status: String,
    val deadline: String?
)

data class OpportunityDetail(
    val id: String,
    val title: String,
    val provider: String,
    val type: String,
    val currency: String,
    val amountLabel: String,
    val minRevenue: String,
    val eligibility: String,
    val industries: List<String>,
    val description: String?,
    val deadline: String?
)

data class MatchCriterion(
    val label: String,
    val met: Boolean
)

data class MatchedOpportunity(
    val id: String,
    val title: String,
    val provider: String,
    val type: String,
    val currency: String,
    val amountLabel: String,
    val applicantCount: Int,
    val matchLabel: String,
    val matchScore: Int,
    val criteria: List<MatchCriterion>,
    val approvalProbability: Int
)
