package com.atlas.app.domain.service

import com.atlas.app.R
import com.atlas.app.domain.model.AdvisorInsight
import com.atlas.app.domain.model.CarbonRecord
import com.atlas.app.domain.model.Company
import com.atlas.app.domain.model.CompanySummary
import com.atlas.app.domain.model.DocumentItem
import com.atlas.app.domain.model.DocumentStatus
import com.atlas.app.domain.model.EsgAssessment
import com.atlas.app.domain.model.ExtractionStatus
import com.atlas.app.domain.model.FinancialDataStatus
import com.atlas.app.domain.model.FinancialIdentity
import com.atlas.app.domain.model.FinancialSlot
import com.atlas.app.domain.model.InsightAction
import com.atlas.app.domain.model.InsightPriority
import com.atlas.app.domain.model.InsightSource
import com.atlas.app.domain.model.InsightType
import com.atlas.app.domain.model.MatchedOpportunity
import com.atlas.app.domain.model.ReadinessBreakdownCategory
import com.atlas.app.domain.model.ReadinessStatus
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

object AdvisorEngine {

    private const val CONFIDENCE_OBSERVED = 100
    private const val CONFIDENCE_CONFIRMED = 95
    private const val CONFIDENCE_PLATFORM = 90
    private const val CONFIDENCE_ESTIMATED = 75

    private const val DEBT_RATIO_LIMIT = 0.6
    private const val DEBT_RATIO_SEVERE = 0.75
    private const val CURRENT_RATIO_FLOOR = 1.0
    private const val ESG_TARGET_SCORE = 65.0
    private const val CREDIT_SCORE_TARGET = 65.0
    private const val MAX_MATCH_INSIGHTS = 2
    private const val MAX_LISTED_DOCUMENTS = 4

    private val PRIORITY_ORDER = mapOf(
        InsightPriority.CRITICAL to 0,
        InsightPriority.HIGH to 1,
        InsightPriority.MEDIUM to 2,
        InsightPriority.LOW to 3
    )

    private data class SlotSpec(
        val labelRes: Int,
        val docRes: Int,
        val select: (FinancialDataStatus) -> FinancialSlot
    )

    private val REQUIRED_SLOTS = listOf(
        SlotSpec(R.string.fd_slot_revenue, R.string.fd_doc_income_statement) { it.revenue },
        SlotSpec(R.string.fd_slot_net_profit, R.string.fd_doc_income_statement) { it.netProfit },
        SlotSpec(R.string.fd_slot_total_assets, R.string.fd_doc_balance_sheet) { it.totalAssets },
        SlotSpec(R.string.fd_slot_total_liabilities, R.string.fd_doc_balance_sheet) { it.totalLiabilities },
        SlotSpec(R.string.fd_slot_cash_flow, R.string.fd_doc_cash_flow_statement) { it.cashFlow }
    )

    private val OPTIONAL_SLOTS = listOf(
        SlotSpec(R.string.fd_slot_current_assets, R.string.fd_doc_balance_sheet) { it.currentAssets },
        SlotSpec(R.string.fd_slot_current_liabilities, R.string.fd_doc_balance_sheet) { it.currentLiabilities }
    )

    private val ALL_SLOTS = REQUIRED_SLOTS + OPTIONAL_SLOTS

    private val CHECK_LABEL_RES = mapOf(
        "financial_identity_generated" to R.string.check_financial_identity_generated,
        "audited_statements_verified" to R.string.check_audited_statements_verified,
        "positive_net_profit" to R.string.check_positive_net_profit,
        "documents_uploaded" to R.string.check_documents_uploaded,
        "documents_verified" to R.string.check_documents_verified,
        "account_verified" to R.string.check_account_verified,
        "operating_two_years" to R.string.check_operating_two_years,
        "ten_or_more_employees" to R.string.check_ten_or_more_employees,
        "credit_score_65_plus" to R.string.check_credit_score_65_plus,
        "debt_ratio_below_60pct" to R.string.check_debt_ratio_below_60pct,
        "composite_risk_low" to R.string.check_composite_risk_low,
        "esg_assessment_completed" to R.string.check_esg_assessment_completed,
        "esg_rating_a_or_better" to R.string.check_esg_rating_a_or_better,
        "tax_compliance_90_plus" to R.string.check_tax_compliance_90_plus,
        "social_security_compliant" to R.string.check_social_security_compliant
    )

    private val RISK_TRIGGER_RES = mapOf(
        "tax_delinquency_blocks_tier1_lending" to R.string.risk_trigger_tax_delinquency,
        "expired_municipality_license" to R.string.risk_trigger_expired_license
    )

    private val CATEGORY_LABEL_RES = mapOf(
        "financial" to R.string.readiness_cat_financial,
        "documentation" to R.string.readiness_cat_documentation,
        "business" to R.string.readiness_cat_business,
        "credit" to R.string.readiness_cat_credit,
        "esg" to R.string.readiness_cat_esg,
        "compliance" to R.string.readiness_cat_compliance
    )

