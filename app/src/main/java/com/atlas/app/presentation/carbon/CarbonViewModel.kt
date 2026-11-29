package com.atlas.app.presentation.carbon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.app.R
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.common.onError
import com.atlas.app.domain.common.onSuccess
import com.atlas.app.domain.model.CarbonInput
import com.atlas.app.domain.model.CarbonRecord
import com.atlas.app.domain.repository.AssessmentRepository
import com.atlas.app.domain.repository.CompanyRepository
import com.atlas.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Calendar
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CarbonData(
    val companyId: Int,
    val latest: CarbonRecord?
)

data class CarbonFormState(
    val year: String = Calendar.getInstance().get(Calendar.YEAR).toString(),
    val netZeroTarget: String = "2040",
    val fuelCombustion: String = "",
    val companyFleet: String = "",
    val onSiteHeating: String = "",
    val purchasedElectricity: String = "",
    val steamHeatCooling: String = "",
    val supplyChain: String = "",
    val businessTravel: String = "",
    val logistics: String = "",
    val wasteGenerated: String = "",
    val otherValueChain: String = "",
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val errorRes: Int? = null,
    val result: CarbonRecord? = null
) {
    val scope1Total: Double
        get() = listOf(fuelCombustion, companyFleet, onSiteHeating).sumOf { it.toDoubleOrNull() ?: 0.0 }

    val scope2Total: Double
        get() = listOf(purchasedElectricity, steamHeatCooling).sumOf { it.toDoubleOrNull() ?: 0.0 }

    val scope3Total: Double
        get() = listOf(supplyChain, businessTravel, logistics, wasteGenerated, otherValueChain)
            .sumOf { it.toDoubleOrNull() ?: 0.0 }

    val grandTotal: Double get() = scope1Total + scope2Total + scope3Total

    val isValid: Boolean get() = year.toIntOrNull() != null && grandTotal > 0.0
}

@HiltViewModel
class CarbonViewModel @Inject constructor(
    private val companyRepository: CompanyRepository,
    private val assessmentRepository: AssessmentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<CarbonData>>(UiState.Loading)
    val uiState: StateFlow<UiState<CarbonData>> = _uiState.asStateFlow()

    private val _formState = MutableStateFlow(CarbonFormState())
    val formState: StateFlow<CarbonFormState> = _formState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            when (val companyResult = companyRepository.myCompany()) {
                is DataResult.Success -> {
                    val companyId = companyResult.data.id
                    assessmentRepository.carbonRecord(companyId)
                        .onSuccess { latest ->
                            _uiState.value = UiState.Success(CarbonData(companyId, latest))
                        }
                        .onError { _uiState.value = UiState.Error(it) }
                }
                is DataResult.Error -> _uiState.value = UiState.Error(companyResult.message)
            }
        }
    }

    fun onFieldChange(update: (CarbonFormState) -> CarbonFormState) {
        _formState.update { update(it).copy(error = null, errorRes = null) }
    }

    fun submit() {
        val data = (_uiState.value as? UiState.Success)?.data ?: return
        val form = _formState.value
        if (form.isSubmitting) return
        val year = form.year.toIntOrNull()
        if (year == null || !form.isValid) {
            _formState.update { it.copy(errorRes = R.string.carbon_error_invalid) }
            return
        }
        _formState.update { it.copy(isSubmitting = true, error = null, errorRes = null) }
        viewModelScope.launch {
            assessmentRepository.createCarbonRecord(
                data.companyId,
                CarbonInput(
                    year = year,
                    scope1Emissions = form.scope1Total,
                    scope2Emissions = form.scope2Total,
                    scope3Emissions = form.scope3Total,
                    netZeroTarget = form.netZeroTarget.toIntOrNull()
                )
            )
                .onSuccess { record ->
                    _formState.update { it.copy(isSubmitting = false, result = record) }
                    _uiState.value = UiState.Success(data.copy(latest = record))
                }
                .onError { message ->
                    _formState.update { it.copy(isSubmitting = false, error = message) }
                }
        }
    }

    fun restart() {
        _formState.value = CarbonFormState()
    }
}
