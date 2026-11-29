package com.atlas.app.domain.model

data class SmeRegistration(
    val companyLegalName: String,
    val commercialRegistrationNumber: String,
    val businessEmail: String,
    val companyPhoneNumber: String,
    val companyAddress: String,
    val governorate: Governorate,
    val businessSector: String,
    val ownerFullName: String,
    val ownerNationalId: String,
    val ownerPhoneNumber: String,
    val ownerEmail: String,
    val password: String,
    val confirmPassword: String,
    val termsAccepted: Boolean,
    val personalIdUri: String,
    val authorizationLetterUri: String?
)