    private val CATEGORY_ACTION = mapOf(
        "financial" to InsightAction.FINANCIAL_IDENTITY,
        "documentation" to InsightAction.DOCUMENTS,
        "business" to InsightAction.READINESS,
        "credit" to InsightAction.FINANCIAL_IDENTITY,
        "esg" to InsightAction.ESG,
        "compliance" to InsightAction.DOCUMENTS
    )

    fun build(
        company: Company,
        summary: CompanySummary?,
        financialIdentity: FinancialIdentity?,
        financialData: FinancialDataStatus?,
        esg: EsgAssessment?,
        carbon: CarbonRecord?,
        documents: List<DocumentItem>,
        matches: List<MatchedOpportunity>,
        strings: EngineStrings
    ): List<AdvisorInsight> {
        val insights = mutableListOf<AdvisorInsight>()

        noDocumentsInsight(documents, strings)?.let { insights += it }
        insights += documentStateInsights(documents, strings)

        financialData?.let { data ->
            missingFinancialInsight(data, strings)?.let { insights += it }
            periodMismatchInsight(data, strings)?.let { insights += it }
            estimatedValueInsight(data, strings)?.let { insights += it }
            readyToGenerateInsight(data, financialIdentity, strings)?.let { insights += it }
        }

        financialIdentity?.let { identity ->
            debtRatioInsight(identity, financialData, strings)?.let { insights += it }
            liquidityInsight(identity, financialData, strings)?.let { insights += it }
            profitabilityInsight(identity, financialData, strings)?.let { insights += it }
            creditScoreInsight(identity, strings)?.let { insights += it }
            riskFlagsInsight(identity, strings)?.let { insights += it }
        }

        summary?.let { data ->
            compositeRiskInsight(data, strings)?.let { insights += it }
            insights += readinessGapInsights(data, strings)
        }

        verificationInsight(documents, summary, strings)?.let { insights += it }

        esgInsight(esg, strings)?.let { insights += it }
        carbonInsight(carbon, strings)?.let { insights += it }
        insights += matchInsights(matches, strings)

        return insights.sortedWith(
            compareBy<AdvisorInsight> { PRIORITY_ORDER[it.priority] ?: Int.MAX_VALUE }
                .thenByDescending { it.confidence }
        )
    }

    fun lastAnalyzedAt(
        financialIdentity: FinancialIdentity?,
        esg: EsgAssessment?,
        carbon: CarbonRecord?,
        documents: List<DocumentItem>
    ): String? {
        val candidates = buildList {
            financialIdentity?.createdAt?.let { add(it) }
            esg?.createdAt?.let { add(it) }
            carbon?.createdAt?.let { add(it) }
            documents.forEach { document ->
                (document.verifiedAt ?: document.createdAt)?.let { add(it) }
            }
        }
        return candidates.maxOrNull()
    }

    private fun sourceOf(slot: FinancialSlot): InsightSource? =
        if (slot.value == null || slot.source == null) {
            null
        } else {
            InsightSource(slot.source, slot.documentId, slot.period, slot.estimated)
        }

    private fun dedupe(sources: List<InsightSource?>): List<InsightSource> =
        sources.filterNotNull().distinctBy { "${it.docType}:${it.documentId}:${it.period}" }

    private fun confidenceFor(sources: List<InsightSource>, fallback: Int): Int = when {
        sources.isEmpty() -> fallback
        sources.any { it.estimated } -> CONFIDENCE_ESTIMATED
        else -> CONFIDENCE_CONFIRMED
    }

    private fun score(value: Double): String = value.roundToInt().toString()

    private fun ratio(value: Double): String = "%.2f".format(Locale.US, value)

    private fun money(value: Double): String = "%,d".format(Locale.US, value.roundToInt())

    private fun noDocumentsInsight(documents: List<DocumentItem>, strings: EngineStrings): AdvisorInsight? {
        if (documents.isNotEmpty()) return null
        return AdvisorInsight(
            id = "no_documents",
            type = InsightType.ACTION,
            priority = InsightPriority.CRITICAL,
            title = strings.get(R.string.advisor_no_docs_title),
            detail = strings.get(R.string.advisor_no_docs_detail),
            impact = strings.get(R.string.advisor_no_docs_impact),
            confidence = CONFIDENCE_OBSERVED,
            evidence = listOf(
                strings.get(R.string.advisor_no_docs_ev_1),
                strings.get(R.string.advisor_no_docs_ev_2)
            ),
            sources = emptyList(),
            actionLabel = strings.get(R.string.advisor_docs_action),
            action = InsightAction.DOCUMENTS
        )
    }

    private fun documentEvidence(documents: List<DocumentItem>): List<String> =
        documents.take(MAX_LISTED_DOCUMENTS).map { it.name }

    private fun documentSources(documents: List<DocumentItem>): List<InsightSource> =
        documents.map { InsightSource(it.type, it.id, null, false) }

