package com.atlas.app.presentation.admin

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
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.portal.DistributionBar
import com.atlas.app.presentation.portal.ListRowCard
import com.atlas.app.presentation.portal.MetricRow
import com.atlas.app.presentation.portal.PortalHeader
import com.atlas.app.presentation.portal.PortalKpi
import com.atlas.app.presentation.portal.TrendChart
import com.atlas.app.presentation.portal.compactNumber
import com.atlas.app.presentation.portal.money
import com.atlas.app.presentation.portal.percent
import com.atlas.app.presentation.portal.rateAsPercent
import com.atlas.app.presentation.portal.RefreshOnResume

@Composable
fun AdminDashboardScreen(
    onCompanies: () -> Unit,
    onApplications: () -> Unit,
    onUsers: () -> Unit,
    onVerification: () -> Unit,
    onSystem: () -> Unit,
    onMarketplace: () -> Unit,
    viewModel: AdminDashboardViewModel = hiltViewModel()
) {
    RefreshOnResume(viewModel::load)

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    when (val current = state) {
        is UiState.Loading -> LoadingContent()
        is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
        is UiState.Success -> AdminDashboardContent(
            data = current.data,
            onCompanies = onCompanies,
            onApplications = onApplications,
            onUsers = onUsers,
            onVerification = onVerification,
            onSystem = onSystem,
            onMarketplace = onMarketplace
        )
    }
}

@Composable
private fun AdminDashboardContent(
    data: AdminDashboardData,
    onCompanies: () -> Unit,
    onApplications: () -> Unit,
    onUsers: () -> Unit,
    onVerification: () -> Unit,
    onSystem: () -> Unit,
    onMarketplace: () -> Unit
) {
    val overview = data.overview
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        PortalHeader(
            sectionLabel = stringResource(R.string.portal_admin),
            title = stringResource(R.string.admin_dash_title)
        )

        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PortalKpi(
                label = stringResource(R.string.admin_dash_companies),
                value = overview.totalCompanies.toString(),
                modifier = Modifier.weight(1f),
                onClick = onCompanies
            )
            PortalKpi(
                label = stringResource(R.string.admin_dash_verified),
                value = overview.verifiedCompanies.toString(),
                modifier = Modifier.weight(1f)
            )
            PortalKpi(
                label = stringResource(R.string.admin_dash_applications),
                value = overview.totalApplications.toString(),
                modifier = Modifier.weight(1f),
                onClick = onApplications
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PortalKpi(
                label = stringResource(R.string.admin_dash_approved),
                value = overview.approvedApplications.toString(),
                modifier = Modifier.weight(1f)
            )
            PortalKpi(
                label = stringResource(R.string.admin_dash_disbursed),
                value = compactNumber(overview.totalFundingDisbursed),
                modifier = Modifier.weight(1f)
            )
            PortalKpi(
                label = stringResource(R.string.admin_dash_active_opps),
                value = overview.activeOpportunities.toString(),
                modifier = Modifier.weight(1f),
                onClick = onMarketplace
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                MetricRow(
                    label = stringResource(R.string.admin_dash_approval_rate),
                    value = rateAsPercent(overview.approvalRate)
                )
                MetricRow(
                    label = stringResource(R.string.admin_dash_avg_financial),
                    value = compactNumber(overview.avgFinancialScore)
                )
                MetricRow(
                    label = stringResource(R.string.admin_dash_avg_esg),
                    value = compactNumber(overview.avgEsgScore)
                )
                MetricRow(
                    label = stringResource(R.string.admin_dash_disbursed),
                    value = money(overview.totalFundingDisbursed)
                )
            }
        }

        if (data.trends.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel(text = stringResource(R.string.admin_dash_trends))
            Spacer(modifier = Modifier.height(12.dp))
            TrendChart(points = data.trends.map { it.month to it.disbursed })
        }

        if (data.scoreDistribution.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel(text = stringResource(R.string.admin_dash_score_dist))
            Spacer(modifier = Modifier.height(8.dp))
            val max = data.scoreDistribution.maxOf { it.count }
            data.scoreDistribution.forEach { bucket ->
                DistributionBar(label = bucket.range, count = bucket.count, max = max)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        SectionLabel(text = stringResource(R.string.admin_dash_manage))
        Spacer(modifier = Modifier.height(12.dp))
        ListRowCard(
            title = stringResource(R.string.admin_users_title),
            subtitle = stringResource(R.string.admin_users_subtitle),
            onClick = onUsers
        )
        Spacer(modifier = Modifier.height(10.dp))
        ListRowCard(
            title = stringResource(R.string.admin_verification_title),
            subtitle = stringResource(R.string.admin_verification_subtitle),
            onClick = onVerification
        )
        Spacer(modifier = Modifier.height(10.dp))
        ListRowCard(
            title = stringResource(R.string.admin_system_title),
            subtitle = stringResource(R.string.admin_system_records),
            onClick = onSystem
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
internal fun EmptyLine(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(vertical = 12.dp),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
