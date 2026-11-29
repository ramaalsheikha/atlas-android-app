package com.atlas.app.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.common.onError
import com.atlas.app.domain.common.onSuccess
import com.atlas.app.domain.model.AdminUser
import com.atlas.app.domain.model.AuditEntry
import com.atlas.app.domain.model.Company
import com.atlas.app.domain.model.FundingTrendPoint
import com.atlas.app.domain.model.PlatformOverview
import com.atlas.app.domain.model.ScoreBucket
import com.atlas.app.domain.model.SystemStatus
import com.atlas.app.domain.model.VerificationQueueItem
import com.atlas.app.domain.repository.AdminRepository
import com.atlas.app.domain.repository.AnalyticsRepository
import com.atlas.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminDashboardData(
    val overview: PlatformOverview,
    val trends: List<FundingTrendPoint>,
    val scoreDistribution: List<ScoreBucket>
)

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val analyticsRepository: AnalyticsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<AdminDashboardData>>(UiState.Loading)
    val uiState: StateFlow<UiState<AdminDashboardData>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            when (val overview = analyticsRepository.platformOverview()) {
                is DataResult.Error -> _uiState.value = UiState.Error(overview.message)
                is DataResult.Success -> {
                    val trends = (analyticsRepository.fundingTrends() as? DataResult.Success)?.data.orEmpty()
                    val scores = (analyticsRepository.scoreDistribution() as? DataResult.Success)?.data.orEmpty()
                    _uiState.value = UiState.Success(
                        AdminDashboardData(
                            overview = overview.data,
                            trends = trends,
                            scoreDistribution = scores
                        )
                    )
                }
            }
        }
    }
}

@HiltViewModel
class CompaniesViewModel @Inject constructor(
    private val analyticsRepository: AnalyticsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Company>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Company>>> = _uiState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    init {
        load()
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            analyticsRepository.companies()
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onError { _uiState.value = UiState.Error(it) }
        }
    }
}

data class AdminUsersState(
    val users: List<AdminUser>,
    val audit: List<AuditEntry>,
    val updatingId: Int? = null
)

@HiltViewModel
class AdminUsersViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<AdminUsersState>>(UiState.Loading)
    val uiState: StateFlow<UiState<AdminUsersState>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            when (val users = adminRepository.users()) {
                is DataResult.Error -> _uiState.value = UiState.Error(users.message)
                is DataResult.Success -> {
                    val audit = (adminRepository.audit() as? DataResult.Success)?.data.orEmpty()
                    _uiState.value = UiState.Success(AdminUsersState(users = users.data, audit = audit))
                }
            }
        }
    }

    fun updateStatus(accountId: Int, status: String) {
        val current = (_uiState.value as? UiState.Success)?.data ?: return
        _uiState.value = UiState.Success(current.copy(updatingId = accountId))
        viewModelScope.launch {
            when (val result = adminRepository.updateUserStatus(accountId, status)) {
                is DataResult.Error -> _uiState.value = UiState.Success(current.copy(updatingId = null))
                is DataResult.Success -> {
                    val updated = current.users.map { if (it.accountId == accountId) result.data else it }
                    _uiState.value = UiState.Success(current.copy(users = updated, updatingId = null))
                }
            }
        }
    }
}

data class VerificationState(
    val queue: List<VerificationQueueItem>,
    val decidingId: Int? = null
)

@HiltViewModel
class AdminVerificationViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<VerificationState>>(UiState.Loading)
    val uiState: StateFlow<UiState<VerificationState>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            adminRepository.verificationQueue()
                .onSuccess { _uiState.value = UiState.Success(VerificationState(it)) }
                .onError { _uiState.value = UiState.Error(it) }
        }
    }

    fun decide(accountId: Int, approve: Boolean, notes: String?) {
        val current = (_uiState.value as? UiState.Success)?.data ?: return
        _uiState.value = UiState.Success(current.copy(decidingId = accountId))
        viewModelScope.launch {
            when (adminRepository.decideVerification(accountId, approve, notes)) {
                is DataResult.Error -> _uiState.value = UiState.Success(current.copy(decidingId = null))
                is DataResult.Success -> _uiState.value = UiState.Success(
                    current.copy(
                        queue = current.queue.filterNot { it.accountId == accountId },
                        decidingId = null
                    )
                )
            }
        }
    }
}

@HiltViewModel
class AdminSystemViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<SystemStatus>>(UiState.Loading)
    val uiState: StateFlow<UiState<SystemStatus>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            adminRepository.systemStatus()
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onError { _uiState.value = UiState.Error(it) }
        }
    }
}
