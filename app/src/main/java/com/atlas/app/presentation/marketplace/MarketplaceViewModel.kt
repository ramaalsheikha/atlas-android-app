package com.atlas.app.presentation.marketplace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.app.domain.common.DataResult
import com.atlas.app.domain.model.MatchedOpportunity
import com.atlas.app.domain.model.Opportunity
import com.atlas.app.domain.repository.FundingRepository
import com.atlas.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class MarketFilter(val label: String) {
    ALL("All"),
    MATCHED("Matched"),
    LOAN("Loan"),
    GRANT("Grant"),
    INVESTMENT("Investment"),
    GOVERNMENT("Government")
}

data class MarketCard(
    val id: String,
    val title: String,
    val provider: String,
    val type: String,
    val amountLabel: String,
    val status: String,
    val applicantCount: Int,
    val matchScore: Int?
)

@HiltViewModel
class MarketplaceViewModel @Inject constructor(
    private val fundingRepository: FundingRepository
) : ViewModel() {

    private val _filter = MutableStateFlow(MarketFilter.ALL)
    val filter: StateFlow<MarketFilter> = _filter.asStateFlow()

    private val _uiState = MutableStateFlow<UiState<List<MarketCard>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<MarketCard>>> = _uiState.asStateFlow()

    private var allOpportunities: List<Opportunity>? = null
    private var matchedOpportunities: List<MatchedOpportunity>? = null

    init {
        load()
    }

    fun onFilterSelected(selected: MarketFilter) {
        _filter.value = selected
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            if (_filter.value == MarketFilter.MATCHED) loadMatched() else loadAll()
        }
    }

    private suspend fun loadAll() {
        val cached = allOpportunities
        if (cached != null) {
            _uiState.value = UiState.Success(cached.applyTypeFilter())
            return
        }
        when (val result = fundingRepository.opportunities()) {
            is DataResult.Success -> {
                allOpportunities = result.data
                _uiState.value = UiState.Success(result.data.applyTypeFilter())
            }
            is DataResult.Error -> _uiState.value = UiState.Error(result.message)
        }
    }

    private suspend fun loadMatched() {
        val cached = matchedOpportunities
        if (cached != null) {
            _uiState.value = UiState.Success(cached.map { it.toCard() })
            return
        }
        when (val result = fundingRepository.matchedOpportunities()) {
            is DataResult.Success -> {
                matchedOpportunities = result.data
                _uiState.value = UiState.Success(result.data.map { it.toCard() })
            }
            is DataResult.Error -> _uiState.value = UiState.Error(result.message)
        }
    }

    private fun List<Opportunity>.applyTypeFilter(): List<MarketCard> {
        val selected = _filter.value
        val filtered = if (selected == MarketFilter.ALL) this
        else filter { it.type.equals(selected.label, ignoreCase = true) }
        return filtered.map { it.toCard() }
    }

    private fun Opportunity.toCard() = MarketCard(
        id = id,
        title = title,
        provider = provider,
        type = type,
        amountLabel = amountLabel,
        status = status,
        applicantCount = applicantCount,
        matchScore = null
    )

    private fun MatchedOpportunity.toCard() = MarketCard(
        id = id,
        title = title,
        provider = provider,
        type = type,
        amountLabel = amountLabel,
        status = "",
        applicantCount = applicantCount,
        matchScore = matchScore
    )
}
