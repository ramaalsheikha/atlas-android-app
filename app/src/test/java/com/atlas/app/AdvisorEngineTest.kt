package com.atlas.app

import com.atlas.app.domain.model.Company
import com.atlas.app.domain.model.CompanySummary
import com.atlas.app.domain.model.DocumentItem
import com.atlas.app.domain.model.DocumentStatus
import com.atlas.app.domain.model.EsgAssessment
import com.atlas.app.domain.model.ExtractionStatus
import com.atlas.app.domain.model.FinancialDataStatus
import com.atlas.app.domain.model.FinancialIdentity
import com.atlas.app.domain.model.FinancialSlot
import com.atlas.app.domain.model.InsightPriority
import com.atlas.app.domain.model.InsightType
import com.atlas.app.domain.service.AdvisorEngine
import com.atlas.app.domain.service.EngineStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdvisorEngineTest {

    private val strings = EngineStrings { id, args -> "$id:" + args.joinToString(":") }

    private fun company() = Company(
        id = 1,
        accountId = 1,
        name = "Test Co",
        registrationNumber = "CR-1",
        industry = "Manufacturing",
        sector = "Industrial",
        country = "Jordan",
        governorate = "Amman",
        companyType = "LLC",
        foundedYear = 2018,
        employeeCount = 25,
        annualRevenue = 750000.0,
        website = "",
        description = "",
        womenLed = false,
        youthLed = false,
        status = "verified",
        fundingReadinessScore = 70.0,
        financialIdentityScore = 72.0,
        esgScore = 60.0,
        phone = "",
        address = ""
    )

    private fun summary() = CompanySummary(
        companyId = 1,
        financialIdentityScore = 72.0,
        fundingReadinessScore = 70.0,
        esgScore = 60.0,
        carbonFootprint = null,
        activeApplications = 0,
        matchedOpportunities = 0,
        pendingDocuments = 0,
        recentActivity = emptyList()
    )

    private fun identity(
        debtRatio: Double = 0.4,
        currentRatio: Double = 1.5,
        netProfit: Double = 50000.0,
        creditScore: Double = 68.0
    ) = FinancialIdentity(
        id = 1,
        companyId = 1,
        overallScore = 72.0,
        creditScore = creditScore,
        liquidityScore = 60.0,
        solvencyScore = 65.0,
        profitabilityScore = 62.0,
        riskScore = 68.0,
        fundingReadiness = "high",
        revenue = 750000.0,
        netProfit = netProfit,
        totalAssets = 500000.0,
        totalLiabilities = 200000.0,
        cashFlow = 90000.0,
        debtRatio = debtRatio,
        currentRatio = currentRatio,
        aiInsights = "",
        createdAt = "2026-07-01T10:00:00Z"
    )

    private fun slot(
        value: Double?,
        source: String? = "income_statement",
        documentId: Int? = 10,
        period: String? = "2025",
        estimated: Boolean = false
    ) = FinancialSlot(value, source, documentId, period, estimated)

    private fun financialData(
        revenue: Double? = 750000.0,
        netProfit: Double? = 50000.0,
        totalAssets: Double? = 500000.0,
        totalLiabilities: Double? = 200000.0,
        cashFlow: Double? = 90000.0,
        currentAssets: Double? = 180000.0,
        currentLiabilities: Double? = 120000.0,
        cashFlowEstimated: Boolean = false,
        periodMismatch: List<String> = emptyList()
    ) = FinancialDataStatus(
        revenue = slot(revenue),
        netProfit = slot(netProfit),
        totalAssets = slot(totalAssets, source = "balance_sheet", documentId = 11),
        totalLiabilities = slot(totalLiabilities, source = "balance_sheet", documentId = 11),
        cashFlow = slot(
            cashFlow,
            source = if (cashFlowEstimated) "bank_statement" else "cash_flow_statement",
            documentId = 12,
            estimated = cashFlowEstimated
        ),
        currentAssets = slot(currentAssets, source = "balance_sheet", documentId = 11),
        currentLiabilities = slot(currentLiabilities, source = "balance_sheet", documentId = 11),
        complete = revenue != null && netProfit != null && totalAssets != null
            && totalLiabilities != null && cashFlow != null,
        periodMismatch = periodMismatch
    )

    private fun document(
        id: Int = 1,
        status: DocumentStatus = DocumentStatus.VERIFIED,
        extractionStatus: ExtractionStatus = ExtractionStatus.CONFIRMED
    ) = DocumentItem(
        id = id,
        name = "Doc $id",
        type = "financial_statement",
        status = status,
        extractionStatus = extractionStatus,
        fileUrl = "",
        fileSize = null,
        verifiedAt = "2026-07-02T10:00:00Z",
        createdAt = "2026-07-01T10:00:00Z"
    )

    private fun build(
        summary: CompanySummary? = summary(),
        financialIdentity: FinancialIdentity? = identity(),
        financialData: FinancialDataStatus? = financialData(),
        esg: EsgAssessment? = null,
        documents: List<DocumentItem> = listOf(document())
    ) = AdvisorEngine.build(
        company = company(),
        summary = summary,
        financialIdentity = financialIdentity,
        financialData = financialData,
        esg = esg,
        carbon = null,
        documents = documents,
        matches = emptyList(),
        strings = strings
    )

    @Test
    fun noDocumentsProducesCriticalInsightAndNothingDocumentDerived() {
        val insights = AdvisorEngine.build(
            company = company(),
            summary = null,
            financialIdentity = null,
            financialData = null,
            esg = null,
            carbon = null,
            documents = emptyList(),
            matches = emptyList(),
            strings = strings
        )

        val empty = insights.first { it.id == "no_documents" }
        assertEquals(InsightPriority.CRITICAL, empty.priority)
        assertTrue(insights.none { it.id == "debt_ratio_above_limit" })
        assertTrue(insights.none { it.id == "debt_ratio_within_limit" })
        assertTrue(insights.none { it.id == "financial_data_incomplete" })
    }

    @Test
    fun missingFinancialFiguresAreReportedWithTheDocumentThatSuppliesThem() {
        val insights = build(financialData = financialData(cashFlow = null))
        val missing = insights.first { it.id == "financial_data_incomplete" }

        assertEquals(InsightPriority.HIGH, missing.priority)
        assertEquals(100, missing.confidence)
        assertTrue(missing.evidence.any { it.contains(R.string.fd_slot_cash_flow.toString()) })
        assertTrue(missing.sources.isNotEmpty())
    }

    @Test
    fun noFiguresAtAllIsCritical() {
        val insights = build(
            financialData = financialData(
                revenue = null,
                netProfit = null,
                totalAssets = null,
                totalLiabilities = null,
                cashFlow = null,
                currentAssets = null,
                currentLiabilities = null
            )
        )
        val missing = insights.first { it.id == "financial_data_incomplete" }
        assertEquals(InsightPriority.CRITICAL, missing.priority)
        assertTrue(missing.sources.isEmpty())
    }

    @Test
    fun estimatedFigureLowersConfidenceAndIsDisclosed() {
        val insights = build(financialData = financialData(cashFlowEstimated = true))
        val estimated = insights.first { it.id == "financial_values_estimated" }

        assertEquals(75, estimated.confidence)
        assertTrue(estimated.sources.any { it.estimated })
    }

    @Test
    fun periodMismatchIsRaisedFromExtractionMetadata() {
        val insights = build(
            financialData = financialData(periodMismatch = listOf("income_statement 2024", "balance_sheet 2025"))
        )
        val mismatch = insights.first { it.id == "financial_period_mismatch" }

        assertEquals(InsightType.RISK, mismatch.type)
        assertEquals(2, mismatch.evidence.size)
    }

    @Test
    fun debtRatioUsesTheAtlasSixtyPercentThresholdNotAnInventedOne() {
        val above = build(financialIdentity = identity(debtRatio = 0.62))
            .first { it.id == "debt_ratio_above_limit" }
        assertEquals(InsightPriority.HIGH, above.priority)

        val severe = build(financialIdentity = identity(debtRatio = 0.8))
            .first { it.id == "debt_ratio_above_limit" }
        assertEquals(InsightPriority.CRITICAL, severe.priority)

        val within = build(financialIdentity = identity(debtRatio = 0.4))
            .first { it.id == "debt_ratio_within_limit" }
        assertEquals(InsightType.ACHIEVEMENT, within.type)
    }

    @Test
    fun debtRatioInsightCitesTheBalanceSheetItWasCalculatedFrom() {
        val insight = build(financialIdentity = identity(debtRatio = 0.62))
            .first { it.id == "debt_ratio_above_limit" }

        assertTrue(insight.sources.any { it.docType == "balance_sheet" })
        assertEquals(95, insight.confidence)
    }

    @Test
    fun debtRatioFallsBackToPlatformConfidenceWithoutExtractionProvenance() {
        val insight = build(financialData = null, financialIdentity = identity(debtRatio = 0.62))
            .first { it.id == "debt_ratio_above_limit" }

        assertTrue(insight.sources.isEmpty())
        assertEquals(90, insight.confidence)
    }

    @Test
    fun negativeNetProfitIsRaisedAsRisk() {
        val insights = build(
            financialData = financialData(netProfit = -20000.0),
            financialIdentity = identity(netProfit = -20000.0)
        )
        val insight = insights.first { it.id == "net_profit_not_positive" }
        assertEquals(InsightType.RISK, insight.type)
    }

    @Test
    fun currentRatioBelowOneIsRaisedAndAboveOneIsSilent() {
        val below = build(financialIdentity = identity(currentRatio = 0.8))
        assertNotNull(below.firstOrNull { it.id == "current_ratio_below_floor" })

        val healthy = build(financialIdentity = identity(currentRatio = 1.5))
        assertNull(healthy.firstOrNull { it.id == "current_ratio_below_floor" })
    }

    @Test
    fun missingEsgAssessmentNeverReportsAScore() {
        val insight = build(esg = null).first { it.id == "esg_not_assessed" }

        assertEquals(InsightType.ACTION, insight.type)
        assertFalse(insight.detail.contains("/100"))
    }

    @Test
    fun rejectedDocumentsAreCriticalAndNamed() {
        val insights = build(
            documents = listOf(document(id = 5, status = DocumentStatus.REJECTED))
        )
        val insight = insights.first { it.id == "documents_rejected" }

        assertEquals(InsightPriority.CRITICAL, insight.priority)
        assertTrue(insight.evidence.contains("Doc 5"))
        assertEquals(5, insight.sources.single().documentId)
    }

    @Test
    fun unconfirmedExtractionsAreSurfacedForReview() {
        val insights = build(
            documents = listOf(document(id = 7, extractionStatus = ExtractionStatus.PENDING_REVIEW))
        )
        assertNotNull(insights.firstOrNull { it.id == "extraction_pending_review" })
    }

    @Test
    fun completeDataWithoutIdentityPromptsGeneration() {
        val insights = build(financialIdentity = null)
        val insight = insights.first { it.id == "financial_identity_ready" }

        assertEquals(InsightType.OPPORTUNITY, insight.type)
        assertTrue(insight.sources.isNotEmpty())
    }

    @Test
    fun insightsAreOrderedByPriorityThenConfidence() {
        val insights = build(
            financialData = financialData(cashFlow = null),
            documents = listOf(document(id = 5, status = DocumentStatus.REJECTED))
        )
        val order = listOf(
            InsightPriority.CRITICAL,
            InsightPriority.HIGH,
            InsightPriority.MEDIUM,
            InsightPriority.LOW
        )
        val positions = insights.map { order.indexOf(it.priority) }
        assertEquals(positions.sorted(), positions)
    }

    @Test
    fun lastAnalyzedUsesTheMostRecentRealTimestamp() {
        val analyzed = AdvisorEngine.lastAnalyzedAt(
            financialIdentity = identity(),
            esg = null,
            carbon = null,
            documents = listOf(document())
        )
        assertEquals("2026-07-02T10:00:00Z", analyzed)
    }

    @Test
    fun lastAnalyzedIsNullWithoutAnyRecord() {
        val analyzed = AdvisorEngine.lastAnalyzedAt(
            financialIdentity = null,
            esg = null,
            carbon = null,
            documents = emptyList()
        )
        assertNull(analyzed)
    }
}
