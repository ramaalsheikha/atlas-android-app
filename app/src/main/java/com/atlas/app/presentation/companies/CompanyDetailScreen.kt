package com.atlas.app.presentation.companies

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.domain.common.onError
import com.atlas.app.domain.common.onSuccess
import com.atlas.app.domain.model.Company
import com.atlas.app.domain.repository.AnalyticsRepository
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.ScoreBar
import com.atlas.app.presentation.common.ScreenHeader
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.portal.MetricRow
import com.atlas.app.presentation.portal.money
import com.atlas.app.presentation.portal.titleCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class CompanyDetailViewModel @Inject constructor(
    private val analyticsRepository: AnalyticsRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val companyId: Int = savedStateHandle.get<String>("companyId")?.toIntOrNull() ?: 0

    private val _uiState = MutableStateFlow<UiState<Company>>(UiState.Loading)
    val uiState: StateFlow<UiState<Company>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            analyticsRepository.company(companyId)
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onError { _uiState.value = UiState.Error(it) }
        }
    }
}

@Composable
fun CompanyDetailScreen(
    portalLabel: String,
    onBack: () -> Unit,
    viewModel: CompanyDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        ScreenHeader(
            sectionLabel = portalLabel,
            title = stringResource(R.string.company_detail_title),
            onBack = onBack
        )
        when (val current = state) {
            is UiState.Loading -> LoadingContent()
            is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
            is UiState.Success -> {
                val company = current.data
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = company.name, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = listOf(company.industry, company.governorate)
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))
                SectionLabel(text = stringResource(R.string.company_detail_scores))
                Spacer(modifier = Modifier.height(12.dp))
                AtlasCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ScoreBar(
                            label = stringResource(R.string.company_detail_financial),
                            score = company.financialIdentityScore ?: 0.0
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        ScoreBar(
                            label = stringResource(R.string.company_detail_esg),
                            score = company.esgScore ?: 0.0
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        ScoreBar(
                            label = stringResource(R.string.company_detail_readiness),
                            score = company.fundingReadinessScore ?: 0.0
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                SectionLabel(text = stringResource(R.string.company_detail_profile))
                Spacer(modifier = Modifier.height(12.dp))
                AtlasCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        MetricRow(
                            label = stringResource(R.string.company_detail_registration),
                            value = company.registrationNumber.ifBlank { "—" }
                        )
                        MetricRow(
                            label = stringResource(R.string.company_detail_sector),
                            value = company.sector.ifBlank { company.industry.ifBlank { "—" } }
                        )
                        MetricRow(
                            label = stringResource(R.string.company_detail_governorate),
                            value = company.governorate.ifBlank { "—" }
                        )
                        MetricRow(
                            label = stringResource(R.string.company_detail_founded),
                            value = company.foundedYear?.toString() ?: "—"
                        )
                        MetricRow(
                            label = stringResource(R.string.company_detail_employees),
                            value = company.employeeCount?.toString() ?: "—"
                        )
                        MetricRow(
                            label = stringResource(R.string.company_detail_revenue),
                            value = company.annualRevenue?.let { money(it) } ?: "—"
                        )
                        MetricRow(
                            label = stringResource(R.string.admin_dash_verified),
                            value = titleCase(company.status)
                        )
                    }
                }

                if (company.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = company.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
