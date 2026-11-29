package com.atlas.app.presentation.opportunity

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.app.domain.common.onError
import com.atlas.app.domain.common.onSuccess
import com.atlas.app.domain.model.FundingApplication
import com.atlas.app.domain.model.OpportunityDetail
import com.atlas.app.domain.repository.ApplicationRepository
import com.atlas.app.domain.repository.FundingRepository
import com.atlas.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ApplyState(
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val submitted: FundingApplication? = null
)

@HiltViewModel
class OpportunityDetailViewModel @Inject constructor(
    private val fundingRepository: FundingRepository,
    private val applicationRepository: ApplicationRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val opportunityId: String = checkNotNull(savedStateHandle["opportunityId"])

    private val _uiState = MutableStateFlow<UiState<OpportunityDetail>>(UiState.Loading)
    val uiState: StateFlow<UiState<OpportunityDetail>> = _uiState.asStateFlow()

    private val _applyState = MutableStateFlow(ApplyState())
    val applyState: StateFlow<ApplyState> = _applyState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            fundingRepository.opportunity(opportunityId)
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onError { _uiState.value = UiState.Error(it) }
        }
    }

    fun apply() {
        if (_applyState.value.isSubmitting) return
        _applyState.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            applicationRepository.apply(opportunityId)
                .onSuccess { application ->
                    _applyState.update { it.copy(isSubmitting = false, submitted = application) }
                }
                .onError { message ->
                    _applyState.update { it.copy(isSubmitting = false, error = message) }
                }
        }
    }
}
