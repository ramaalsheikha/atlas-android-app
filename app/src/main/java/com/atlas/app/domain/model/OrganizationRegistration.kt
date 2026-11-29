package com.atlas.app.domain.model

enum class OrganizationAccountType {
    BANK,
    GOVERNMENT,
    FUNDING_INSTITUTION
}

data class BankRegistration(
    val institutionName: String,
    val license: String,
    val email: String,
    val password: String,
    val commercialRegisterUri: String?
)

data class GovernmentRegistration(
    val organizationName: String,
    val department: String,
    val email: String,
    val phoneNumber: String,
    val address: String,
    val governorate: Governorate,
    val officerName: String,
    val jobTitle: String,
    val officerNationalId: String,
    val officerEmail: String,
    val mobileNumber: String,
    val password: String,
    val commercialRegisterUri: String?,
    val employeeIdUri: String?,
    val assignmentLetterUri: String?
)

data class FundingInstitutionRegistration(
    val organizationName: String,
    val website: String?,
    val contactPersonName: String,
    val email: String,
    val phoneNumber: String,
    val password: String,
    val confirmPassword: String,
    val termsAccepted: Boolean
)
