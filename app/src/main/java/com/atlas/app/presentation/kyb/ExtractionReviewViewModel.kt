package com.atlas.app.presentation.kyb

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.common.onError
import com.atlas.app.domain.common.onSuccess
import com.atlas.app.domain.model.Extraction
import com.atlas.app.domain.model.ExtractionFailureKind
import com.atlas.app.domain.model.ExtractionFieldFlag
import com.atlas.app.domain.model.ExtractionFieldValue
import com.atlas.app.domain.model.ExtractionStatus
import com.atlas.app.domain.repository.ExtractionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val POLL_INTERVAL_MS = 3_000L

private val numericExtractionFields = setOf(
    "amount", "consumption_kwh", "consumption_m3", "capital",
    "revenue", "cost_of_goods_sold", "gross_profit", "operating_expenses", "net_income",
    "opening_balance", "closing_balance", "total_credits", "total_debits",
    "total_assets", "current_assets", "total_liabilities", "current_liabilities", "equity",
    "operating_cash_flow", "investing_cash_flow", "financing_cash_flow", "net_cash_flow"
)

val extractionDocTypes = listOf(
    "income_statement",
    "balance_sheet",
    "cash_flow_statement",
    "bank_statement",
    "commercial_registration",
    "tax_clearance",
    "social_security_report",
    "payroll_summary",
    "electricity_bill",
    "water_bill",
    "fuel_invoice",
    "waste_report",
    "municipality_license",
    "employee_id",
    "owner_id"
)

data class ExtractionFieldEntry(
    val key: String,
    val value: String,
    val flag: ExtractionFieldFlag,
    val numeric: Boolean,
    val multiValue: Boolean
) {
    val verified: Boolean
        get() = flag == ExtractionFieldFlag.VERIFIED && value.isNotBlank()

    val needsReview: Boolean
        get() = flag == ExtractionFieldFlag.UNVERIFIED || flag == ExtractionFieldFlag.MISSING || value.isBlank()
}

sealed interface ExtractionConfirmError {
    data class InvalidNumber(val fieldKey: String) : ExtractionConfirmError
    data class Api(val message: String) : ExtractionConfirmError
}

sealed interface ExtractionReviewUiState {
    data object Hidden : ExtractionReviewUiState
    data class PickDocType(val selected: String? = null) : ExtractionReviewUiState
    data class Processing(val queuePosition: Int? = null) : ExtractionReviewUiState

    data class Review(
        val docType: String?,
        val ocrConfidence: Double?,
        val warnings: List<String>,
        val fields: List<ExtractionFieldEntry>,
        val alreadyConfirmed: Boolean,
        val confirming: Boolean = false,
        val confirmError: ExtractionConfirmError? = null
    ) : ExtractionReviewUiState

    data class Failed(val kind: ExtractionFailureKind) : ExtractionReviewUiState
    data object Confirmed : ExtractionReviewUiState
}

