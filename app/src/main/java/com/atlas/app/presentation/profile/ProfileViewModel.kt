package com.atlas.app.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.app.domain.common.onError
import com.atlas.app.domain.common.onSuccess
import com.atlas.app.domain.model.Company
import com.atlas.app.domain.repository.AuthRepository
import com.atlas.app.domain.repository.CompanyRepository
import com.atlas.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val companyRepository: CompanyRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<Company>>(UiState.Loading)
    val uiState: StateFlow<UiState<Company>> = _uiState.asStateFlow()

    private val _signedOut = MutableStateFlow(false)
    val signedOut: StateFlow<Boolean> = _signedOut.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            companyRepository.myCompany()
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onError { _uiState.value = UiState.Error(it) }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            _signedOut.value = true
        }
    }
}
