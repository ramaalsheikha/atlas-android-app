package com.atlas.app.presentation.esg

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.common.onError
import com.atlas.app.domain.common.onSuccess
import com.atlas.app.domain.model.EsgAssessment
import com.atlas.app.domain.model.EsgInput
import com.atlas.app.domain.repository.AssessmentRepository
import com.atlas.app.domain.repository.CompanyRepository
import com.atlas.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EsgData(
    val companyId: Int,
    val latest: EsgAssessment?
)

data class EsgWizardState(
    val step: Int = 1,
    val renewableEnergyPct: String = "",
    val wasteRecyclingPct: String = "",
    val waterUsageReduction: String = "",
    val employeeDiversityPct: String = "",
    val employeeTrainingHours: String = "",
    val communityInvestment: String = "",
    val boardIndependencePct: String = "",
    val antiCorruptionPolicy: Boolean = false,
    val transparencyReport: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val result: EsgAssessment? = null
)

@HiltViewModel
class EsgViewModel @Inject constructor(
    private val companyRepository: CompanyRepository,
    private val assessmentRepository: AssessmentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<EsgData>>(UiState.Loading)
    val uiState: StateFlow<UiState<EsgData>> = _uiState.asStateFlow()

    private val _wizardState = MutableStateFlow(EsgWizardState())
    val wizardState: StateFlow<EsgWizardState> = _wizardState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            when (val companyResult = companyRepository.myCompany()) {
                is DataResult.Success -> {
                    val companyId = companyResult.data.id
                    assessmentRepository.esgAssessment(companyId)
                        .onSuccess { latest ->
                            _uiState.value = UiState.Success(EsgData(companyId, latest))
                        }
                        .onError { _uiState.value = UiState.Error(it) }
                }
                is DataResult.Error -> _uiState.value = UiState.Error(companyResult.message)
            }
        }
    }

    fun onFieldChange(update: (EsgWizardState) -> EsgWizardState) {
        _wizardState.update { update(it).copy(error = null) }
    }

    fun nextStep() = _wizardState.update { it.copy(step = (it.step + 1).coerceAtMost(4)) }

    fun previousStep() = _wizardState.update { it.copy(step = (it.step - 1).coerceAtLeast(1)) }

    fun submit() {
        val data = (_uiState.value as? UiState.Success)?.data ?: return
        val form = _wizardState.value
        if (form.isSubmitting) return
        _wizardState.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            assessmentRepository.createEsgAssessment(
                data.companyId,
                EsgInput(
                    renewableEnergyPct = form.renewableEnergyPct.toDoubleOrNull(),
                    wasteRecyclingPct = form.wasteRecyclingPct.toDoubleOrNull(),
                    waterUsageReduction = form.waterUsageReduction.toDoubleOrNull(),
                    employeeDiversityPct = form.employeeDiversityPct.toDoubleOrNull(),
                    employeeTrainingHours = form.employeeTrainingHours.toDoubleOrNull(),
                    communityInvestment = form.communityInvestment.toDoubleOrNull(),
                    boardIndependencePct = form.boardIndependencePct.toDoubleOrNull(),
                    antiCorruptionPolicy = form.antiCorruptionPolicy,
                    transparencyReport = form.transparencyReport
                )
            )
                .onSuccess { assessment ->
                    _wizardState.update { it.copy(isSubmitting = false, result = assessment) }
                    _uiState.value = UiState.Success(data.copy(latest = assessment))
                }
                .onError { message ->
                    _wizardState.update { it.copy(isSubmitting = false, error = message) }
                }
        }
    }

    fun restart() {
        _wizardState.value = EsgWizardState()
    }
}