@HiltViewModel
class ExtractionReviewViewModel @Inject constructor(
    private val extractionRepository: ExtractionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ExtractionReviewUiState>(ExtractionReviewUiState.Hidden)
    val uiState: StateFlow<ExtractionReviewUiState> = _uiState.asStateFlow()

    private var documentId: Int? = null
    private var chosenDocType: String? = null
    private var flowJob: Job? = null

    fun open(targetDocumentId: Int) {
        documentId = targetDocumentId
        chosenDocType = null
        flowJob?.cancel()
        flowJob = viewModelScope.launch {
            _uiState.value = ExtractionReviewUiState.Processing()
            when (val result = extractionRepository.extraction(targetDocumentId)) {
                is DataResult.Success -> {
                    val extraction = result.data
                    if (extraction == null) {
                        _uiState.value = ExtractionReviewUiState.PickDocType()
                    } else {
                        track(targetDocumentId, extraction)
                    }
                }
                is DataResult.Error ->
                    _uiState.value = ExtractionReviewUiState.Failed(ExtractionFailureKind.GENERIC)
            }
        }
    }

    fun selectDocType(docType: String?) {
        _uiState.update { state ->
            if (state !is ExtractionReviewUiState.PickDocType) state
            else state.copy(selected = docType)
        }
    }

    fun startExtraction() {
        val id = documentId ?: return
        val state = _uiState.value as? ExtractionReviewUiState.PickDocType ?: return
        chosenDocType = state.selected
        flowJob?.cancel()
        flowJob = viewModelScope.launch {
            _uiState.value = ExtractionReviewUiState.Processing()
            startAndTrack(id)
        }
    }

    fun retry() {
        val id = documentId ?: return
        flowJob?.cancel()
        flowJob = viewModelScope.launch {
            _uiState.value = ExtractionReviewUiState.Processing()
            startAndTrack(id)
        }
    }

    fun dismiss() {
        flowJob?.cancel()
        documentId = null
        chosenDocType = null
        _uiState.value = ExtractionReviewUiState.Hidden
    }

    fun editField(key: String, value: String) {
        _uiState.update { state ->
            if (state !is ExtractionReviewUiState.Review) state
            else state.copy(
                fields = state.fields.map { if (it.key == key) it.copy(value = value) else it },
                confirmError = null
            )
        }
    }

    fun confirm() {
        val id = documentId ?: return
        val state = _uiState.value as? ExtractionReviewUiState.Review ?: return
        if (state.confirming) return

        val payload = mutableMapOf<String, ExtractionFieldValue>()
        for (entry in state.fields) {
            val trimmed = entry.value.trim()
            when {
                trimmed.isEmpty() -> payload[entry.key] = ExtractionFieldValue.NullValue
                entry.numeric -> {
                    val parsed = trimmed.replace(",", "").toDoubleOrNull()
                    if (parsed == null) {
                        _uiState.value = state.copy(
                            confirmError = ExtractionConfirmError.InvalidNumber(entry.key)
                        )
                        return
                    }
                    payload[entry.key] = ExtractionFieldValue.NumberValue(parsed, trimmed)
                }
                entry.multiValue -> payload[entry.key] = ExtractionFieldValue.ListValue(
                    trimmed.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                )
                else -> payload[entry.key] = ExtractionFieldValue.TextValue(trimmed)
            }
        }

        _uiState.value = state.copy(confirming = true, confirmError = null)
        viewModelScope.launch {
            extractionRepository.confirmExtraction(id, payload)
                .onSuccess { _uiState.value = ExtractionReviewUiState.Confirmed }
                .onError { message ->
                    _uiState.update { current ->
                        if (current !is ExtractionReviewUiState.Review) current
                        else current.copy(
                            confirming = false,
                            confirmError = ExtractionConfirmError.Api(message)
                        )
                    }
                }
        }
    }

    private suspend fun startAndTrack(id: Int) {
        when (val result = extractionRepository.startExtraction(id, chosenDocType, extractionLang())) {
            is DataResult.Success -> track(id, result.data)
            is DataResult.Error ->
                _uiState.value = ExtractionReviewUiState.Failed(ExtractionFailureKind.GENERIC)
        }
    }

    private suspend fun track(id: Int, initial: Extraction) {
        var extraction = initial
        while (extraction.status == ExtractionStatus.PROCESSING) {
            _uiState.value = ExtractionReviewUiState.Processing(extraction.queuePosition)
            delay(POLL_INTERVAL_MS)
            when (val result = extractionRepository.extraction(id)) {
                is DataResult.Success -> {
                    val refreshed = result.data
                    if (refreshed == null) {
                        _uiState.value = ExtractionReviewUiState.Failed(ExtractionFailureKind.GENERIC)
                        return
                    }
                    extraction = refreshed
                }
                is DataResult.Error -> {
                    _uiState.value = ExtractionReviewUiState.Failed(ExtractionFailureKind.GENERIC)
                    return
                }
            }
        }
        _uiState.value = when (extraction.status) {
            ExtractionStatus.PENDING_REVIEW, ExtractionStatus.CONFIRMED -> buildReview(extraction)
            ExtractionStatus.FAILED -> ExtractionReviewUiState.Failed(extraction.failureKind)
            else -> ExtractionReviewUiState.Failed(ExtractionFailureKind.GENERIC)
        }
    }

    private fun buildReview(extraction: Extraction): ExtractionReviewUiState.Review {
        val source = extraction.confirmedFields.ifEmpty { extraction.fields }
        return ExtractionReviewUiState.Review(
            docType = extraction.docType,
            ocrConfidence = extraction.ocrConfidence,
            warnings = extraction.warnings,
            fields = source.map { (key, value) ->
                ExtractionFieldEntry(
                    key = key,
                    value = value.displayText,
                    flag = extraction.fieldFlags[key] ?: ExtractionFieldFlag.NONE,
                    numeric = key in numericExtractionFields,
                    multiValue = value is ExtractionFieldValue.ListValue ||
                        extraction.fields[key] is ExtractionFieldValue.ListValue
                )
            },
            alreadyConfirmed = extraction.status == ExtractionStatus.CONFIRMED
        )
    }

    private fun extractionLang(): String =
        if (Locale.getDefault().language == "ar") "ar" else "en"
}