    private fun documentStateInsights(
        documents: List<DocumentItem>,
        strings: EngineStrings
    ): List<AdvisorInsight> {
        val insights = mutableListOf<AdvisorInsight>()

        val rejected = documents.filter { it.status == DocumentStatus.REJECTED }
        if (rejected.isNotEmpty()) {
            insights += AdvisorInsight(
                id = "documents_rejected",
                type = InsightType.RISK,
                priority = InsightPriority.CRITICAL,
                title = strings.get(R.string.advisor_docs_rejected_title),
                detail = strings.get(R.string.advisor_docs_rejected_detail, rejected.size.toString()),
                impact = strings.get(R.string.advisor_docs_rejected_impact),
                confidence = CONFIDENCE_OBSERVED,
                evidence = documentEvidence(rejected),
                sources = documentSources(rejected),
                actionLabel = strings.get(R.string.advisor_docs_action),
                action = InsightAction.DOCUMENTS
            )
        }

        val failed = documents.filter { it.extractionStatus == ExtractionStatus.FAILED }
        if (failed.isNotEmpty()) {
            insights += AdvisorInsight(
                id = "extraction_failed",
                type = InsightType.RISK,
                priority = InsightPriority.HIGH,
                title = strings.get(R.string.advisor_extract_failed_title),
                detail = strings.get(R.string.advisor_extract_failed_detail, failed.size.toString()),
                impact = strings.get(R.string.advisor_extract_failed_impact),
                confidence = CONFIDENCE_OBSERVED,
                evidence = documentEvidence(failed),
                sources = documentSources(failed),
                actionLabel = strings.get(R.string.advisor_docs_action),
                action = InsightAction.DOCUMENTS
            )
        }

        val unconfirmed = documents.filter { it.extractionStatus == ExtractionStatus.PENDING_REVIEW }
        if (unconfirmed.isNotEmpty()) {
            insights += AdvisorInsight(
                id = "extraction_pending_review",
                type = InsightType.ACTION,
                priority = InsightPriority.HIGH,
                title = strings.get(R.string.advisor_extract_review_title),
                detail = strings.get(R.string.advisor_extract_review_detail, unconfirmed.size.toString()),
                impact = strings.get(R.string.advisor_extract_review_impact),
                confidence = CONFIDENCE_OBSERVED,
                evidence = documentEvidence(unconfirmed),
                sources = documentSources(unconfirmed),
                actionLabel = strings.get(R.string.advisor_docs_action),
                action = InsightAction.DOCUMENTS
            )
        }

        val awaiting = documents.filter {
            it.status == DocumentStatus.PENDING || it.status == DocumentStatus.UNKNOWN
        }
        if (awaiting.isNotEmpty()) {
            insights += AdvisorInsight(
                id = "documents_awaiting_verification",
                type = InsightType.ACTION,
                priority = InsightPriority.MEDIUM,
                title = strings.get(R.string.advisor_docs_awaiting_title),
                detail = strings.get(R.string.advisor_docs_awaiting_detail, awaiting.size.toString()),
                impact = strings.get(R.string.advisor_docs_awaiting_impact),
                confidence = CONFIDENCE_OBSERVED,
                evidence = documentEvidence(awaiting),
                sources = documentSources(awaiting),
                actionLabel = strings.get(R.string.advisor_docs_action),
                action = InsightAction.DOCUMENTS
            )
        }

        return insights
    }

    private fun missingFinancialInsight(
        financialData: FinancialDataStatus,
        strings: EngineStrings
    ): AdvisorInsight? {
        val missing = REQUIRED_SLOTS.filter { it.select(financialData).value == null }
        if (missing.isEmpty()) return null

        val present = dedupe(ALL_SLOTS.map { sourceOf(it.select(financialData)) })
        val noneAtAll = present.isEmpty()

        val evidence = missing.map { spec ->
            strings.get(
                R.string.advisor_fin_missing_ev_slot,
                strings.get(spec.labelRes),
                strings.get(spec.docRes)
            )
        } + if (present.isEmpty()) {
            emptyList()
        } else {
            listOf(strings.get(R.string.advisor_fin_missing_ev_present, present.size.toString()))
        }

        return AdvisorInsight(
            id = "financial_data_incomplete",
            type = InsightType.ACTION,
            priority = if (noneAtAll) InsightPriority.CRITICAL else InsightPriority.HIGH,
            title = strings.get(R.string.advisor_fin_missing_title),
            detail = if (noneAtAll) {
                strings.get(R.string.advisor_fin_missing_detail_none, REQUIRED_SLOTS.size.toString())
            } else {
                strings.get(
                    R.string.advisor_fin_missing_detail_partial,
                    missing.size.toString(),
                    REQUIRED_SLOTS.size.toString()
                )
            },
            impact = strings.get(R.string.advisor_fin_missing_impact),
            confidence = CONFIDENCE_OBSERVED,
            evidence = evidence,
            sources = present,
            actionLabel = strings.get(R.string.advisor_docs_action),
            action = InsightAction.DOCUMENTS
        )
    }

