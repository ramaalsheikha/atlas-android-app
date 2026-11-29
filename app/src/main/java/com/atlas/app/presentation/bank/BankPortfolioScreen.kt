package com.atlas.app.presentation.bank

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.presentation.common.EmptyContent
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.ScreenHeader
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.portal.DistributionBar
import com.atlas.app.presentation.portal.ListRowCard
import com.atlas.app.presentation.portal.PortalKpi
import com.atlas.app.presentation.portal.TextPill
import com.atlas.app.presentation.portal.compactNumber
import com.atlas.app.presentation.portal.money
import com.atlas.app.presentation.portal.percent
import com.atlas.app.presentation.portal.titleCase
import kotlin.math.roundToInt

@Composable
fun BankPortfolioScreen(
    portalLabel: String,
    onBack: () -> Unit,
    onCompanyClick: (Int) -> Unit,
    viewModel: BankPortfolioViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        ScreenHeader(
            sectionLabel = portalLabel,
            title = stringResource(R.string.bank_portfolio_title),
            onBack = onBack
        )
        when (val current = state) {
            is UiState.Loading -> LoadingContent()
            is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
            is UiState.Success -> {
                val data = current.data
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PortalKpi(
                                label = stringResource(R.string.bank_portfolio_requested),
                                value = compactNumber(data.totalRequestedAmount),
                                modifier = Modifier.weight(1f)
                            )
                            PortalKpi(
                                label = stringResource(R.string.bank_portfolio_approved),
                                value = compactNumber(data.totalApprovedAmount),
                                modifier = Modifier.weight(1f)
                            )
                            PortalKpi(
                                label = stringResource(R.string.bank_portfolio_active),
                                value = data.activeSmes.toString(),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (data.riskDistribution.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            SectionLabel(text = stringResource(R.string.bank_dash_risk))
                        }
                        item {
                            val max = data.riskDistribution.maxOf { it.count }
                            Column {
                                data.riskDistribution.forEach { bucket ->
                                    DistributionBar(
                                        label = titleCase(bucket.level),
                                        count = bucket.count,
                                        max = max,
                                        valueLabel = "${bucket.count} (${percent(bucket.pct)})"
                                    )
                                }
                            }
                        }
                    }
                    if (data.companies.isEmpty()) {
                        item {
                            EmptyContent(
                                title = stringResource(R.string.bank_portfolio_empty),
                                subtitle = stringResource(R.string.bank_portfolio_empty_sub)
                            )
                        }
                    } else {
                        items(data.companies, key = { it.id }) { company ->
                            ListRowCard(
                                title = company.name,
                                subtitle = "${company.industry} · ${money(company.approvedAmount)}",
                                trailingLabel = "${company.fundingReadinessScore.roundToInt()}",
                                status = { TextPill(text = titleCase(company.riskCategory)) },
                                onClick = { onCompanyClick(company.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SmeDiscoveryScreen(
    portalLabel: String,
    onBack: () -> Unit,
    onCompanyClick: (Int) -> Unit,
    viewModel: SmeDiscoveryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        ScreenHeader(
            sectionLabel = portalLabel,
            title = stringResource(R.string.bank_discovery_title),
            onBack = onBack
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = stringResource(R.string.bank_discovery_search)) },
            singleLine = true
        )
        when (val current = state) {
            is UiState.Loading -> LoadingContent()
            is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
            is UiState.Success -> {
                val filtered = current.data.filter {
                    query.isBlank() || it.name.contains(query, ignoreCase = true)
                }
                if (filtered.isEmpty()) {
                    EmptyContent(
                        title = stringResource(R.string.bank_discovery_empty),
                        subtitle = stringResource(R.string.bank_discovery_empty_sub)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { item ->
                            ListRowCard(
                                title = item.name,
                                subtitle = listOf(item.industry, item.governorate)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" · "),
                                trailingLabel = "${item.matchScore.roundToInt()}%",
                                status = { TextPill(text = stringResource(R.string.bank_discovery_match)) },
                                onClick = { onCompanyClick(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
