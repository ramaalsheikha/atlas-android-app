package com.atlas.app.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.app.R
import com.atlas.app.domain.common.onError
import com.atlas.app.domain.common.onSuccess
import com.atlas.app.domain.model.Governorate
import com.atlas.app.domain.model.SmeRegistration
import com.atlas.app.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PickedDocument(
    val uri: String,
    val displayName: String
)

data class SignupUiState(
    val companyName: String = "",
    val crNumber: String = "",
    val businessEmail: String = "",
    val companyPhone: String = "",
    val companyAddress: String = "",
    val governorate: Governorate? = null,
    val sector: String = "",
    val ownerName: String = "",
    val ownerNationalId: String = "",
    val ownerPhone: String = "",
    val ownerEmail: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val termsAccepted: Boolean = false,
    val personalId: PickedDocument? = null,
    val authorizationLetter: PickedDocument? = null,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val errorRes: Int? = null,
    val successMessage: String? = null
)

@HiltViewModel
class SignupViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignupUiState())
    val uiState: StateFlow<SignupUiState> = _uiState.asStateFlow()

    fun onCompanyNameChange(value: String) = updateForm { it.copy(companyName = value) }
    fun onCrNumberChange(value: String) = updateForm { it.copy(crNumber = value) }
    fun onBusinessEmailChange(value: String) = updateForm { it.copy(businessEmail = value) }
    fun onCompanyPhoneChange(value: String) = updateForm { it.copy(companyPhone = value) }
    fun onCompanyAddressChange(value: String) = updateForm { it.copy(companyAddress = value) }
    fun onGovernorateSelected(value: Governorate) = updateForm { it.copy(governorate = value) }
    fun onSectorSelected(value: String) = updateForm { it.copy(sector = value) }
    fun onOwnerNameChange(value: String) = updateForm { it.copy(ownerName = value) }
    fun onOwnerNationalIdChange(value: String) = updateForm { it.copy(ownerNationalId = value) }
    fun onOwnerPhoneChange(value: String) = updateForm { it.copy(ownerPhone = value) }
    fun onOwnerEmailChange(value: String) = updateForm { it.copy(ownerEmail = value) }
    fun onPasswordChange(value: String) = updateForm { it.copy(password = value) }
    fun onConfirmPasswordChange(value: String) = updateForm { it.copy(confirmPassword = value) }
    fun onTermsChange(value: Boolean) = updateForm { it.copy(termsAccepted = value) }
    fun onPersonalIdPicked(document: PickedDocument) = updateForm { it.copy(personalId = document) }
    fun onAuthorizationPicked(document: PickedDocument) = updateForm { it.copy(authorizationLetter = document) }

    fun submit() {
        val state = _uiState.value
        if (state.isSubmitting) return
        val validationError = validate(state)
        if (validationError != null) {
            _uiState.update { it.copy(errorRes = validationError) }
            return
        }
        _uiState.update { it.copy(isSubmitting = true, error = null, errorRes = null) }
        viewModelScope.launch {
            authRepository.registerSme(state.toRegistration())
                .onSuccess { result ->
                    _uiState.update { it.copy(isSubmitting = false, successMessage = result.message) }
                }
                .onError { message ->
                    _uiState.update { it.copy(isSubmitting = false, error = message) }
                }
        }
    }

    private fun validate(state: SignupUiState): Int? = when {
        state.companyName.isBlank() -> R.string.signup_error_company_name
        state.crNumber.isBlank() -> R.string.signup_error_cr_number
        !CrNumberPattern.matches(state.crNumber.trim()) -> R.string.signup_error_cr_number_format
        state.businessEmail.isBlank() -> R.string.signup_error_business_email
        state.companyPhone.isBlank() -> R.string.signup_error_phone
        !PhonePattern.matches(state.companyPhone.trim()) -> R.string.signup_error_phone_format
        state.companyAddress.isBlank() -> R.string.signup_error_address
        state.governorate == null -> R.string.signup_error_governorate
        state.sector.isBlank() -> R.string.signup_error_sector
        state.ownerName.isBlank() -> R.string.signup_error_owner_name
        state.ownerNationalId.isBlank() -> R.string.signup_error_owner_national_id
        !NationalIdPattern.matches(state.ownerNationalId.trim()) -> R.string.signup_error_owner_national_id_format
        state.ownerPhone.isBlank() -> R.string.signup_error_owner_phone
        !PhonePattern.matches(state.ownerPhone.trim()) -> R.string.signup_error_owner_phone_format
        state.ownerEmail.isBlank() -> R.string.signup_error_owner_email
        state.password.length < 8 -> R.string.signup_error_password_length
        state.password != state.confirmPassword -> R.string.signup_error_password_mismatch
        state.personalId == null -> R.string.signup_error_personal_id
        !state.termsAccepted -> R.string.signup_error_terms
        else -> null
    }

    private fun SignupUiState.toRegistration(): SmeRegistration = SmeRegistration(
        companyLegalName = companyName.trim(),
        commercialRegistrationNumber = crNumber.trim(),
        businessEmail = businessEmail.trim(),
        companyPhoneNumber = companyPhone.trim(),
        companyAddress = companyAddress.trim(),
        governorate = requireNotNull(governorate),
        businessSector = sector.trim(),
        ownerFullName = ownerName.trim(),
        ownerNationalId = ownerNationalId.trim(),
        ownerPhoneNumber = ownerPhone.trim(),
        ownerEmail = ownerEmail.trim(),
        password = password,
        confirmPassword = confirmPassword,
        termsAccepted = termsAccepted,
        personalIdUri = requireNotNull(personalId).uri,
        authorizationLetterUri = authorizationLetter?.uri
    )

    private fun updateForm(transform: (SignupUiState) -> SignupUiState) {
        _uiState.update { transform(it).copy(error = null, errorRes = null) }
    }

    companion object {
        private val CrNumberPattern = Regex("\\d{6}")
        private val NationalIdPattern = Regex("\\d{10}")
        private val PhonePattern = Regex("\\+?\\d{10,15}")

        val BusinessSectors = listOf(
            "Manufacturing",
            "Trade & Retail",
            "Technology",
            "Agriculture",
            "Tourism & Hospitality",
            "Construction",
            "Professional Services",
            "Healthcare",
            "Education",
            "Transportation & Logistics",
            "Real Estate",
            "Other"
        )
    }
}
