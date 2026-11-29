package com.atlas.app.presentation.kyb

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.common.onError
import com.atlas.app.domain.common.onSuccess
import com.atlas.app.domain.model.DocumentItem
import com.atlas.app.domain.model.DocumentStatus
import com.atlas.app.domain.model.KybCatalog
import com.atlas.app.domain.model.RequiredDocument
import com.atlas.app.domain.repository.CompanyRepository
import com.atlas.app.domain.repository.ExtractionRepository
import com.atlas.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KybRequirementState(
    val requirement: RequiredDocument,
    val document: DocumentItem?
) {
    val status: DocumentStatus get() = document?.status ?: DocumentStatus.UNKNOWN
}

data class KybData(
    val companyId: Int,
    val requirements: List<KybRequirementState>,
    val aiEnabled: Boolean
) {
    val verifiedCount: Int
        get() = requirements.count { it.requirement.required && it.status == DocumentStatus.VERIFIED }

    val requiredCount: Int get() = KybCatalog.requiredCount

    val progressPct: Int
        get() = if (requiredCount == 0) 0 else ((verifiedCount.toDouble() / requiredCount) * 100).roundToInt()

    val categories: List<String> get() = KybCatalog.categories
}

data class UploadState(
    val uploadingKey: String? = null,
    val error: String? = null
)

@HiltViewModel
class KybViewModel @Inject constructor(
    private val companyRepository: CompanyRepository,
    private val extractionRepository: ExtractionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<KybData>>(UiState.Loading)
    val uiState: StateFlow<UiState<KybData>> = _uiState.asStateFlow()

    private val _uploadState = MutableStateFlow(UploadState())
    val uploadState: StateFlow<UploadState> = _uploadState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            when (val companyResult = companyRepository.myCompany()) {
                is DataResult.Success -> {
                    val companyId = companyResult.data.id
                    val aiEnabled = when (val configResult = extractionRepository.appConfig()) {
                        is DataResult.Success -> configResult.data.aiEnabled
                        is DataResult.Error -> false
                    }
                    companyRepository.documents(companyId)
                        .onSuccess { documents ->
                            _uiState.value = UiState.Success(buildData(companyId, documents, aiEnabled))
                        }
                        .onError { _uiState.value = UiState.Error(it) }
                }
                is DataResult.Error -> _uiState.value = UiState.Error(companyResult.message)
            }
        }
    }

    fun upload(requirement: RequiredDocument, fileUri: String) {
        val data = (_uiState.value as? UiState.Success)?.data ?: return
        if (_uploadState.value.uploadingKey != null) return
        _uploadState.value = UploadState(uploadingKey = requirement.key)
        viewModelScope.launch {
            companyRepository.uploadDocument(
                name = requirement.label,
                type = requirement.uploadType,
                fileUri = fileUri
            )
                .onSuccess {
                    _uploadState.value = UploadState()
                    refreshDocuments(data.companyId)
                }
                .onError { message ->
                    _uploadState.value = UploadState(error = message)
                }
        }
    }

    fun dismissUploadError() {
        _uploadState.update { it.copy(error = null) }
    }

    fun refreshDocumentsSilently() {
        val data = (_uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch { refreshDocuments(data.companyId) }
    }

    private suspend fun refreshDocuments(companyId: Int) {
        val aiEnabled = (_uiState.value as? UiState.Success)?.data?.aiEnabled ?: false
        companyRepository.documents(companyId)
            .onSuccess { documents ->
                _uiState.value = UiState.Success(buildData(companyId, documents, aiEnabled))
            }
    }

    private fun buildData(companyId: Int, documents: List<DocumentItem>, aiEnabled: Boolean): KybData =
        KybData(
            companyId = companyId,
            requirements = KybCatalog.requiredDocuments.map { requirement ->
                KybRequirementState(
                    requirement = requirement,
                    document = KybCatalog.match(requirement, documents)
                )
            },
            aiEnabled = aiEnabled
        )
}
