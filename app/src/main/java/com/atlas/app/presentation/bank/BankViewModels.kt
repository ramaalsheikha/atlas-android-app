package com.atlas.app.presentation.bank

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.common.onError
import com.atlas.app.domain.common.onSuccess
import com.atlas.app.domain.model.BankDashboard
import com.atlas.app.domain.model.BankPortfolio
import com.atlas.app.domain.model.CreditMemo
import com.atlas.app.domain.model.ProviderApplication
import com.atlas.app.domain.model.SmeDiscoveryItem
import com.atlas.app.domain.repository.BankRepository
import com.atlas.app.domain.repository.ReviewRepository
import com.atlas.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class BankDashboardViewModel @Inject constructor(
    private val bankRepository: BankRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<BankDashboard>>(UiState.Loading)
    val uiState: StateFlow<UiState<BankDashboard>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            bankRepository.dashboard()
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onError { _uiState.value = UiState.Error(it) }
        }
    }
}

@HiltViewModel
class BankPortfolioViewModel @Inject constructor(
    private val bankRepository: BankRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<BankPortfolio>>(UiState.Loading)
    val uiState: StateFlow<UiState<BankPortfolio>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            bankRepository.portfolio()
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onError { _uiState.value = UiState.Error(it) }
        }
    }
}

@HiltViewModel
class SmeDiscoveryViewModel @Inject constructor(
    private val bankRepository: BankRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<SmeDiscoveryItem>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<SmeDiscoveryItem>>> = _uiState.asStateFlow()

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
            bankRepository.smeDiscovery(_query.value, null)
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onError { _uiState.value = UiState.Error(it) }
        }
    }
}

@HiltViewModel
class CreditMemoViewModel @Inject constructor(
    private val bankRepository: BankRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val applicationId: Int = savedStateHandle.get<String>("applicationId")?.toIntOrNull() ?: 0

    private val _uiState = MutableStateFlow<UiState<CreditMemo>>(UiState.Loading)
    val uiState: StateFlow<UiState<CreditMemo>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            bankRepository.creditMemo(applicationId)
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onError { _uiState.value = UiState.Error(it) }
        }
    }
}

data class ReviewListState(
    val applications: List<ProviderApplication>,
    val filter: String? = null
)

@HiltViewModel
class ReviewListViewModel @Inject constructor(
    private val reviewRepository: ReviewRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<ReviewListState>>(UiState.Loading)
    val uiState: StateFlow<UiState<ReviewListState>> = _uiState.asStateFlow()

    private val _filter = MutableStateFlow<String?>(null)
    val filter: StateFlow<String?> = _filter.asStateFlow()

    init {
        load()
    }

    fun setFilter(status: String?) {
        _filter.value = status
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            reviewRepository.applications(_filter.value)
                .onSuccess { _uiState.value = UiState.Success(ReviewListState(it, _filter.value)) }
                .onError { _uiState.value = UiState.Error(it) }
        }
    }
}

data class ReviewDetailState(
    val application: ProviderApplication,
    val submitting: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class ReviewDetailViewModel @Inject constructor(
    private val reviewRepository: ReviewRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val applicationId: Int = savedStateHandle.get<String>("applicationId")?.toIntOrNull() ?: 0

    private val _uiState = MutableStateFlow<UiState<ReviewDetailState>>(UiState.Loading)
    val uiState: StateFlow<UiState<ReviewDetailState>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            reviewRepository.application(applicationId)
                .onSuccess { _uiState.value = UiState.Success(ReviewDetailState(it)) }
                .onError { _uiState.value = UiState.Error(it) }
        }
    }

    fun decide(status: String, notes: String, approvedAmount: Double?) {
        val current = (_uiState.value as? UiState.Success)?.data ?: return
        _uiState.value = UiState.Success(current.copy(submitting = true, message = null))
        viewModelScope.launch {
            when (val result = reviewRepository.decide(applicationId, status, notes, approvedAmount)) {
                is DataResult.Error -> _uiState.value =
                    UiState.Success(current.copy(submitting = false, message = result.message))
                is DataResult.Success -> _uiState.value =
                    UiState.Success(ReviewDetailState(result.data))
            }
        }
    }
}
