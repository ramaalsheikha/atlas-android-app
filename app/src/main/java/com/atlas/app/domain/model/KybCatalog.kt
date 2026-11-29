package com.atlas.app.domain.model

data class RequiredDocument(
    val key: String,
    val label: String,
    val description: String,
    val required: Boolean,
    val category: String,
    val uploadType: String,
    val matchTypes: List<String>
)

object KybCatalog {

    val requiredDocuments: List<RequiredDocument> = listOf(
        RequiredDocument(
            key = "cr",
            label = "Commercial Registration Certificate",
            description = "Issued by Ministry of Industry & Trade. Must be current and not expired.",
            required = true,
            category = "Company",
            uploadType = "commercial_registration",
            matchTypes = listOf("commercial_registration")
        ),
        RequiredDocument(
            key = "license",
            label = "Professional / Business License",
            description = "Relevant sector license (industrial, commercial, professional).",
            required = true,
            category = "Company",
            uploadType = "other",
            matchTypes = emptyList()
        ),
        RequiredDocument(
            key = "tax",
            label = "Tax Registration Certificate",
            description = "Income Tax Department registration. Must show TIN number.",
            required = true,
            category = "Tax & Finance",
            uploadType = "tax_clearance",
            matchTypes = listOf("tax_clearance")
        ),
        RequiredDocument(
            key = "vat",
            label = "VAT Registration (if applicable)",
            description = "Required if annual revenue exceeds JOD 30,000.",
            required = false,
            category = "Tax & Finance",
            uploadType = "other",
            matchTypes = emptyList()
        ),
        RequiredDocument(
            key = "social",
            label = "Social Security Registration",
            description = "Social Security Corporation certificate for employee registration.",
            required = true,
            category = "Company",
            uploadType = "other",
            matchTypes = emptyList()
        ),
        RequiredDocument(
            key = "aoa",
            label = "Articles of Association",
            description = "For LLC and shareholding companies. Notarized copy.",
            required = false,
            category = "Legal",
            uploadType = "other",
            matchTypes = emptyList()
        ),
        RequiredDocument(
            key = "ownership",
            label = "Ownership / Shareholder Documents",
            description = "Ownership structure and shareholder list with ID copies.",
            required = true,
            category = "Legal",
            uploadType = "other",
            matchTypes = emptyList()
        ),
        RequiredDocument(
            key = "signatory",
            label = "Authorized Signatory Documents",
            description = "Power of attorney or board resolution designating signatories.",
            required = true,
            category = "Legal",
            uploadType = "other",
            matchTypes = emptyList()
        ),
        RequiredDocument(
            key = "id",
            label = "National ID of Owners/Directors",
            description = "Valid Jordanian National ID for all owners with more than a 20% stake.",
            required = true,
            category = "Legal",
            uploadType = "owner_id",
            matchTypes = listOf("owner_id")
        ),
        RequiredDocument(
            key = "bank",
            label = "Bank Account Verification Letter",
            description = "Letter from bank confirming account ownership. IBAN must match.",
            required = true,
            category = "Tax & Finance",
            uploadType = "other",
            matchTypes = emptyList()
        ),
        RequiredDocument(
            key = "income_statement",
            label = "Income Statement (Latest Year)",
            description = "Profit and loss statement showing revenue, costs, and net profit. Audited preferred.",
            required = true,
            category = "Financial",
            uploadType = "income_statement",
            matchTypes = listOf("income_statement")
        ),
        RequiredDocument(
            key = "balance_sheet",
            label = "Balance Sheet (Latest Year)",
            description = "Statement of assets, liabilities, and equity at year end. Audited preferred.",
            required = true,
            category = "Financial",
            uploadType = "balance_sheet",
            matchTypes = listOf("balance_sheet")
        ),
        RequiredDocument(
            key = "cash_flow_statement",
            label = "Cash Flow Statement (Latest Year)",
            description = "Operating, investing, and financing cash flows for the year. Audited preferred.",
            required = true,
            category = "Financial",
            uploadType = "cash_flow_statement",
            matchTypes = listOf("cash_flow_statement")
        ),
        RequiredDocument(
            key = "bank_statement",
            label = "Bank Statements (Last 12 Months)",
            description = "All company bank accounts. PDF format from online banking.",
            required = true,
            category = "Financial",
            uploadType = "bank_statement",
            matchTypes = listOf("bank_statement")
        )
    )

    val categories: List<String> = requiredDocuments.map { it.category }.distinct()

    val requiredCount: Int = requiredDocuments.count { it.required }

    fun match(requirement: RequiredDocument, documents: List<DocumentItem>): DocumentItem? =
        documents.firstOrNull { document ->
            requirement.matchTypes.contains(document.type) ||
                document.name.contains(requirement.label, ignoreCase = true)
        }
}
