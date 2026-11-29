package com.atlas.app.presentation.bank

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
import com.atlas.app.presentation.portal.percent
import com.atlas.app.presentation.portal.rateAsPercent
import com.atlas.app.presentation.portal.titleCase
import com.atlas.app.presentation.portal.RefreshOnResume

@Composable
fun BankDashboardScreen(
    portalLabel: String,
    onApplications: () -> Unit,
    onPortfolio: () -> Unit,
    onDiscovery: () -> Unit,
    onPrograms: () -> Unit,
    viewModel: BankDashboardViewModel = hiltViewModel()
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
            title = stringResource(R.string.bank_dash_title)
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
                        label = stringResource(R.string.bank_dash_pending),
                        value = data.pendingReviewCount.toString(),
                        modifier = Modifier.weight(1f),
                        onClick = onApplications
                    )
                    PortalKpi(
                        label = stringResource(R.string.bank_dash_programmes),
                        value = data.activeProgrammesCount.toString(),
                        modifier = Modifier.weight(1f),
                        onClick = onPrograms
                    )
                    PortalKpi(
                        label = stringResource(R.string.bank_dash_approval),
                        value = rateAsPercent(data.approvalRate),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (data.riskDistribution.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionLabel(text = stringResource(R.string.bank_dash_risk))
                    Spacer(modifier = Modifier.height(8.dp))
                    val max = data.riskDistribution.maxOf { it.count }
                    data.riskDistribution.forEach { bucket ->
                        DistributionBar(
                            label = "${titleCase(bucket.level)} · ${bucket.range}",
                            count = bucket.count,
                            max = max,
                            valueLabel = "${bucket.count} (${percent(bucket.pct)})"
                        )
                    }
                }

                if (data.statusBreakdown.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionLabel(text = stringResource(R.string.bank_dash_status))
                    Spacer(modifier = Modifier.height(8.dp))
                    val max = data.statusBreakdown.maxOf { it.count }
                    data.statusBreakdown.forEach { row ->
                        DistributionBar(label = titleCase(row.status), count = row.count, max = max)
                    }
                }

                if (data.scoreDistribution.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionLabel(text = stringResource(R.string.bank_dash_scores))
                    Spacer(modifier = Modifier.height(8.dp))
                    val max = data.scoreDistribution.maxOf { it.count }
                    data.scoreDistribution.forEach { bucket ->
                        DistributionBar(label = bucket.range, count = bucket.count, max = max)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                ListRowCard(
                    title = stringResource(R.string.bank_portfolio_title),
                    subtitle = stringResource(R.string.bank_portfolio_active),
                    onClick = onPortfolio
                )
                Spacer(modifier = Modifier.height(10.dp))
                ListRowCard(
                    title = stringResource(R.string.bank_discovery_title),
                    subtitle = stringResource(R.string.bank_discovery_subtitle),
                    onClick = onDiscovery
                )
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
