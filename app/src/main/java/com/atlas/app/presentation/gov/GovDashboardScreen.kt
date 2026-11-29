package com.atlas.app.presentation.gov

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.portal.DistributionBar
import com.atlas.app.presentation.portal.ListRowCard
import com.atlas.app.presentation.portal.PortalHeader
import com.atlas.app.presentation.portal.PortalKpi
import com.atlas.app.presentation.portal.TextPill
import com.atlas.app.presentation.portal.compactNumber
import com.atlas.app.presentation.portal.money
import com.atlas.app.presentation.portal.percent
import com.atlas.app.presentation.portal.titleCase
import com.atlas.app.presentation.portal.RefreshOnResume

@Composable
fun GovDashboardScreen(
    portalLabel: String,
    onPrograms: () -> Unit,
    onApplications: () -> Unit,
    onImpact: () -> Unit,
    onProgramClick: (Int) -> Unit,
    viewModel: GovDashboardViewModel = hiltViewModel()
) {
    RefreshOnResume(viewModel::load)

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        PortalHeader(
            sectionLabel = portalLabel,
            title = stringResource(R.string.gov_dash_title)
        )
        when (val current = state) {
            is UiState.Loading -> LoadingContent()
            is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
            is UiState.Success -> {
                val data = current.data
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PortalKpi(
                        label = stringResource(R.string.gov_dash_active),
                        value = data.activeProgrammes.toString(),
                        modifier = Modifier.weight(1f),
                        onClick = onPrograms
                    )
                    PortalKpi(
                        label = stringResource(R.string.gov_dash_open),
                        value = data.openApplications.toString(),
                        modifier = Modifier.weight(1f),
                        onClick = onApplications
                    )
                    PortalKpi(
                        label = stringResource(R.string.gov_dash_approved),
                        value = data.approvedSmes.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PortalKpi(
                        label = stringResource(R.string.gov_dash_distributed),
                        value = compactNumber(data.fundingDistributed),
                        modifier = Modifier.weight(1f)
                    )
                    PortalKpi(
                        label = stringResource(R.string.gov_impact_title),
                        value = "→",
                        modifier = Modifier.weight(1f),
                        onClick = onImpact
                    )
                }

                if (data.programmes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionLabel(text = stringResource(R.string.gov_dash_programmes))
                    Spacer(modifier = Modifier.height(12.dp))
                    data.programmes.forEach { row ->
                        ListRowCard(
                            title = row.name,
                            subtitle = "${row.appliedCount} applied · ${row.approvedCount} approved · ${money(row.approvedAmount)}",
                            trailingLabel = percent(row.budgetUtilization),
                            status = { TextPill(text = titleCase(row.status)) },
                            onClick = { onProgramClick(row.id) },
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                }

                if (data.byGovernorate.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    SectionLabel(text = stringResource(R.string.gov_dash_by_governorate))
                    Spacer(modifier = Modifier.height(8.dp))
                    val max = data.byGovernorate.maxOf { it.count }
                    data.byGovernorate.forEach { row ->
                        DistributionBar(label = row.name, count = row.count, max = max)
                    }
                }

                if (data.bySector.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionLabel(text = stringResource(R.string.gov_dash_by_sector))
                    Spacer(modifier = Modifier.height(8.dp))
                    val max = data.bySector.maxOf { it.count }
                    data.bySector.forEach { row ->
                        DistributionBar(label = row.name, count = row.count, max = max)
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun GovImpactScreen(
    portalLabel: String,
    onBack: () -> Unit,
    viewModel: GovImpactViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        com.atlas.app.presentation.common.ScreenHeader(
            sectionLabel = portalLabel,
            title = stringResource(R.string.gov_impact_title),
            onBack = onBack
        )
        when (val current = state) {
            is UiState.Loading -> LoadingContent()
            is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
            is UiState.Success -> {
                val data = current.data
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PortalKpi(
                        label = stringResource(R.string.gov_impact_smes),
                        value = data.smesSupported.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    PortalKpi(
                        label = stringResource(R.string.gov_impact_funding),
                        value = compactNumber(data.fundingDistributed),
                        modifier = Modifier.weight(1f)
                    )
                    PortalKpi(
                        label = stringResource(R.string.gov_impact_jobs),
                        value = data.jobsSupported.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PortalKpi(
                        label = stringResource(R.string.gov_impact_women),
                        value = data.womenLedCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    PortalKpi(
                        label = stringResource(R.string.gov_impact_youth),
                        value = data.youthLedCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    PortalKpi(
                        label = stringResource(R.string.gov_impact_reach),
                        value = data.governoratesReached.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (data.byGovernorate.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionLabel(text = stringResource(R.string.gov_impact_by_governorate))
                    Spacer(modifier = Modifier.height(12.dp))
                    data.byGovernorate.forEach { row ->
                        ListRowCard(
                            title = row.governorate,
                            subtitle = "${row.smes} SMEs · ${row.jobs} jobs · ${money(row.funding)}",
                            trailingLabel = "${row.womenLed}/${row.youthLed}",
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                }

                if (data.sectorDistribution.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    SectionLabel(text = stringResource(R.string.gov_impact_sectors))
                    Spacer(modifier = Modifier.height(8.dp))
                    val max = data.sectorDistribution.maxOf { it.count }
                    data.sectorDistribution.forEach { row ->
                        DistributionBar(label = row.name, count = row.count, max = max)
                    }
                }

                if (data.esgTrend.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionLabel(text = stringResource(R.string.gov_impact_esg_trend))
                    Spacer(modifier = Modifier.height(12.dp))
                    com.atlas.app.presentation.portal.TrendChart(
                        points = data.esgTrend.map { it.period to it.value }
                    )
                }

                if (data.carbonReductionTrend.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionLabel(text = stringResource(R.string.gov_impact_carbon_trend))
                    Spacer(modifier = Modifier.height(12.dp))
                    com.atlas.app.presentation.portal.TrendChart(
                        points = data.carbonReductionTrend.map { it.period to it.value }
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
