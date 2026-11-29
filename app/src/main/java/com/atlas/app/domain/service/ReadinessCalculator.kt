package com.atlas.app.domain.service

import com.atlas.app.R
import com.atlas.app.domain.model.ChecklistImpact
import com.atlas.app.domain.model.ChecklistItem
import com.atlas.app.domain.model.Company
import com.atlas.app.domain.model.CompanySummary
import com.atlas.app.domain.model.DocumentItem
import com.atlas.app.domain.model.DocumentStatus
import com.atlas.app.domain.model.EsgAssessment
import com.atlas.app.domain.model.FinancialIdentity
import com.atlas.app.domain.model.ReadinessAction
import com.atlas.app.domain.model.ReadinessBreakdown
import com.atlas.app.domain.model.ReadinessBreakdownCategory
import com.atlas.app.domain.model.ReadinessCategory
import com.atlas.app.domain.model.ReadinessReport
import com.atlas.app.domain.model.ReadinessStatus
import java.util.Calendar
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object ReadinessCalculator {

    fun build(
        company: Company,
        summary: CompanySummary?,
        financialIdentity: FinancialIdentity?,
        esg: EsgAssessment?,
        documents: List<DocumentItem>,
        strings: EngineStrings,
        currentYear: Int = Calendar.getInstance().get(Calendar.YEAR)
    ): ReadinessReport {
        val financialScore = summary?.financialIdentityScore ?: 0.0
        val fundingReadiness = summary?.fundingReadinessScore ?: 0.0
        val esgScore = summary?.esgScore ?: 0.0
        val verifiedDocs = documents.count { it.status == DocumentStatus.VERIFIED }
        val totalDocs = max(documents.size, 4)
        val docPct = ((verifiedDocs.toDouble() / totalDocs) * 100).roundToInt()
        val verified = company.isVerified

        val overallScore = (
            financialScore * 0.3 +
                fundingReadiness * 0.25 +
                esgScore * 0.2 +
                docPct * 0.15 +
                (if (verified) 100.0 else 50.0) * 0.1
            ).roundToInt()

        val categories = listOf(
            financialHealth(financialScore, financialIdentity, verifiedDocs, documents, strings),
            documentation(verifiedDocs, totalDocs, docPct, strings),
            businessStability(company, currentYear, strings),
            creditQuality(financialIdentity, strings),
            esgReadiness(esg, strings),
            compliance(verified, strings)
        )

        return ReadinessReport(
            overallScore = overallScore,
            tierLabel = tierLabel(overallScore, strings),
            headline = headline(overallScore, strings),
            categories = categories
        )
    }

    fun fromApi(
        breakdown: ReadinessBreakdown,
        company: Company,
        summary: CompanySummary?,
        financialIdentity: FinancialIdentity?,
        esg: EsgAssessment?,
        documents: List<DocumentItem>,
        strings: EngineStrings,
        currentYear: Int = Calendar.getInstance().get(Calendar.YEAR)
    ): ReadinessReport = ReadinessReport(
        overallScore = breakdown.overallScore,
        tierLabel = tierFromApi(breakdown.tier, breakdown.overallScore, strings),
        headline = headline(breakdown.overallScore, strings),
        categories = breakdown.categories.map { category ->
            apiCategory(category, company, summary, financialIdentity, esg, documents, currentYear, strings)
        }
    )

    private fun tierFromApi(tier: String, overallScore: Int, strings: EngineStrings): String = when (tier) {
        "excellent" -> strings.get(R.string.readiness_tier_excellent)
        "high" -> strings.get(R.string.readiness_tier_high)
        "medium" -> strings.get(R.string.readiness_tier_medium)
        "low" -> strings.get(R.string.readiness_tier_low)
        else -> tierLabel(overallScore, strings)
    }

    private fun apiCategory(
        category: ReadinessBreakdownCategory,
        company: Company,
        summary: CompanySummary?,
        financialIdentity: FinancialIdentity?,
        esg: EsgAssessment?,
        documents: List<DocumentItem>,
        currentYear: Int,
        strings: EngineStrings
    ): ReadinessCategory {
        val verifiedDocs = documents.count { it.status == DocumentStatus.VERIFIED }
        val totalDocs = max(documents.size, 4)
        val financialScore = summary?.financialIdentityScore ?: financialIdentity?.overallScore ?: 0.0
        val yearsOperating = company.foundedYear?.let { max(currentYear - it, 0) }
        return ReadinessCategory(
            id = category.key,
            label = categoryLabel(category.key, strings),
            score = category.score.roundToInt(),
            maxScore = category.maxScore.roundToInt(),
            status = category.status,
            items = category.checks.map { check ->
                ChecklistItem(
                    label = checkLabel(check.key, strings),
                    met = check.met,
                    impact = checkImpact(check.key)
                )
            },
            insight = when (category.key) {
                "financial" -> if (financialIdentity == null) {
                    strings.get(R.string.readiness_insight_fi_missing)
                } else {
                    strings.get(R.string.readiness_insight_fi, financialScore.roundToInt().toString())
                }
                "documentation" -> strings.get(
                    R.string.readiness_insight_docs,
                    verifiedDocs.toString(),
                    totalDocs.toString(),
                    (3 - min(verifiedDocs, 3)).toString()
                )
                "business" -> if (yearsOperating != null) {
                    strings.get(R.string.readiness_insight_stability, yearsOperating.toString())
                } else {
                    strings.get(R.string.readiness_insight_stability_missing)
                }
                "credit" -> if (financialIdentity == null) {
                    strings.get(R.string.readiness_insight_credit_missing)
                } else {
                    strings.get(
                        R.string.readiness_insight_credit,
                        financialIdentity.creditScore.roundToInt().toString(),
                        "%.2f".format(Locale.US, financialIdentity.debtRatio)
                    )
                }
                "esg" -> if (esg == null) {
                    strings.get(R.string.readiness_insight_esg_missing)
                } else {
                    strings.get(R.string.readiness_insight_esg, esg.overallScore.roundToInt().toString(), esg.rating)
                }
                else -> if (company.isVerified) {
                    strings.get(R.string.readiness_insight_compliance_ok)
                } else {
                    strings.get(R.string.readiness_insight_compliance_pending)
                }
            },
            actionLabel = when (category.key) {
                "financial" -> if (financialIdentity == null) {
                    strings.get(R.string.readiness_action_build_fi)
                } else {
                    strings.get(R.string.readiness_action_view_fi)
                }
                "documentation" -> strings.get(R.string.readiness_action_docs)
                "business" -> strings.get(R.string.readiness_action_profile)
                "credit" -> strings.get(R.string.readiness_action_credit)
                "esg" -> strings.get(R.string.readiness_action_esg)
                else -> strings.get(R.string.readiness_action_verification)
            },
            action = when (category.key) {
                "financial", "credit" -> ReadinessAction.FINANCIAL_IDENTITY
                "business" -> ReadinessAction.PROFILE
                "esg" -> ReadinessAction.ESG
                else -> ReadinessAction.DOCUMENTS
            }
        )
    }

    private fun categoryLabel(key: String, strings: EngineStrings): String = when (key) {
        "financial" -> strings.get(R.string.readiness_cat_financial)
        "documentation" -> strings.get(R.string.readiness_cat_documentation)
        "business" -> strings.get(R.string.readiness_cat_business)
        "credit" -> strings.get(R.string.readiness_cat_credit)
        "esg" -> strings.get(R.string.readiness_cat_esg)
        "compliance" -> strings.get(R.string.readiness_cat_compliance)
        else -> key.replace('_', ' ')
    }

    private fun checkLabel(key: String, strings: EngineStrings): String = when (key) {
        "financial_identity_generated" -> strings.get(R.string.readiness_check_fi_generated)
        "audited_statements_verified" -> strings.get(R.string.readiness_check_fs_verified)
        "positive_net_profit" -> strings.get(R.string.readiness_check_net_profit)
        "documents_uploaded" -> strings.get(R.string.readiness_check_docs_uploaded)
        "documents_verified" -> strings.get(R.string.readiness_check_docs_verified)
        "account_verified" -> strings.get(R.string.readiness_check_account)
        "operating_two_years" -> strings.get(R.string.readiness_check_years)
        "ten_or_more_employees" -> strings.get(R.string.readiness_check_employees)
        "credit_score_65_plus" -> strings.get(R.string.readiness_check_credit_score)
        "debt_ratio_below_60pct" -> strings.get(R.string.readiness_check_debt_ratio)
        "composite_risk_low" -> strings.get(R.string.readiness_check_composite_risk)
        "esg_assessment_completed" -> strings.get(R.string.readiness_check_esg_done)
        "esg_rating_a_or_better" -> strings.get(R.string.readiness_check_esg_rating)
        "tax_compliance_90_plus" -> strings.get(R.string.readiness_check_tax_compliance)
        "social_security_compliant" -> strings.get(R.string.readiness_check_social_security)
        else -> key.replace('_', ' ')
    }

    private fun checkImpact(key: String): ChecklistImpact = when (key) {
        "ten_or_more_employees", "esg_rating_a_or_better" -> ChecklistImpact.MEDIUM
        else -> ChecklistImpact.HIGH
    }

    fun tierLabel(overallScore: Int, strings: EngineStrings): String = when {
        overallScore >= 80 -> strings.get(R.string.readiness_tier_excellent)
        overallScore >= 65 -> strings.get(R.string.readiness_tier_high)
        overallScore >= 50 -> strings.get(R.string.readiness_tier_medium)
        else -> strings.get(R.string.readiness_tier_low)
    }

    private fun headline(overallScore: Int, strings: EngineStrings): String = when {
        overallScore >= 80 -> strings.get(R.string.readiness_headline_excellent)
        overallScore >= 65 -> strings.get(R.string.readiness_headline_high)
        overallScore >= 50 -> strings.get(R.string.readiness_headline_medium)
        else -> strings.get(R.string.readiness_headline_low)
    }

    private fun financialHealth(
        financialScore: Double,
        financialIdentity: FinancialIdentity?,
        verifiedDocs: Int,
        documents: List<DocumentItem>,
        strings: EngineStrings
    ): ReadinessCategory {
        val hasStatements = documents.any {
            it.type == "income_statement" || it.type == "balance_sheet" || it.type == "cash_flow_statement"
        }
        return ReadinessCategory(
            id = "financial",
            label = strings.get(R.string.readiness_cat_financial),
            score = (financialScore * 0.25).roundToInt(),
            maxScore = 25,
            status = when {
                financialScore >= 80 -> ReadinessStatus.STRONG
                financialScore >= 65 -> ReadinessStatus.GOOD
                else -> ReadinessStatus.NEEDS_WORK
            },
            items = listOf(
                ChecklistItem(strings.get(R.string.readiness_check_statements), hasStatements, ChecklistImpact.HIGH),
                ChecklistItem(strings.get(R.string.readiness_check_fi_generated), financialIdentity != null, ChecklistImpact.HIGH),
                ChecklistItem(strings.get(R.string.readiness_check_net_profit), (financialIdentity?.netProfit ?: 0.0) > 0.0, ChecklistImpact.HIGH),
                ChecklistItem(strings.get(R.string.readiness_check_current_ratio), (financialIdentity?.currentRatio ?: 0.0) >= 1.2, ChecklistImpact.HIGH),
                ChecklistItem(strings.get(R.string.readiness_check_bank_statements), verifiedDocs > 2, ChecklistImpact.MEDIUM)
            ),
            insight = if (financialIdentity == null) {
                strings.get(R.string.readiness_insight_fi_missing)
            } else {
                strings.get(R.string.readiness_insight_fi, financialScore.roundToInt().toString())
            },
            actionLabel = if (financialIdentity == null) {
                strings.get(R.string.readiness_action_build_fi)
            } else {
                strings.get(R.string.readiness_action_view_fi)
            },
            action = ReadinessAction.FINANCIAL_IDENTITY
        )
    }

    private fun documentation(verifiedDocs: Int, totalDocs: Int, docPct: Int, strings: EngineStrings): ReadinessCategory =
        ReadinessCategory(
            id = "documentation",
            label = strings.get(R.string.readiness_cat_documentation),
            score = (docPct * 0.2).roundToInt(),
            maxScore = 20,
            status = when {
                docPct >= 80 -> ReadinessStatus.STRONG
                docPct >= 60 -> ReadinessStatus.GOOD
                docPct >= 40 -> ReadinessStatus.NEEDS_WORK
                else -> ReadinessStatus.CRITICAL
            },
            items = listOf(
                ChecklistItem(strings.get(R.string.readiness_check_cr_verified), verifiedDocs >= 1, ChecklistImpact.HIGH),
                ChecklistItem(strings.get(R.string.readiness_check_tax_verified), verifiedDocs >= 2, ChecklistImpact.HIGH),
                ChecklistItem(strings.get(R.string.readiness_check_fs_verified), verifiedDocs >= 3, ChecklistImpact.HIGH),
                ChecklistItem(strings.get(R.string.readiness_check_ownership_verified), verifiedDocs >= 4, ChecklistImpact.MEDIUM),
                ChecklistItem(strings.get(R.string.readiness_check_bank_verification), verifiedDocs >= 5, ChecklistImpact.MEDIUM)
            ),
            insight = strings.get(
                R.string.readiness_insight_docs,
                verifiedDocs.toString(),
                totalDocs.toString(),
                (3 - min(verifiedDocs, 3)).toString()
            ),
            actionLabel = strings.get(R.string.readiness_action_docs),
            action = ReadinessAction.DOCUMENTS
        )

    private fun businessStability(company: Company, currentYear: Int, strings: EngineStrings): ReadinessCategory {
        val verified = company.isVerified
        val founded = company.foundedYear
        val yearsOperating = founded?.let { max(currentYear - it, 0) }
        return ReadinessCategory(
            id = "business",
            label = strings.get(R.string.readiness_cat_business),
            score = if (verified) 20 else 12,
            maxScore = 20,
            status = if (verified) ReadinessStatus.STRONG else ReadinessStatus.NEEDS_WORK,
            items = listOf(
                ChecklistItem(strings.get(R.string.readiness_check_years), (yearsOperating ?: 0) >= 2, ChecklistImpact.HIGH),
                ChecklistItem(strings.get(R.string.readiness_check_registration), verified, ChecklistImpact.HIGH),
                ChecklistItem(strings.get(R.string.readiness_check_employees), (company.employeeCount ?: 0) >= 10, ChecklistImpact.MEDIUM),
                ChecklistItem(strings.get(R.string.readiness_check_website), company.website.isNotBlank(), ChecklistImpact.LOW),
                ChecklistItem(strings.get(R.string.readiness_check_description), company.description.isNotBlank(), ChecklistImpact.LOW)
            ),
            insight = if (yearsOperating != null) {
                strings.get(R.string.readiness_insight_stability, yearsOperating.toString())
            } else {
                strings.get(R.string.readiness_insight_stability_missing)
            },
            actionLabel = strings.get(R.string.readiness_action_profile),
            action = ReadinessAction.PROFILE
        )
    }

    private fun creditQuality(financialIdentity: FinancialIdentity?, strings: EngineStrings): ReadinessCategory {
        val creditScore = financialIdentity?.creditScore ?: 0.0
        val debtRatio = financialIdentity?.debtRatio ?: 1.0
        return ReadinessCategory(
            id = "credit",
            label = strings.get(R.string.readiness_cat_credit),
            score = ((creditScore / 100.0) * 15).roundToInt(),
            maxScore = 15,
            status = when {
                creditScore >= 80 -> ReadinessStatus.STRONG
                creditScore >= 65 -> ReadinessStatus.GOOD
                creditScore >= 50 -> ReadinessStatus.NEEDS_WORK
                else -> ReadinessStatus.CRITICAL
            },
            items = listOf(
                ChecklistItem(strings.get(R.string.readiness_check_credit_score), creditScore >= 65.0, ChecklistImpact.HIGH),
                ChecklistItem(strings.get(R.string.readiness_check_debt_ratio), debtRatio < 0.6, ChecklistImpact.HIGH),
                ChecklistItem(strings.get(R.string.readiness_check_risk), (financialIdentity?.riskScore ?: 0.0) >= 60.0, ChecklistImpact.HIGH),
                ChecklistItem(strings.get(R.string.readiness_check_solvency), (financialIdentity?.solvencyScore ?: 0.0) >= 50.0, ChecklistImpact.MEDIUM)
            ),
            insight = if (financialIdentity == null) {
                strings.get(R.string.readiness_insight_credit_missing)
            } else {
                strings.get(
                    R.string.readiness_insight_credit,
                    creditScore.roundToInt().toString(),
                    "%.2f".format(Locale.US, debtRatio)
                )
            },
            actionLabel = strings.get(R.string.readiness_action_credit),
            action = ReadinessAction.FINANCIAL_IDENTITY
        )
    }

    private fun esgReadiness(esg: EsgAssessment?, strings: EngineStrings): ReadinessCategory {
        val esgScore = esg?.overallScore ?: 0.0
        return ReadinessCategory(
            id = "esg",
            label = strings.get(R.string.readiness_cat_esg),
            score = ((esgScore / 100.0) * 12).roundToInt(),
            maxScore = 12,
            status = when {
                esgScore >= 80 -> ReadinessStatus.STRONG
                esgScore >= 65 -> ReadinessStatus.GOOD
                else -> ReadinessStatus.NEEDS_WORK
            },
            items = listOf(
                ChecklistItem(strings.get(R.string.readiness_check_esg_done), esg != null, ChecklistImpact.HIGH),
                ChecklistItem(strings.get(R.string.readiness_check_renewable), (esg?.renewableEnergyPct ?: 0.0) > 0.0, ChecklistImpact.MEDIUM),
                ChecklistItem(strings.get(R.string.readiness_check_waste), (esg?.wasteRecyclingPct ?: 0.0) > 30.0, ChecklistImpact.MEDIUM),
                ChecklistItem(strings.get(R.string.readiness_check_board), (esg?.boardIndependencePct ?: 0.0) >= 30.0, ChecklistImpact.MEDIUM),
                ChecklistItem(strings.get(R.string.readiness_check_anticorruption), esg?.antiCorruptionPolicy ?: false, ChecklistImpact.MEDIUM)
            ),
            insight = if (esg == null) {
                strings.get(R.string.readiness_insight_esg_missing)
            } else {
                strings.get(R.string.readiness_insight_esg, esgScore.roundToInt().toString(), esg.rating)
            },
            actionLabel = strings.get(R.string.readiness_action_esg),
            action = ReadinessAction.ESG
        )
    }

    private fun compliance(verified: Boolean, strings: EngineStrings): ReadinessCategory =
        ReadinessCategory(
            id = "compliance",
            label = strings.get(R.string.readiness_cat_compliance),
            score = if (verified) 8 else 4,
            maxScore = 8,
            status = if (verified) ReadinessStatus.STRONG else ReadinessStatus.NEEDS_WORK,
            items = listOf(
                ChecklistItem(strings.get(R.string.readiness_check_account), verified, ChecklistImpact.HIGH),
                ChecklistItem(strings.get(R.string.readiness_check_tax_current), verified, ChecklistImpact.HIGH),
                ChecklistItem(strings.get(R.string.readiness_check_social_security), verified, ChecklistImpact.HIGH),
                ChecklistItem(strings.get(R.string.readiness_check_chamber), false, ChecklistImpact.MEDIUM)
            ),
            insight = if (verified) {
                strings.get(R.string.readiness_insight_compliance_ok)
            } else {
                strings.get(R.string.readiness_insight_compliance_pending)
            },
            actionLabel = strings.get(R.string.readiness_action_verification),
            action = ReadinessAction.DOCUMENTS
        )
}
