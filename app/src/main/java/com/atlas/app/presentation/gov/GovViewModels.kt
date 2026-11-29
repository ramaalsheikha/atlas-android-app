package com.atlas.app.presentation.gov

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.common.onError
import com.atlas.app.domain.common.onSuccess
import com.atlas.app.domain.model.FundingProgram
import com.atlas.app.domain.model.GovDashboard
import com.atlas.app.domain.model.GovImpact
import com.atlas.app.domain.repository.GovRepository
import com.atlas.app.domain.repository.ProgramDraft
import com.atlas.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class GovDashboardViewModel @Inject constructor(
    private val govRepository: GovRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<GovDashboard>>(UiState.Loading)
    val uiState: StateFlow<UiState<GovDashboard>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            govRepository.dashboard()
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onError { _uiState.value = UiState.Error(it) }
        }
    }
}

@HiltViewModel
class GovImpactViewModel @Inject constructor(
    private val govRepository: GovRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<GovImpact>>(UiState.Loading)
    val uiState: StateFlow<UiState<GovImpact>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            govRepository.impact()
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onError { _uiState.value = UiState.Error(it) }
        }
    }
}

data class ProgramsState(
    val programs: List<FundingProgram>,
    val updatingId: Int? = null
)

@HiltViewModel
class ProgramsViewModel @Inject constructor(
    private val govRepository: GovRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<ProgramsState>>(UiState.Loading)
    val uiState: StateFlow<UiState<ProgramsState>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            govRepository.programs()
                .onSuccess { _uiState.value = UiState.Success(ProgramsState(it)) }
                .onError { _uiState.value = UiState.Error(it) }
        }
    }

    fun setStatus(id: Int, status: String) {
        val current = (_uiState.value as? UiState.Success)?.data ?: return
        _uiState.value = UiState.Success(current.copy(updatingId = id))
        viewModelScope.launch {
            when (val result = govRepository.updateStatus(id, status)) {
                is DataResult.Error -> _uiState.value = UiState.Success(current.copy(updatingId = null))
                is DataResult.Success -> _uiState.value = UiState.Success(
                    current.copy(
                        programs = current.programs.map { if (it.id == id) result.data else it },
                        updatingId = null
                    )
                )
            }
        }
    }
}

@HiltViewModel
class ProgramDetailViewModel @Inject constructor(
    private val govRepository: GovRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val programId: Int = savedStateHandle.get<String>("programId")?.toIntOrNull() ?: 0

    private val _uiState = MutableStateFlow<UiState<FundingProgram>>(UiState.Loading)
    val uiState: StateFlow<UiState<FundingProgram>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            govRepository.program(programId)
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onError { _uiState.value = UiState.Error(it) }
        }
    }
}

data class ProgramFormState(
    val name: String = "",
    val category: String = "",
    val fundingType: String = "grant",
    val description: String = "",
    val objectives: String = "",
    val organization: String = "",
    val department: String = "",
    val managerName: String = "",
    val managerEmail: String = "",
    val maxBudget: String = "",
    val minFunding: String = "",
    val maxFunding: String = "",
    val maxBeneficiaries: String = "",
    val minBusinessAgeYears: String = "0",
    val maxEmployees: String = "",
    val minRevenue: String = "",
    val industries: String = "",
    val governorates: String = "",
    val requiredDocuments: String = "",
    val openDate: String = "",
    val closeDate: String = "",
    val step: Int = 0,
    val submitting: Boolean = false,
    val error: String? = null,
    val createdId: Int? = null
)

@HiltViewModel
class ProgramBuilderViewModel @Inject constructor(
    private val govRepository: GovRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProgramFormState())
    val state: StateFlow<ProgramFormState> = _state.asStateFlow()

    fun update(transform: (ProgramFormState) -> ProgramFormState) {
        _state.value = transform(_state.value).copy(error = null)
    }

    fun next() {
        _state.value = _state.value.copy(step = (_state.value.step + 1).coerceAtMost(3))
    }

    fun back() {
        _state.value = _state.value.copy(step = (_state.value.step - 1).coerceAtLeast(0))
    }

    fun submit(status: String, invalidName: String, invalidBudget: String, invalidRange: String) {
        val form = _state.value
        val budget = form.maxBudget.toDoubleOrNull() ?: 0.0
        val minTicket = form.minFunding.toDoubleOrNull() ?: 0.0
        val maxTicket = form.maxFunding.toDoubleOrNull() ?: 0.0

        val error = when {
            form.name.isBlank() -> invalidName
            budget <= 0.0 -> invalidBudget
            maxTicket < minTicket -> invalidRange
            else -> null
        }
        if (error != null) {
            _state.value = form.copy(error = error)
            return
        }

        _state.value = form.copy(submitting = true, error = null)
        viewModelScope.launch {
            val draft = ProgramDraft(
                name = form.name.trim(),
                category = form.category.trim(),
                fundingType = form.fundingType.trim().ifBlank { "grant" },
                description = form.description.trim(),
                objectives = form.objectives.trim(),
                organization = form.organization.trim(),
                department = form.department.trim(),
                managerName = form.managerName.trim(),
                managerEmail = form.managerEmail.trim(),
                maxBudget = budget,
                minFunding = minTicket,
                maxFunding = maxTicket,
                maxBeneficiaries = form.maxBeneficiaries.toIntOrNull() ?: 0,
                minBusinessAgeYears = form.minBusinessAgeYears.toIntOrNull() ?: 0,
                maxEmployees = form.maxEmployees.toIntOrNull() ?: 0,
                minRevenue = form.minRevenue.toDoubleOrNull() ?: 0.0,
                industries = splitList(form.industries),
                governorates = splitList(form.governorates),
                requiredDocuments = splitList(form.requiredDocuments),
                openDate = form.openDate.takeIf { it.isNotBlank() },
                closeDate = form.closeDate.takeIf { it.isNotBlank() },
                status = status
            )
            when (val result = govRepository.createProgram(draft)) {
                is DataResult.Error -> _state.value =
                    _state.value.copy(submitting = false, error = result.message)
                is DataResult.Success -> _state.value =
                    _state.value.copy(submitting = false, createdId = result.data.id)
            }
        }
    }

    private fun splitList(value: String): List<String> =
        value.split(",").map { it.trim() }.filter { it.isNotBlank() }
}
