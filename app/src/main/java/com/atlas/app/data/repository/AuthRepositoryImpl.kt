package com.atlas.app.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.atlas.app.data.auth.TokenStore
import com.atlas.app.data.remote.AtlasApi
import com.atlas.app.data.remote.dto.LoginRequestDto
import com.atlas.app.data.remote.dto.toDomain
import com.atlas.app.domain.common.DataResult
import com.atlas.app.data.remote.dto.RegisterFundingInstitutionDto
import com.atlas.app.domain.model.BankRegistration
import com.atlas.app.domain.model.FundingInstitutionRegistration
import com.atlas.app.domain.model.GovernmentRegistration
import com.atlas.app.domain.model.RegistrationResult
import com.atlas.app.domain.model.Session
import com.atlas.app.domain.model.SmeRegistration
import com.atlas.app.domain.repository.AuthRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: AtlasApi,
    private val tokenStore: TokenStore,
    @param:ApplicationContext private val context: Context
) : AuthRepository {

    override suspend fun login(email: String, password: String): DataResult<Session> =
        when (val result = safeApiCall { api.login(LoginRequestDto(email, password)) }) {
            is DataResult.Success -> {
                val session = result.data.toDomain(email)
                if (session == null) {
                    DataResult.Error("Sign-in succeeded but no token was returned.")
                } else {
                    tokenStore.save(session)
                    DataResult.Success(session)
                }
            }
            is DataResult.Error -> result
        }

    override suspend fun registerSme(registration: SmeRegistration): DataResult<RegistrationResult> {
        val personalId = filePart(registration.personalIdUri, "PersonalIdDocument")
            ?: return DataResult.Error("Could not read the selected ID document.")
        val authorization = registration.authorizationLetterUri?.let {
            filePart(it, "AuthorizationLetterDocument")
                ?: return DataResult.Error("Could not read the authorization letter.")
        }
        return when (val result = safeApiCall {
            api.registerSme(
                companyLegalName = registration.companyLegalName.part(),
                commercialRegistrationNumber = registration.commercialRegistrationNumber.part(),
                businessEmail = registration.businessEmail.part(),
                companyPhoneNumber = registration.companyPhoneNumber.part(),
                companyAddress = registration.companyAddress.part(),
                governorate = registration.governorate.apiValue.toString().part(),
                businessSector = registration.businessSector.part(),
                ownerFullName = registration.ownerFullName.part(),
                ownerNationalId = registration.ownerNationalId.part(),
                ownerPhoneNumber = registration.ownerPhoneNumber.part(),
                ownerEmail = registration.ownerEmail.part(),
                password = registration.password.part(),
                confirmPassword = registration.confirmPassword.part(),
                termsAccepted = registration.termsAccepted.toString().part(),
                personalIdDocument = personalId,
                authorizationLetterDocument = authorization
            )
        }) {
            is DataResult.Success -> DataResult.Success(result.data.toDomain())
            is DataResult.Error -> result
        }
    }

    override suspend fun registerBank(registration: BankRegistration): DataResult<RegistrationResult> {
        val document = registration.commercialRegisterUri?.let {
            filePart(it, "CommercialRegisterDocument")
                ?: return DataResult.Error("Could not read the commercial register document.")
        }
        val fields = mapOf(
            "InstitutionName" to registration.institutionName,
            "License" to registration.license,
            "Email" to registration.email,
            "Password" to registration.password
        ).mapValues { (_, value) -> value.part() }

        return when (val result = safeApiCall { api.registerBank(fields, document) }) {
            is DataResult.Success -> DataResult.Success(result.data.toDomain())
            is DataResult.Error -> result
        }
    }

    override suspend fun registerGovernment(
        registration: GovernmentRegistration
    ): DataResult<RegistrationResult> {
        val commercialRegister = registration.commercialRegisterUri?.let {
            filePart(it, "CommercialRegisterDocument")
                ?: return DataResult.Error("Could not read the commercial register document.")
        }
        val employeeId = registration.employeeIdUri?.let {
            filePart(it, "EmployeeIdDocument")
                ?: return DataResult.Error("Could not read the employee ID document.")
        }
        val assignmentLetter = registration.assignmentLetterUri?.let {
            filePart(it, "AssignmentLetterDocument")
                ?: return DataResult.Error("Could not read the assignment letter.")
        }
        val fields = mapOf(
            "OrganizationName" to registration.organizationName,
            "Department" to registration.department,
            "Email" to registration.email,
            "PhoneNumber" to registration.phoneNumber,
            "Address" to registration.address,
            "Governorate" to registration.governorate.apiValue.toString(),
            "OfficerName" to registration.officerName,
            "JobTitle" to registration.jobTitle,
            "OfficerNationalId" to registration.officerNationalId,
            "OfficerEmail" to registration.officerEmail,
            "MobileNumber" to registration.mobileNumber,
            "Password" to registration.password
        ).mapValues { (_, value) -> value.part() }

        return when (
            val result = safeApiCall {
                api.registerGovernment(fields, commercialRegister, employeeId, assignmentLetter)
            }
        ) {
            is DataResult.Success -> DataResult.Success(result.data.toDomain())
            is DataResult.Error -> result
        }
    }

    override suspend fun registerFundingInstitution(
        registration: FundingInstitutionRegistration
    ): DataResult<RegistrationResult> = when (
        val result = safeApiCall {
            api.registerFundingInstitution(
                RegisterFundingInstitutionDto(
                    organizationName = registration.organizationName,
                    website = registration.website?.takeIf { it.isNotBlank() },
                    contactPersonName = registration.contactPersonName,
                    email = registration.email,
                    phoneNumber = registration.phoneNumber,
                    password = registration.password,
                    confirmPassword = registration.confirmPassword,
                    termsAccepted = registration.termsAccepted
                )
            )
        }
    ) {
        is DataResult.Success -> DataResult.Success(result.data.toDomain())
        is DataResult.Error -> result
    }

    override suspend fun signOut() {
        tokenStore.clear()
    }

    private fun String.part(): RequestBody = toRequestBody("text/plain".toMediaType())

    private suspend fun filePart(uriString: String, fieldName: String): MultipartBody.Part? =
        withContext(Dispatchers.IO) {
            try {
                val uri = Uri.parse(uriString)
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@withContext null
                val body = bytes.toRequestBody("application/pdf".toMediaType())
                MultipartBody.Part.createFormData(fieldName, displayName(uri), body)
            } catch (e: Exception) {
                null
            }
        }

    private fun displayName(uri: Uri): String {
        var name = uri.lastPathSegment?.substringAfterLast('/') ?: "document.pdf"
        context.contentResolver
            .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) name = cursor.getString(index)
                }
            }
        return name
    }
}
