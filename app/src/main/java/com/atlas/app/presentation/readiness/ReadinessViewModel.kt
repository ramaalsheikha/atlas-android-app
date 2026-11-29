package com.atlas.app.presentation.readiness

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.model.ReadinessReport
import com.atlas.app.domain.repository.AssessmentRepository
import com.atlas.app.domain.repository.CompanyRepository
import com.atlas.app.domain.service.EngineStrings
import com.atlas.app.domain.service.ReadinessCalculator
import com.atlas.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ReadinessViewModel @Inject constructor(
    @ApplicationContext context: Context,
    private val companyRepository: CompanyRepository,
    private val assessmentRepository: AssessmentRepository
) : ViewModel() {

    private val strings = EngineStrings { id, args -> context.getString(id, *args) }

    private val _uiState = MutableStateFlow<UiState<ReadinessReport>>(UiState.Loading)
    val uiState: StateFlow<UiState<ReadinessReport>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            when (val companyResult = companyRepository.myCompany()) {
                is DataResult.Success -> {
                    val company = companyResult.data
                    val summaryDeferred = async { companyRepository.summary(company.id) }
                    val identityDeferred = async { assessmentRepository.financialIdentity(company.id) }
                    val esgDeferred = async { assessmentRepository.esgAssessment(company.id) }
                    val documentsDeferred = async { companyRepository.documents(company.id) }

                    val summary = (summaryDeferred.await() as? DataResult.Success)?.data
                    val identity = (identityDeferred.await() as? DataResult.Success)?.data
                    val esg = (esgDeferred.await() as? DataResult.Success)?.data
                    val documents = (documentsDeferred.await() as? DataResult.Success)?.data.orEmpty()

                    val breakdown = summary?.readinessBreakdown
                    val report = if (breakdown != null) {
                        ReadinessCalculator.fromApi(
                            breakdown = breakdown,
                            company = company,
                            summary = summary,
                            financialIdentity = identity,
                            esg = esg,
                            documents = documents,
                            strings = strings
                        )
                    } else {
                        ReadinessCalculator.build(
                            company = company,
                            summary = summary,
                            financialIdentity = identity,
                            esg = esg,
                            documents = documents,
                            strings = strings
                        )
                    }
                    _uiState.value = UiState.Success(report)
                }
                is DataResult.Error -> _uiState.value = UiState.Error(companyResult.message)
            }
        }
    }
}
