package com.atlas.app.presentation.dealroom

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.app.domain.common.onError
import com.atlas.app.domain.common.onSuccess
import com.atlas.app.domain.model.DealRoom
import com.atlas.app.domain.repository.DealRepository
import com.atlas.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SignState(
    val isSubmitting: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class DealRoomViewModel @Inject constructor(
    private val dealRepository: DealRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val applicationId: String = checkNotNull(savedStateHandle["applicationId"])

    private val _uiState = MutableStateFlow<UiState<DealRoom>>(UiState.Loading)
    val uiState: StateFlow<UiState<DealRoom>> = _uiState.asStateFlow()

    private val _signState = MutableStateFlow(SignState())
    val signState: StateFlow<SignState> = _signState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            dealRepository.dealRoom(applicationId)
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onError { _uiState.value = UiState.Error(it) }
        }
    }

    fun sign() {
        if (_signState.value.isSubmitting) return
        _signState.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            dealRepository.sign(applicationId)
                .onSuccess { deal ->
                    _signState.update { it.copy(isSubmitting = false) }
                    _uiState.value = UiState.Success(deal)
                }
                .onError { message ->
                    _signState.update { it.copy(isSubmitting = false, error = message) }
                }
        }
    }
}