    private fun periodMismatchInsight(
        financialData: FinancialDataStatus,
        strings: EngineStrings
    ): AdvisorInsight? {
        if (financialData.periodMismatch.isEmpty()) return null
        return AdvisorInsight(
            id = "financial_period_mismatch",
            type = InsightType.RISK,
            priority = InsightPriority.HIGH,
            title = strings.get(R.string.advisor_period_mismatch_title),
            detail = strings.get(
                R.string.advisor_period_mismatch_detail,
                financialData.periodMismatch.joinToString(", ")
            ),
            impact = strings.get(R.string.advisor_period_mismatch_impact),
            confidence = CONFIDENCE_OBSERVED,
            evidence = financialData.periodMismatch,
            sources = dedupe(ALL_SLOTS.map { sourceOf(it.select(financialData)) }),
            actionLabel = strings.get(R.string.advisor_docs_action),
            action = InsightAction.DOCUMENTS
        )
    }

    private fun estimatedValueInsight(
        financialData: FinancialDataStatus,
        strings: EngineStrings
    ): AdvisorInsight? {
        val estimated = ALL_SLOTS.filter { spec ->
            val slot = spec.select(financialData)
            slot.value != null && slot.estimated
        }
        if (estimated.isEmpty()) return null

        return AdvisorInsight(
            id = "financial_values_estimated",
            type = InsightType.RISK,
            priority = InsightPriority.MEDIUM,
            title = strings.get(R.string.advisor_estimated_title),
            detail = strings.get(R.string.advisor_estimated_detail, estimated.size.toString()),
            impact = strings.get(R.string.advisor_estimated_impact),
            confidence = CONFIDENCE_ESTIMATED,
            evidence = estimated.map { spec ->
                strings.get(
                    R.string.advisor_estimated_ev,
                    strings.get(spec.labelRes),
                    spec.select(financialData).source ?: strings.get(R.string.fd_doc_other)
                )
            },
            sources = dedupe(estimated.map { sourceOf(it.select(financialData)) }),
            actionLabel = strings.get(R.string.advisor_docs_action),
            action = InsightAction.DOCUMENTS
        )
    }

    private fun readyToGenerateInsight(
        financialData: FinancialDataStatus,
        financialIdentity: FinancialIdentity?,
        strings: EngineStrings
    ): AdvisorInsight? {
        if (!financialData.complete || financialIdentity != null) return null
        val sources = dedupe(ALL_SLOTS.map { sourceOf(it.select(financialData)) })
        return AdvisorInsight(
            id = "financial_identity_ready",
            type = InsightType.OPPORTUNITY,
            priority = InsightPriority.HIGH,
            title = strings.get(R.string.advisor_generate_title),
            detail = strings.get(R.string.advisor_generate_detail, sources.size.toString()),
            impact = strings.get(R.string.advisor_generate_impact),
            confidence = confidenceFor(sources, CONFIDENCE_CONFIRMED),
            evidence = listOf(
                strings.get(R.string.advisor_generate_ev_complete),
                strings.get(R.string.advisor_generate_ev_sources, sources.size.toString())
            ),
            sources = sources,
            actionLabel = strings.get(R.string.advisor_build_action),
            action = InsightAction.FINANCIAL_IDENTITY
        )
    }

    private fun debtRatioInsight(
        financialIdentity: FinancialIdentity,
        financialData: FinancialDataStatus?,
        strings: EngineStrings
    ): AdvisorInsight? {
        val debtRatio = financialIdentity.debtRatio
        val sources = dedupe(
            listOf(
                financialData?.totalLiabilities?.let { sourceOf(it) },
                financialData?.totalAssets?.let { sourceOf(it) }
            )
        )
        val liabilities = financialData?.totalLiabilities?.value
        val assets = financialData?.totalAssets?.value

        val evidence = mutableListOf(
            strings.get(R.string.advisor_debt_ev_ratio, ratio(debtRatio), ratio(DEBT_RATIO_LIMIT))
        )
        if (liabilities != null && assets != null) {
            evidence += strings.get(R.string.advisor_debt_ev_inputs, money(liabilities), money(assets))
        }
        evidence += strings.get(R.string.advisor_debt_ev_rule)

        if (debtRatio >= DEBT_RATIO_LIMIT) {
            val reduction = if (assets != null && liabilities != null) {
                max(0.0, liabilities - assets * DEBT_RATIO_LIMIT)
            } else {
                null
            }
            reduction?.let {
                evidence += strings.get(R.string.advisor_debt_ev_reduction, money(it))
            }
            return AdvisorInsight(
                id = "debt_ratio_above_limit",
                type = InsightType.RISK,
                priority = if (debtRatio >= DEBT_RATIO_SEVERE) InsightPriority.CRITICAL else InsightPriority.HIGH,
                title = strings.get(R.string.advisor_debt_high_title),
                detail = if (reduction == null) {
                    strings.get(R.string.advisor_debt_high_detail, ratio(debtRatio), ratio(DEBT_RATIO_LIMIT))
                } else {
                    strings.get(
                        R.string.advisor_debt_high_detail_reduction,
                        ratio(debtRatio),
                        ratio(DEBT_RATIO_LIMIT),
                        money(reduction)
                    )
                },
                impact = strings.get(R.string.advisor_debt_high_impact, ratio(DEBT_RATIO_LIMIT)),
                confidence = confidenceFor(sources, CONFIDENCE_PLATFORM),
                evidence = evidence,
                sources = sources,
                actionLabel = strings.get(R.string.advisor_debt_action),
                action = InsightAction.FINANCIAL_IDENTITY
            )
        }

        return AdvisorInsight(
            id = "debt_ratio_within_limit",
            type = InsightType.ACHIEVEMENT,
            priority = InsightPriority.LOW,
            title = strings.get(R.string.advisor_debt_ok_title),
            detail = strings.get(R.string.advisor_debt_ok_detail, ratio(debtRatio), ratio(DEBT_RATIO_LIMIT)),
            impact = strings.get(R.string.advisor_debt_ok_impact),
            confidence = confidenceFor(sources, CONFIDENCE_PLATFORM),
            evidence = evidence,
            sources = sources,
            actionLabel = strings.get(R.string.advisor_debt_action),
            action = InsightAction.FINANCIAL_IDENTITY
        )
    }

