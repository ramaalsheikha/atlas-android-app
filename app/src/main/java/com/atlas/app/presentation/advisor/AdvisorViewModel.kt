package com.atlas.app.presentation.advisor

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.model.AdvisorInsight
import com.atlas.app.domain.repository.AssessmentRepository
import com.atlas.app.domain.repository.CompanyRepository
import com.atlas.app.domain.repository.FundingRepository
import com.atlas.app.domain.service.AdvisorEngine
import com.atlas.app.domain.service.EngineStrings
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
class AdvisorViewModel @Inject constructor(
    @ApplicationContext context: Context,
    private val companyRepository: CompanyRepository,
    private val assessmentRepository: AssessmentRepository,
    private val fundingRepository: FundingRepository
) : ViewModel() {

    private val strings = EngineStrings { id, args -> context.getString(id, *args) }

    private val _uiState = MutableStateFlow<UiState<List<AdvisorInsight>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<AdvisorInsight>>> = _uiState.asStateFlow()

    private val _analyzedAt = MutableStateFlow<String?>(null)
    val analyzedAt: StateFlow<String?> = _analyzedAt.asStateFlow()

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
                    val financialDataDeferred = async { assessmentRepository.financialDataStatus(company.id) }
                    val esgDeferred = async { assessmentRepository.esgAssessment(company.id) }
                    val carbonDeferred = async { assessmentRepository.carbonRecord(company.id) }
                    val documentsDeferred = async { companyRepository.documents(company.id) }
                    val matchesDeferred = async { fundingRepository.matchedOpportunities() }

                    val summary = (summaryDeferred.await() as? DataResult.Success)?.data
                    val identity = (identityDeferred.await() as? DataResult.Success)?.data
                    val financialData = (financialDataDeferred.await() as? DataResult.Success)?.data
                    val esg = (esgDeferred.await() as? DataResult.Success)?.data
                    val carbon = (carbonDeferred.await() as? DataResult.Success)?.data
                    val documents = (documentsDeferred.await() as? DataResult.Success)?.data.orEmpty()
                    val matches = (matchesDeferred.await() as? DataResult.Success)?.data.orEmpty()

                    _analyzedAt.value = AdvisorEngine.lastAnalyzedAt(identity, esg, carbon, documents)
                    _uiState.value = UiState.Success(
                        AdvisorEngine.build(
                            company = company,
                            summary = summary,
                            financialIdentity = identity,
                            financialData = financialData,
                            esg = esg,
                            carbon = carbon,
                            documents = documents,
                            matches = matches,
                            strings = strings
                        )
                    )
                }
                is DataResult.Error -> _uiState.value = UiState.Error(companyResult.message)
            }
        }
    }
}
