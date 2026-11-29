package com.atlas.app.presentation.financial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.app.R
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.common.onError
import com.atlas.app.domain.common.onSuccess
import com.atlas.app.domain.model.FinancialDataStatus
import com.atlas.app.domain.model.FinancialIdentity
import com.atlas.app.domain.model.FinancialIdentityInput
import com.atlas.app.domain.repository.AssessmentRepository
import com.atlas.app.domain.repository.CompanyRepository
import com.atlas.app.domain.repository.ExtractionRepository
import com.atlas.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FinancialIdentityData(
    val companyId: Int,
    val identity: FinancialIdentity?,
    val docStatus: FinancialDataStatus?,
    val aiEnabled: Boolean
)

data class FinancialFormState(
    val revenue: String = "",
    val netProfit: String = "",
    val totalAssets: String = "",
    val totalLiabilities: String = "",
    val cashFlow: String = "",
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val errorRes: Int? = null
) {
    val isValid: Boolean
        get() = listOf(revenue, netProfit, totalAssets, totalLiabilities, cashFlow)
            .all { it.toDoubleOrNull() != null }
}

data class DocsGenerationState(
    val isGenerating: Boolean = false,
    val error: String? = null,
    val generated: Boolean = false
)

@HiltViewModel
class FinancialIdentityViewModel @Inject constructor(
    private val companyRepository: CompanyRepository,
    private val assessmentRepository: AssessmentRepository,
    private val extractionRepository: ExtractionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<FinancialIdentityData>>(UiState.Loading)
    val uiState: StateFlow<UiState<FinancialIdentityData>> = _uiState.asStateFlow()

    private val _formState = MutableStateFlow(FinancialFormState())
    val formState: StateFlow<FinancialFormState> = _formState.asStateFlow()

    private val _docsState = MutableStateFlow(DocsGenerationState())
    val docsState: StateFlow<DocsGenerationState> = _docsState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            when (val companyResult = companyRepository.myCompany()) {
                is DataResult.Success -> {
                    val companyId = companyResult.data.id
                    val identityDeferred = async { assessmentRepository.financialIdentity(companyId) }
                    val configDeferred = async { extractionRepository.appConfig() }
                    val statusDeferred = async { assessmentRepository.financialDataStatus(companyId) }

                    when (val identityResult = identityDeferred.await()) {
                        is DataResult.Success -> {
                            val aiEnabled = when (val configResult = configDeferred.await()) {
                                is DataResult.Success -> configResult.data.aiEnabled
                                is DataResult.Error -> false
                            }
                            val docStatus = (statusDeferred.await() as? DataResult.Success)?.data
                            _uiState.value = UiState.Success(
                                FinancialIdentityData(
                                    companyId = companyId,
                                    identity = identityResult.data,
                                    docStatus = docStatus,
                                    aiEnabled = aiEnabled
                                )
                            )
                        }
                        is DataResult.Error -> _uiState.value = UiState.Error(identityResult.message)
                    }
                }
                is DataResult.Error -> _uiState.value = UiState.Error(companyResult.message)
            }
        }
    }

    fun onRevenueChange(value: String) = _formState.update { it.copy(revenue = value, error = null, errorRes = null) }
    fun onNetProfitChange(value: String) = _formState.update { it.copy(netProfit = value, error = null, errorRes = null) }
    fun onTotalAssetsChange(value: String) = _formState.update { it.copy(totalAssets = value, error = null, errorRes = null) }
    fun onTotalLiabilitiesChange(value: String) = _formState.update { it.copy(totalLiabilities = value, error = null, errorRes = null) }
    fun onCashFlowChange(value: String) = _formState.update { it.copy(cashFlow = value, error = null, errorRes = null) }

    fun submit() {
        val data = (_uiState.value as? UiState.Success)?.data ?: return
        val form = _formState.value
        if (form.isSubmitting) return
        if (!form.isValid) {
            _formState.update { it.copy(errorRes = R.string.fi_error_invalid) }
            return
        }
        _formState.update { it.copy(isSubmitting = true, error = null, errorRes = null) }
        viewModelScope.launch {
            assessmentRepository.generateFinancialIdentity(
                data.companyId,
                FinancialIdentityInput(
                    revenue = form.revenue.toDouble(),
                    netProfit = form.netProfit.toDouble(),
                    totalAssets = form.totalAssets.toDouble(),
                    totalLiabilities = form.totalLiabilities.toDouble(),
                    cashFlow = form.cashFlow.toDouble()
                )
            )
                .onSuccess { identity ->
                    _formState.update { it.copy(isSubmitting = false) }
                    _uiState.value = UiState.Success(data.copy(identity = identity))
                }
                .onError { message ->
                    _formState.update { it.copy(isSubmitting = false, error = message) }
                }
        }
    }

    fun generateFromDocuments() {
        val data = (_uiState.value as? UiState.Success)?.data ?: return
        if (_docsState.value.isGenerating) return
        _docsState.value = DocsGenerationState(isGenerating = true)
        viewModelScope.launch {
            assessmentRepository.generateFinancialIdentityFromDocuments(data.companyId)
                .onSuccess { identity ->
                    val docStatus = (assessmentRepository.financialDataStatus(data.companyId)
                        as? DataResult.Success)?.data ?: data.docStatus
                    _uiState.value = UiState.Success(data.copy(identity = identity, docStatus = docStatus))
                    _docsState.value = DocsGenerationState(generated = true)
                }
                .onError { message ->
                    _docsState.value = DocsGenerationState(error = message)
                }
        }
    }

    fun consumeGenerated() {
        _docsState.update { it.copy(generated = false) }
    }

    fun dismissDocsError() {
        _docsState.update { it.copy(error = null) }
    }
}