    private fun liquidityInsight(
        financialIdentity: FinancialIdentity,
        financialData: FinancialDataStatus?,
        strings: EngineStrings
    ): AdvisorInsight? {
        val currentRatio = financialIdentity.currentRatio
        if (currentRatio >= CURRENT_RATIO_FLOOR) return null

        val sources = dedupe(
            listOf(
                financialData?.currentAssets?.let { sourceOf(it) },
                financialData?.currentLiabilities?.let { sourceOf(it) }
            )
        )

        val evidence = mutableListOf(
            strings.get(R.string.advisor_liquidity_ev_ratio, ratio(currentRatio), ratio(CURRENT_RATIO_FLOOR)),
            strings.get(R.string.advisor_liquidity_ev_score, score(financialIdentity.liquidityScore))
        )
        val currentAssets = financialData?.currentAssets?.value
        val currentLiabilities = financialData?.currentLiabilities?.value
        if (currentAssets != null && currentLiabilities != null) {
            evidence += strings.get(
                R.string.advisor_liquidity_ev_inputs,
                money(currentAssets),
                money(currentLiabilities)
            )
        }

        return AdvisorInsight(
            id = "current_ratio_below_floor",
            type = InsightType.RISK,
            priority = InsightPriority.HIGH,
            title = strings.get(R.string.advisor_liquidity_title),
            detail = strings.get(
                R.string.advisor_liquidity_detail,
                ratio(currentRatio),
                ratio(CURRENT_RATIO_FLOOR)
            ),
            impact = strings.get(R.string.advisor_liquidity_impact),
            confidence = confidenceFor(sources, CONFIDENCE_PLATFORM),
            evidence = evidence,
            sources = sources,
            actionLabel = strings.get(R.string.advisor_debt_action),
            action = InsightAction.FINANCIAL_IDENTITY
        )
    }

    private fun profitabilityInsight(
        financialIdentity: FinancialIdentity,
        financialData: FinancialDataStatus?,
        strings: EngineStrings
    ): AdvisorInsight? {
        val netProfit = financialData?.netProfit?.value ?: financialIdentity.netProfit
        val revenue = financialData?.revenue?.value ?: financialIdentity.revenue
        val sources = dedupe(
            listOf(
                financialData?.netProfit?.let { sourceOf(it) },
                financialData?.revenue?.let { sourceOf(it) }
            )
        )
        val margin = if (revenue > 0.0) netProfit / revenue * 100.0 else null

        val evidence = mutableListOf(
            strings.get(R.string.advisor_profit_ev_net, money(netProfit)),
            strings.get(R.string.advisor_profit_ev_revenue, money(revenue))
        )
        margin?.let { evidence += strings.get(R.string.advisor_profit_ev_margin, "%.1f".format(Locale.US, it)) }
        evidence += strings.get(R.string.advisor_profit_ev_check)

        if (netProfit <= 0.0) {
            return AdvisorInsight(
                id = "net_profit_not_positive",
                type = InsightType.RISK,
                priority = InsightPriority.HIGH,
                title = strings.get(R.string.advisor_profit_negative_title),
                detail = strings.get(R.string.advisor_profit_negative_detail, money(netProfit)),
                impact = strings.get(R.string.advisor_profit_negative_impact),
                confidence = confidenceFor(sources, CONFIDENCE_PLATFORM),
                evidence = evidence,
                sources = sources,
                actionLabel = strings.get(R.string.advisor_debt_action),
                action = InsightAction.FINANCIAL_IDENTITY
            )
        }

        return AdvisorInsight(
            id = "net_profit_positive",
            type = InsightType.ACHIEVEMENT,
            priority = InsightPriority.LOW,
            title = strings.get(R.string.advisor_profit_positive_title),
            detail = if (margin == null) {
                strings.get(R.string.advisor_profit_positive_detail, money(netProfit))
            } else {
                strings.get(
                    R.string.advisor_profit_positive_detail_margin,
                    money(netProfit),
                    "%.1f".format(Locale.US, margin)
                )
            },
            impact = strings.get(R.string.advisor_profit_positive_impact),
            confidence = confidenceFor(sources, CONFIDENCE_PLATFORM),
            evidence = evidence,
            sources = sources,
            actionLabel = strings.get(R.string.advisor_debt_action),
            action = InsightAction.FINANCIAL_IDENTITY
        )
    }

