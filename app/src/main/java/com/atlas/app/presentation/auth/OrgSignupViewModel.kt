package com.atlas.app.presentation.auth

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.app.R
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.model.BankRegistration
import com.atlas.app.domain.model.FundingInstitutionRegistration
import com.atlas.app.domain.model.GovernmentRegistration
import com.atlas.app.domain.model.Governorate
import com.atlas.app.domain.model.OrganizationAccountType
import com.atlas.app.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OrgSignupState(
    val organizationName: String = "",
    val license: String = "",
    val department: String = "",
    val website: String = "",
    val contactName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val address: String = "",
    val governorate: Governorate? = null,
    val officerName: String = "",
    val jobTitle: String = "",
    val officerNationalId: String = "",
    val officerEmail: String = "",
    val mobileNumber: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val termsAccepted: Boolean = false,
    val commercialRegister: PickedDocument? = null,
    val employeeId: PickedDocument? = null,
    val assignmentLetter: PickedDocument? = null,
    val isSubmitting: Boolean = false,
    val errorRes: Int? = null,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class OrgSignupViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val accountType: OrganizationAccountType = when (savedStateHandle.get<String>("orgType")) {
        "bank" -> OrganizationAccountType.BANK
        "government" -> OrganizationAccountType.GOVERNMENT
        else -> OrganizationAccountType.FUNDING_INSTITUTION
    }

    private val _uiState = MutableStateFlow(OrgSignupState())
    val uiState: StateFlow<OrgSignupState> = _uiState.asStateFlow()

    fun update(transform: (OrgSignupState) -> OrgSignupState) {
        _uiState.value = transform(_uiState.value).copy(errorRes = null, error = null)
    }

    fun submit() {
        val state = _uiState.value
        val error = validate(state)
        if (error != null) {
            _uiState.value = state.copy(errorRes = error)
            return
        }

        _uiState.value = state.copy(isSubmitting = true, errorRes = null, error = null)
        viewModelScope.launch {
            val result = when (accountType) {
                OrganizationAccountType.BANK -> authRepository.registerBank(
                    BankRegistration(
                        institutionName = state.organizationName.trim(),
                        license = state.license.trim(),
                        email = state.email.trim(),
                        password = state.password,
                        commercialRegisterUri = state.commercialRegister?.uri
                    )
                )
                OrganizationAccountType.GOVERNMENT -> authRepository.registerGovernment(
                    GovernmentRegistration(
                        organizationName = state.organizationName.trim(),
                        department = state.department.trim(),
                        email = state.email.trim(),
                        phoneNumber = state.phoneNumber.trim(),
                        address = state.address.trim(),
                        governorate = state.governorate ?: Governorate.AMMAN,
                        officerName = state.officerName.trim(),
                        jobTitle = state.jobTitle.trim(),
                        officerNationalId = state.officerNationalId.trim(),
                        officerEmail = state.officerEmail.trim(),
                        mobileNumber = state.mobileNumber.trim(),
                        password = state.password,
                        commercialRegisterUri = state.commercialRegister?.uri,
                        employeeIdUri = state.employeeId?.uri,
                        assignmentLetterUri = state.assignmentLetter?.uri
                    )
                )
                OrganizationAccountType.FUNDING_INSTITUTION -> authRepository.registerFundingInstitution(
                    FundingInstitutionRegistration(
                        organizationName = state.organizationName.trim(),
                        website = state.website.trim(),
                        contactPersonName = state.contactName.trim(),
                        email = state.email.trim(),
                        phoneNumber = state.phoneNumber.trim(),
                        password = state.password,
                        confirmPassword = state.confirmPassword,
                        termsAccepted = state.termsAccepted
                    )
                )
            }

            _uiState.value = when (result) {
                is DataResult.Success -> _uiState.value.copy(
                    isSubmitting = false,
                    successMessage = result.data.message
                )
                is DataResult.Error -> _uiState.value.copy(
                    isSubmitting = false,
                    error = result.message
                )
            }
        }
    }

    private fun validate(state: OrgSignupState): Int? {
        if (state.organizationName.isBlank() || state.email.isBlank() || state.password.isBlank()) {
            return R.string.org_signup_error_required
        }
        if (state.password.length < 8) return R.string.org_signup_error_password
        when (accountType) {
            OrganizationAccountType.BANK -> {
                if (state.license.isBlank()) return R.string.org_signup_error_required
            }
            OrganizationAccountType.GOVERNMENT -> {
                if (state.department.isBlank() ||
                    state.officerName.isBlank() ||
                    state.officerNationalId.isBlank() ||
                    state.officerEmail.isBlank() ||
                    state.governorate == null
                ) {
                    return R.string.org_signup_error_required
                }
            }
            OrganizationAccountType.FUNDING_INSTITUTION -> {
                if (state.contactName.isBlank() || state.phoneNumber.isBlank()) {
                    return R.string.org_signup_error_required
                }
                if (state.password != state.confirmPassword) {
                    return R.string.org_signup_error_password_match
                }
                if (!state.termsAccepted) return R.string.org_signup_error_terms
            }
        }
        return null
    }
}
