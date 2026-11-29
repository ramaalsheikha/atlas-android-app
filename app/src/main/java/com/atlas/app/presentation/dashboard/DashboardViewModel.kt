package com.atlas.app.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.model.Company
import com.atlas.app.domain.model.CompanySummary
import com.atlas.app.domain.repository.CompanyRepository
import com.atlas.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DashboardData(
    val company: Company,
    val summary: CompanySummary?,
    val unreadNotifications: Int
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val companyRepository: CompanyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<DashboardData>>(UiState.Loading)
    val uiState: StateFlow<UiState<DashboardData>> = _uiState.asStateFlow()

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
                    val notificationsDeferred = async { companyRepository.notifications() }
                    val summary = when (val result = summaryDeferred.await()) {
                        is DataResult.Success -> result.data
                        is DataResult.Error -> null
                    }
                    val unread = when (val result = notificationsDeferred.await()) {
                        is DataResult.Success -> result.data.count { !it.read }
                        is DataResult.Error -> 0
                    }
                    _uiState.value = UiState.Success(DashboardData(company, summary, unread))
                }
                is DataResult.Error -> _uiState.value = UiState.Error(companyResult.message)
            }
        }
    }
}