    private fun creditScoreInsight(
        financialIdentity: FinancialIdentity,
        strings: EngineStrings
    ): AdvisorInsight? {
        val creditScore = financialIdentity.creditScore
        if (creditScore <= 0.0 || creditScore >= CREDIT_SCORE_TARGET) return null

        return AdvisorInsight(
            id = "credit_score_below_target",
            type = InsightType.ACTION,
            priority = InsightPriority.MEDIUM,
            title = strings.get(R.string.advisor_credit_title),
            detail = strings.get(
                R.string.advisor_credit_detail,
                score(creditScore),
                score(CREDIT_SCORE_TARGET - creditScore),
                score(CREDIT_SCORE_TARGET)
            ),
            impact = strings.get(R.string.advisor_credit_impact, score(CREDIT_SCORE_TARGET)),
            confidence = CONFIDENCE_PLATFORM,
            evidence = listOf(
                strings.get(R.string.advisor_credit_ev_score, score(creditScore), score(CREDIT_SCORE_TARGET)),
                strings.get(R.string.advisor_credit_ev_solvency, score(financialIdentity.solvencyScore)),
                strings.get(R.string.advisor_credit_ev_profitability, score(financialIdentity.profitabilityScore)),
                strings.get(R.string.advisor_credit_ev_rule)
            ),
            sources = emptyList(),
            actionLabel = strings.get(R.string.advisor_debt_action),
            action = InsightAction.FINANCIAL_IDENTITY
        )
    }

    private fun riskFlagsInsight(
        financialIdentity: FinancialIdentity,
        strings: EngineStrings
    ): AdvisorInsight? {
        val flags = financialIdentity.riskFlags
        if (flags.isEmpty()) return null

        return AdvisorInsight(
            id = "financial_risk_flags",
            type = InsightType.RISK,
            priority = InsightPriority.MEDIUM,
            title = strings.get(R.string.advisor_risk_flags_title),
            detail = strings.get(R.string.advisor_risk_flags_detail, flags.size.toString()),
            impact = strings.get(R.string.advisor_risk_flags_impact),
            confidence = CONFIDENCE_PLATFORM,
            evidence = flags.take(5),
            sources = emptyList(),
            actionLabel = strings.get(R.string.advisor_debt_action),
            action = InsightAction.FINANCIAL_IDENTITY
        )
    }

    private fun compositeRiskInsight(
        summary: CompanySummary,
        strings: EngineStrings
    ): AdvisorInsight? {
        val risk = summary.compositeRisk ?: return null
        if (risk.triggers.isEmpty()) return null

        val triggerEvidence = risk.triggers.map { trigger ->
            RISK_TRIGGER_RES[trigger]?.let { strings.get(it) } ?: trigger.replace('_', ' ')
        }

        return AdvisorInsight(
            id = "composite_risk_triggers",
            type = InsightType.RISK,
            priority = if (risk.riskBand == "high") InsightPriority.CRITICAL else InsightPriority.HIGH,
            title = strings.get(R.string.advisor_composite_risk_title),
            detail = strings.get(
                R.string.advisor_composite_risk_detail,
                score(risk.compositeRiskScore),
                risk.triggers.size.toString()
            ),
            impact = strings.get(R.string.advisor_composite_risk_impact),
            confidence = CONFIDENCE_PLATFORM,
            evidence = triggerEvidence + strings.get(
                R.string.advisor_composite_risk_ev_breakdown,
                score(risk.financialRisk),
                score(risk.operationalRisk),
                score(risk.complianceRisk),
                score(risk.marketRisk)
            ),
            sources = emptyList(),
            actionLabel = strings.get(R.string.advisor_debt_action),
            action = InsightAction.FINANCIAL_IDENTITY
        )
    }

    private fun readinessGapInsights(
        summary: CompanySummary,
        strings: EngineStrings
    ): List<AdvisorInsight> {
        val breakdown = summary.readinessBreakdown ?: return emptyList()

        return breakdown.categories
            .filter { category -> category.checks.any { !it.met } }
            .sortedBy { category -> categoryRatio(category) }
            .take(3)
            .map { category ->
                val unmet = category.checks.filter { !it.met }
                val label = CATEGORY_LABEL_RES[category.key]?.let { strings.get(it) }
                    ?: category.key.replace('_', ' ')
                AdvisorInsight(
                    id = "readiness_gap_${category.key}",
                    type = InsightType.ACTION,
                    priority = when (category.status) {
                        ReadinessStatus.CRITICAL -> InsightPriority.CRITICAL
                        ReadinessStatus.NEEDS_WORK -> InsightPriority.HIGH
                        else -> InsightPriority.MEDIUM
                    },
                    title = strings.get(R.string.advisor_readiness_title, label),
                    detail = strings.get(
                        R.string.advisor_readiness_detail,
                        label,
                        score(category.score),
                        score(category.maxScore),
                        unmet.size.toString()
                    ),
                    impact = strings.get(
                        R.string.advisor_readiness_impact,
                        score(category.maxScore - category.score),
                        breakdown.overallScore.toString(),
                        breakdown.projectedScore.toString()
                    ),
                    confidence = CONFIDENCE_PLATFORM,
                    evidence = unmet.map { check ->
                        val checkLabel = CHECK_LABEL_RES[check.key]?.let { strings.get(it) }
                            ?: check.key.replace('_', ' ')
                        strings.get(R.string.advisor_readiness_ev_unmet, checkLabel)
                    },
                    sources = emptyList(),
                    actionLabel = strings.get(R.string.advisor_readiness_action),
                    action = CATEGORY_ACTION[category.key] ?: InsightAction.READINESS
                )
            }
    }

