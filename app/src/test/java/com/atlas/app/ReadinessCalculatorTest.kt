package com.atlas.app

import com.atlas.app.domain.model.Company
import com.atlas.app.domain.model.CompanySummary
import com.atlas.app.domain.model.DocumentItem
import com.atlas.app.domain.model.DocumentStatus
import com.atlas.app.domain.model.EsgRating
import com.atlas.app.domain.model.ExtractionStatus
import com.atlas.app.domain.model.FinancialIdentity
import com.atlas.app.domain.model.KybCatalog
import com.atlas.app.domain.model.ReadinessAction
import com.atlas.app.domain.model.ReadinessBreakdown
import com.atlas.app.domain.model.ReadinessBreakdownCategory
import com.atlas.app.domain.model.ReadinessCheck
import com.atlas.app.domain.model.ReadinessStatus
import com.atlas.app.domain.service.EngineStrings
import com.atlas.app.domain.service.ReadinessCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadinessCalculatorTest {

    private val strings = EngineStrings { id, args -> "$id:" + args.joinToString(":") }

    private fun company(
        status: String = "verified",
        foundedYear: Int? = 2018,
        employeeCount: Int? = 25,
        website: String = "https://example.com"
    ) = Company(
        id = 1,
        accountId = 1,
        name = "Test Co",
        registrationNumber = "CR-1",
        industry = "Manufacturing",
        sector = "Industrial",
        country = "Jordan",
        governorate = "Amman",
        companyType = "LLC",
        foundedYear = foundedYear,
        employeeCount = employeeCount,
        annualRevenue = 750000.0,
        website = website,
        description = "Test",
        womenLed = false,
        youthLed = false,
        status = status,
        fundingReadinessScore = 70.0,
        financialIdentityScore = 72.0,
        esgScore = 60.0,
        phone = "07",
        address = "Amman"
    )

    private fun summary(
        financial: Double? = 72.0,
        readiness: Double? = 70.0,
        esg: Double? = 60.0
    ) = CompanySummary(
        companyId = 1,
        financialIdentityScore = financial,
        fundingReadinessScore = readiness,
        esgScore = esg,
        carbonFootprint = null,
        activeApplications = 1,
        matchedOpportunities = 3,
        pendingDocuments = 2,
        recentActivity = emptyList()
    )

    private fun document(status: DocumentStatus, type: String = "financial_statement") = DocumentItem(
        id = 1,
        name = "Doc",
        type = type,
        status = status,
        extractionStatus = ExtractionStatus.UNKNOWN,
        fileUrl = "",
        fileSize = null,
        verifiedAt = null,
        createdAt = null
    )

    private fun identity(
        creditScore: Double = 70.0,
        debtRatio: Double = 0.4,
        netProfit: Double = 50000.0,
        currentRatio: Double = 1.5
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
        createdAt = null
    )

    @Test
    fun overallScoreMatchesWeightedFormula() {
        val report = ReadinessCalculator.build(
            company = company(),
            summary = summary(),
            financialIdentity = identity(),
            esg = null,
            documents = listOf(document(DocumentStatus.VERIFIED)),
            strings = strings,
            currentYear = 2026
        )
        val docPct = 25
        val expected = Math.round(72.0 * 0.3 + 70.0 * 0.25 + 60.0 * 0.2 + docPct * 0.15 + 100.0 * 0.1).toInt()
        assertEquals(expected, report.overallScore)
        assertEquals(6, report.categories.size)
    }

    @Test
    fun missingDataProducesLowTier() {
        val report = ReadinessCalculator.build(
            company = company(status = "pending", foundedYear = null, employeeCount = null, website = ""),
            summary = null,
            financialIdentity = null,
            esg = null,
            documents = emptyList(),
            strings = strings,
            currentYear = 2026
        )
        assertEquals(strings.get(R.string.readiness_tier_low), report.tierLabel)
        assertTrue(report.overallScore < 50)
        val financial = report.categories.first { it.id == "financial" }
        assertEquals(ReadinessAction.FINANCIAL_IDENTITY, financial.action)
        assertFalse(financial.items.first { it.label == strings.get(R.string.readiness_check_fi_generated) }.met)
    }

    @Test
    fun documentationStatusReflectsVerifiedDocs() {
        val report = ReadinessCalculator.build(
            company = company(),
            summary = summary(),
            financialIdentity = identity(),
            esg = null,
            documents = List(5) { document(DocumentStatus.VERIFIED) },
            strings = strings,
            currentYear = 2026
        )
        val documentation = report.categories.first { it.id == "documentation" }
        assertEquals(ReadinessStatus.STRONG, documentation.status)
        assertEquals(20, documentation.score)
    }

    @Test
    fun creditQualityChecksDebtRatio() {
        val report = ReadinessCalculator.build(
            company = company(),
            summary = summary(),
            financialIdentity = identity(debtRatio = 0.8),
            esg = null,
            documents = emptyList(),
            strings = strings,
            currentYear = 2026
        )
        val credit = report.categories.first { it.id == "credit" }
        assertFalse(credit.items.first { it.label == strings.get(R.string.readiness_check_debt_ratio) }.met)
    }

    @Test
    fun apiBreakdownMapsToReport() {
        val breakdown = ReadinessBreakdown(
            overallScore = 71,
            projectedScore = 83,
            tier = "high",
            categories = listOf(
                ReadinessBreakdownCategory(
                    key = "financial",
                    score = 18.0,
                    maxScore = 25.0,
                    status = ReadinessStatus.GOOD,
                    checks = listOf(
                        ReadinessCheck("financial_identity_generated", true),
                        ReadinessCheck("positive_net_profit", false)
                    )
                )
            )
        )
        val report = ReadinessCalculator.fromApi(
            breakdown = breakdown,
            company = company(),
            summary = summary(),
            financialIdentity = identity(),
            esg = null,
            documents = emptyList(),
            strings = strings,
            currentYear = 2026
        )
        assertEquals(71, report.overallScore)
        assertEquals(strings.get(R.string.readiness_tier_high), report.tierLabel)
        val financial = report.categories.single()
        assertEquals(18, financial.score)
        assertEquals(25, financial.maxScore)
        assertEquals(ReadinessStatus.GOOD, financial.status)
        assertEquals(strings.get(R.string.readiness_check_fi_generated), financial.items.first().label)
        assertTrue(financial.items.first().met)
        assertFalse(financial.items.last().met)
        assertEquals(ReadinessAction.FINANCIAL_IDENTITY, financial.action)
    }

    @Test
    fun tierLabelsMatchThresholds() {
        assertEquals(strings.get(R.string.readiness_tier_excellent), ReadinessCalculator.tierLabel(85, strings))
        assertEquals(strings.get(R.string.readiness_tier_high), ReadinessCalculator.tierLabel(70, strings))
        assertEquals(strings.get(R.string.readiness_tier_medium), ReadinessCalculator.tierLabel(55, strings))
        assertEquals(strings.get(R.string.readiness_tier_low), ReadinessCalculator.tierLabel(30, strings))
    }

    @Test
    fun esgRatingLettersMatchBackendThresholds() {
        assertEquals("AAA", EsgRating.letter(90.0))
        assertEquals("AA", EsgRating.letter(78.0))
        assertEquals("A", EsgRating.letter(66.0))
        assertEquals("BBB", EsgRating.letter(58.0))
        assertEquals("BB", EsgRating.letter(46.0))
        assertEquals("B", EsgRating.letter(36.0))
        assertEquals("CCC", EsgRating.letter(20.0))
        assertNull(EsgRating.letter(null))
    }

    @Test
    fun kybCatalogMatchesByTypeAndName() {
        val financialReq = KybCatalog.requiredDocuments.first { it.key == "income_statement" }
        val licenseReq = KybCatalog.requiredDocuments.first { it.key == "license" }
        val documents = listOf(
            document(DocumentStatus.VERIFIED, type = "income_statement"),
            document(DocumentStatus.PENDING, type = "other").copy(name = "Professional / Business License")
        )
        assertEquals(DocumentStatus.VERIFIED, KybCatalog.match(financialReq, documents)?.status)
        assertEquals(DocumentStatus.PENDING, KybCatalog.match(licenseReq, documents)?.status)
        assertNull(KybCatalog.match(KybCatalog.requiredDocuments.first { it.key == "vat" }, documents))
        assertEquals(12, KybCatalog.requiredCount)
    }
}
