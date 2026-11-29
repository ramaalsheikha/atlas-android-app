package com.atlas.app.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.domain.model.CompanySummary
import com.atlas.app.domain.model.EsgRating
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.AtlasWordmark
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.InkPanel
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.PrimaryButton
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.theme.Gold
import com.atlas.app.presentation.theme.Ink
import com.atlas.app.presentation.theme.InkLine
import com.atlas.app.presentation.theme.InkMuted
import com.atlas.app.presentation.theme.Paper
import com.atlas.app.presentation.theme.SpaceGrotesk
import kotlin.math.roundToInt
import com.atlas.app.presentation.portal.RefreshOnResume

@Composable
fun DashboardScreen(
    onRequestFunding: () -> Unit,
    onBuildFinancialId: () -> Unit,
    onReadiness: () -> Unit,
    onKyb: () -> Unit,
    onAdvisor: () -> Unit,
    onEsg: () -> Unit,
    onCarbon: () -> Unit,
    onNotifications: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    RefreshOnResume(viewModel::load)

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    when (val current = state) {
        is UiState.Loading -> LoadingContent()
        is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
        is UiState.Success -> DashboardContent(
            data = current.data,
            onRequestFunding = onRequestFunding,
            onBuildFinancialId = onBuildFinancialId,
            onReadiness = onReadiness,
            onKyb = onKyb,
            onAdvisor = onAdvisor,
            onEsg = onEsg,
            onCarbon = onCarbon,
            onNotifications = onNotifications
        )
    }
}

@Composable
private fun DashboardContent(
    data: DashboardData,
    onRequestFunding: () -> Unit,
    onBuildFinancialId: () -> Unit,
    onReadiness: () -> Unit,
    onKyb: () -> Unit,
    onAdvisor: () -> Unit,
    onEsg: () -> Unit,
    onCarbon: () -> Unit,
    onNotifications: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                SectionLabel(text = stringResource(R.string.common_sme_portal))
                Text(
                    text = data.company.name.ifBlank { stringResource(R.string.dash_your_company) },
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            NotificationBell(unread = data.unreadNotifications, onClick = onNotifications)
            AtlasWordmark(fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))
        FinancialIdCard(
            summary = data.summary,
            hasFinancialId = data.summary?.financialIdentityScore != null,
            onRequestFunding = onRequestFunding,
            onBuildFinancialId = onBuildFinancialId
        )

        Spacer(modifier = Modifier.height(24.dp))
        SectionLabel(text = stringResource(R.string.dash_overview))
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KpiTile(
                label = stringResource(R.string.dash_kpi_readiness),
                value = data.summary?.fundingReadinessScore?.let { "${it.roundToInt()}%" } ?: "—",
                modifier = Modifier.weight(1f),
                onClick = onReadiness
            )
            KpiTile(
                label = stringResource(R.string.dash_kpi_active),
                value = data.summary?.activeApplications?.toString() ?: "—",
                modifier = Modifier.weight(1f)
            )
            KpiTile(
                label = stringResource(R.string.dash_kpi_matched),
                value = data.summary?.matchedOpportunities?.toString() ?: "—",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        SectionLabel(text = stringResource(R.string.dash_grow))
        Spacer(modifier = Modifier.height(12.dp))
        ActionRow(
            title = stringResource(R.string.dash_readiness_title),
            subtitle = stringResource(R.string.dash_readiness_sub),
            onClick = onReadiness
        )
        Spacer(modifier = Modifier.height(10.dp))
        ActionRow(
            title = stringResource(R.string.dash_verification_title),
            subtitle = data.summary?.pendingDocuments?.takeIf { it > 0 }
                ?.let { stringResource(R.string.dash_verification_pending, it.toString()) }
                ?: stringResource(R.string.dash_verification_sub),
            onClick = onKyb
        )
        Spacer(modifier = Modifier.height(10.dp))
        ActionRow(
            title = stringResource(R.string.dash_advisor_title),
            subtitle = stringResource(R.string.dash_advisor_sub),
            onClick = onAdvisor
        )
        Spacer(modifier = Modifier.height(10.dp))
        ActionRow(
            title = stringResource(R.string.dash_esg_title),
            subtitle = data.summary?.esgScore?.let { stringResource(R.string.dash_esg_score, it.roundToInt().toString()) }
                ?: stringResource(R.string.dash_esg_sub),
            onClick = onEsg
        )
        Spacer(modifier = Modifier.height(10.dp))
        ActionRow(
            title = stringResource(R.string.dash_carbon_title),
            subtitle = data.summary?.carbonFootprint?.let { stringResource(R.string.dash_carbon_recorded, it.roundToInt().toString()) }
                ?: stringResource(R.string.dash_carbon_sub),
            onClick = onCarbon
        )

        if (data.summary == null) {
            Text(
                text = stringResource(R.string.dash_preparing),
                modifier = Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun NotificationBell(unread: Int, onClick: () -> Unit) {
    Box {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = stringResource(R.string.notif_title)
            )
        }
        if (unread > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp)
                    .size(16.dp)
                    .background(Gold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (unread > 9) "9+" else unread.toString(),
                    color = Ink,
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    lineHeight = 9.sp
                )
            }
        }
    }
}

@Composable
private fun FinancialIdCard(
    summary: CompanySummary?,
    hasFinancialId: Boolean,
    onRequestFunding: () -> Unit,
    onBuildFinancialId: () -> Unit
) {
    InkPanel {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.dash_financial_id),
                modifier = Modifier.weight(1f),
                color = Gold,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp
            )
            Text(
                text = summary?.companyId?.let { "ATL-" + it.toString().padStart(4, '0') } ?: stringResource(R.string.dash_id_pending),
                color = Paper,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.dash_fi_score),
            color = InkMuted,
            style = MaterialTheme.typography.labelMedium
        )
        Text(
            text = summary?.financialIdentityScore?.roundToInt()?.toString() ?: "—",
            color = Paper,
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 48.sp,
            lineHeight = 54.sp
        )

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = InkLine)
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            InkStat(
                label = stringResource(R.string.dash_esg_rating),
                value = EsgRating.letter(summary?.esgScore) ?: "—",
                modifier = Modifier.weight(1f)
            )
            InkStat(
                label = stringResource(R.string.dash_readiness),
                value = summary?.fundingReadinessScore?.let { "${it.roundToInt()}%" } ?: "—",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        if (hasFinancialId) {
            PrimaryButton(
                text = stringResource(R.string.dash_request_funding),
                onClick = onRequestFunding,
                modifier = Modifier.fillMaxWidth(),
                containerColor = Gold,
                contentColor = Ink
            )
        } else {
            PrimaryButton(
                text = stringResource(R.string.dash_build_financial_id),
                onClick = onBuildFinancialId,
                modifier = Modifier.fillMaxWidth(),
                containerColor = Gold,
                contentColor = Ink
            )
        }
    }
}

@Composable
private fun InkStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = InkMuted,
            style = MaterialTheme.typography.labelMedium
        )
        Text(
            text = value,
            modifier = Modifier.padding(top = 2.dp),
            color = Paper,
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp
        )
    }
}

@Composable
private fun KpiTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    AtlasCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(14.dp)
        ) {
            Text(
                text = value,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActionRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = subtitle,
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = Gold
            )
        }
    }
}