    private fun categoryRatio(category: ReadinessBreakdownCategory): Double =
        if (category.maxScore <= 0.0) 0.0 else category.score / category.maxScore

    private fun verificationInsight(
        documents: List<DocumentItem>,
        summary: CompanySummary?,
        strings: EngineStrings
    ): AdvisorInsight? {
        if (documents.isEmpty()) return null

        val verified = documents.count { it.status == DocumentStatus.VERIFIED }
        val total = documents.size
        val progress = verified.toDouble() / total * 100.0

        val evidence = mutableListOf(
            strings.get(
                R.string.advisor_verification_ev_counts,
                verified.toString(),
                total.toString()
            ),
            strings.get(R.string.advisor_verification_ev_progress, score(progress))
        )
        summary?.let {
            evidence += strings.get(R.string.advisor_verification_ev_pending, it.pendingDocuments.toString())
        }

        if (verified == total) {
            return AdvisorInsight(
                id = "verification_complete",
                type = InsightType.ACHIEVEMENT,
                priority = InsightPriority.LOW,
                title = strings.get(R.string.advisor_verification_done_title),
                detail = strings.get(R.string.advisor_verification_done_detail, total.toString()),
                impact = strings.get(R.string.advisor_verification_done_impact),
                confidence = CONFIDENCE_OBSERVED,
                evidence = evidence,
                sources = documentSources(documents),
                actionLabel = strings.get(R.string.advisor_docs_action),
                action = InsightAction.DOCUMENTS
            )
        }

        return AdvisorInsight(
            id = "verification_incomplete",
            type = InsightType.ACTION,
            priority = if (progress < 50.0) InsightPriority.HIGH else InsightPriority.MEDIUM,
            title = strings.get(R.string.advisor_verification_gap_title),
            detail = strings.get(
                R.string.advisor_verification_gap_detail,
                verified.toString(),
                total.toString(),
                score(progress),
                (total - verified).toString()
            ),
            impact = strings.get(R.string.advisor_verification_gap_impact),
            confidence = CONFIDENCE_OBSERVED,
            evidence = evidence,
            sources = documentSources(documents),
            actionLabel = strings.get(R.string.advisor_docs_action),
            action = InsightAction.DOCUMENTS
        )
    }

    private fun esgInsight(esg: EsgAssessment?, strings: EngineStrings): AdvisorInsight {
        if (esg == null) {
            return AdvisorInsight(
                id = "esg_not_assessed",
                type = InsightType.ACTION,
                priority = InsightPriority.MEDIUM,
                title = strings.get(R.string.advisor_esg_missing_title),
                detail = strings.get(R.string.advisor_esg_missing_detail),
                impact = strings.get(R.string.advisor_esg_missing_impact),
                confidence = CONFIDENCE_OBSERVED,
                evidence = listOf(
                    strings.get(R.string.advisor_esg_missing_ev_docs),
                    strings.get(R.string.advisor_esg_missing_ev_no_score)
                ),
                sources = emptyList(),
                actionLabel = strings.get(R.string.advisor_esg_gap_action),
                action = InsightAction.ESG
            )
        }

        val evidence = mutableListOf(
            strings.get(
                R.string.advisor_esg_ev_pillars,
                score(esg.environmentalScore),
                score(esg.socialScore),
                score(esg.governanceScore)
            ),
            strings.get(R.string.advisor_esg_ev_rating, esg.rating, score(esg.overallScore))
        )
        evidence += strings.get(R.string.advisor_esg_ev_percentile, score(esg.industryPercentile))

        if (esg.overallScore >= ESG_TARGET_SCORE) {
            return AdvisorInsight(
                id = "esg_strong",
                type = InsightType.ACHIEVEMENT,
                priority = InsightPriority.LOW,
                title = strings.get(R.string.advisor_esg_strong_title, esg.rating),
                detail = strings.get(R.string.advisor_esg_strong_detail, score(esg.overallScore), esg.rating),
                impact = strings.get(R.string.advisor_esg_strong_impact),
                confidence = CONFIDENCE_PLATFORM,
                evidence = evidence,
                sources = emptyList(),
                actionLabel = strings.get(R.string.advisor_esg_ok_action),
                action = InsightAction.MARKETPLACE
            )
        }

        val weakest = listOf(
            R.string.advisor_esg_pillar_environmental to esg.environmentalScore,
            R.string.advisor_esg_pillar_social to esg.socialScore,
            R.string.advisor_esg_pillar_governance to esg.governanceScore
        ).minByOrNull { it.second }!!

        return AdvisorInsight(
            id = "esg_below_target",
            type = InsightType.OPPORTUNITY,
            priority = InsightPriority.MEDIUM,
            title = strings.get(R.string.advisor_esg_gap_title),
            detail = strings.get(
                R.string.advisor_esg_gap_detail,
                score(esg.overallScore),
                score(ESG_TARGET_SCORE - esg.overallScore),
                score(ESG_TARGET_SCORE),
                strings.get(weakest.first),
                score(weakest.second)
            ),
            impact = strings.get(R.string.advisor_esg_gap_impact, score(ESG_TARGET_SCORE)),
            confidence = CONFIDENCE_PLATFORM,
            evidence = evidence,
            sources = emptyList(),
            actionLabel = strings.get(R.string.advisor_esg_gap_action),
            action = InsightAction.ESG
        )
    }

    private fun carbonInsight(carbon: CarbonRecord?, strings: EngineStrings): AdvisorInsight? {
        if (carbon == null) return null
        val reduction = carbon.reductionFromPriorYear ?: 0.0
        val reduced = reduction > 0.0

        val evidence = mutableListOf(
            strings.get(R.string.advisor_carbon_ev_s1, "%.1f".format(Locale.US, carbon.scope1Emissions)),
            strings.get(R.string.advisor_carbon_ev_s2, "%.1f".format(Locale.US, carbon.scope2Emissions)),
            strings.get(R.string.advisor_carbon_ev_s3, "%.1f".format(Locale.US, carbon.scope3Emissions))
        )
        evidence += strings.get(
            R.string.advisor_carbon_ev_target,
            carbon.netZeroTarget.toString(),
            score(carbon.netZeroProgress)
        )

        return AdvisorInsight(
            id = "carbon_accounting",
            type = if (reduced) InsightType.ACHIEVEMENT else InsightType.ACTION,
            priority = InsightPriority.LOW,
            title = if (reduced) {
                strings.get(R.string.advisor_carbon_down_title, carbon.year.toString())
            } else {
                strings.get(R.string.advisor_carbon_title, carbon.year.toString())
            },
            detail = if (reduced) {
                strings.get(
                    R.string.advisor_carbon_down_detail,
                    carbon.year.toString(),
                    "%.1f".format(Locale.US, carbon.totalEmissions),
                    "%.1f".format(Locale.US, abs(reduction)),
                    score(carbon.netZeroProgress)
                )
            } else {
                strings.get(
                    R.string.advisor_carbon_detail,
                    carbon.year.toString(),
                    "%.1f".format(Locale.US, carbon.totalEmissions),
                    score(carbon.netZeroProgress)
                )
            },
            impact = strings.get(R.string.advisor_carbon_impact),
            confidence = CONFIDENCE_PLATFORM,
            evidence = evidence,
            sources = emptyList(),
            actionLabel = strings.get(R.string.advisor_esg_gap_action),
            action = InsightAction.ESG
        )
    }

    private fun matchInsights(
        matches: List<MatchedOpportunity>,
        strings: EngineStrings
    ): List<AdvisorInsight> =
        matches.sortedByDescending { it.matchScore }
            .take(MAX_MATCH_INSIGHTS)
            .map { match ->
                val unmet = match.criteria.filter { !it.met }
                val met = match.criteria.filter { it.met }
                AdvisorInsight(
                    id = "match_${match.id}",
                    type = if (unmet.isEmpty()) InsightType.OPPORTUNITY else InsightType.ACTION,
                    priority = if (match.matchScore >= 80) InsightPriority.HIGH else InsightPriority.MEDIUM,
                    title = if (unmet.isEmpty()) {
                        strings.get(R.string.advisor_match_ready_title, match.title)
                    } else {
                        strings.get(R.string.advisor_match_gap_title, match.title)
                    },
                    detail = if (unmet.isEmpty()) {
                        strings.get(
                            R.string.advisor_match_ready_detail,
                            match.criteria.size.toString(),
                            match.title,
                            match.provider,
                            match.amountLabel,
                            match.matchScore.toString()
                        )
                    } else {
                        strings.get(
                            R.string.advisor_match_gap_detail,
                            met.size.toString(),
                            match.criteria.size.toString(),
                            match.title,
                            match.provider,
                            match.amountLabel,
                            unmet.size.toString(),
                            match.matchScore.toString()
                        )
                    },
                    impact = strings.get(
                        R.string.advisor_match_impact,
                        match.approvalProbability.toString(),
                        match.amountLabel,
                        match.applicantCount.toString()
                    ),
                    confidence = CONFIDENCE_PLATFORM,
                    evidence = buildList {
                        add(
                            strings.get(
                                R.string.advisor_match_ev_score,
                                match.matchScore.toString(),
                                match.matchLabel
                            )
                        )
                        unmet.take(3).forEach {
                            add(strings.get(R.string.advisor_match_ev_unmet, it.label))
                        }
                        met.take(2).forEach {
                            add(strings.get(R.string.advisor_match_ev_met, it.label))
                        }
                    },
                    sources = emptyList(),
                    actionLabel = strings.get(R.string.advisor_market_action),
                    action = InsightAction.MARKETPLACE
                )
            }
}
