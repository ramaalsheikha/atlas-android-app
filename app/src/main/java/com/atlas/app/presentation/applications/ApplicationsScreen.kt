package com.atlas.app.presentation.applications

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.domain.model.ApplicationStatus
import com.atlas.app.domain.model.FundingApplication
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.GhostButton
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.StatusPill
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.theme.BlueSoft
import com.atlas.app.presentation.theme.Emerald
import com.atlas.app.presentation.theme.EmeraldSoft
import com.atlas.app.presentation.theme.Gold
import com.atlas.app.presentation.theme.GoldSoft
import com.atlas.app.presentation.theme.RedSoft
import com.atlas.app.presentation.theme.SpaceGrotesk
import com.atlas.app.presentation.theme.blueTone
import com.atlas.app.presentation.theme.emeraldTone
import com.atlas.app.presentation.theme.redTone
import com.atlas.app.presentation.portal.RefreshOnResume

@Composable
fun ApplicationsScreen(
    onBrowseMarketplace: () -> Unit,
    onOpenDealRoom: (String) -> Unit,
    viewModel: ApplicationsViewModel = hiltViewModel()
) {
    RefreshOnResume(viewModel::load)

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel(text = stringResource(R.string.apps_section))
            Text(
                text = stringResource(R.string.apps_title),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        when (val current = state) {
            is UiState.Loading -> LoadingContent()
            is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
            is UiState.Success -> {
                if (current.data.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.apps_empty_title),
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = stringResource(R.string.apps_empty_sub),
                            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        GhostButton(text = stringResource(R.string.apps_browse), onClick = onBrowseMarketplace)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(current.data, key = { it.id }) { application ->
                            ApplicationCard(
                                application = application,
                                onOpenDealRoom = onOpenDealRoom
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApplicationCard(
    application: FundingApplication,
    onOpenDealRoom: (String) -> Unit
) {
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = application.opportunityTitle.ifBlank { stringResource(R.string.apps_fallback_title) },
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium
                )
                ApplicationStatusPill(status = application.status)
            }
            if (application.provider.isNotBlank()) {
                Text(
                    text = application.provider,
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (application.amountLabel.isNotBlank()) {
                    Text(
                        text = application.amountLabel,
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                application.submittedAt?.takeIf { it.isNotBlank() }?.let { submitted ->
                    Text(
                        text = stringResource(R.string.apps_submitted_on, submitted.substringBefore('T')),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (application.status == ApplicationStatus.APPROVED || application.status == ApplicationStatus.DISBURSED) {
                GhostButton(
                    text = stringResource(R.string.apps_open_deal_room),
                    onClick = { onOpenDealRoom(application.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )
            }
        }
    }
}

@Composable
fun ApplicationStatusPill(status: ApplicationStatus) {
    val (content, container) = when (status) {
        ApplicationStatus.DRAFT -> MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceVariant
        ApplicationStatus.SUBMITTED -> blueTone() to BlueSoft
        ApplicationStatus.UNDER_REVIEW -> Gold to GoldSoft
        ApplicationStatus.APPROVED -> emeraldTone() to EmeraldSoft
        ApplicationStatus.REJECTED -> redTone() to RedSoft
        ApplicationStatus.DISBURSED -> Color.White to Emerald
        ApplicationStatus.UNKNOWN -> MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceVariant
    }
    StatusPill(text = applicationStatusLabel(status), contentColor = content, containerColor = container)
}

@Composable
fun applicationStatusLabel(status: ApplicationStatus): String = stringResource(
    when (status) {
        ApplicationStatus.DRAFT -> R.string.apps_status_draft
        ApplicationStatus.SUBMITTED -> R.string.apps_status_submitted
        ApplicationStatus.UNDER_REVIEW -> R.string.apps_status_under_review
        ApplicationStatus.APPROVED -> R.string.apps_status_approved
        ApplicationStatus.REJECTED -> R.string.apps_status_rejected
        ApplicationStatus.DISBURSED -> R.string.apps_status_disbursed
        ApplicationStatus.UNKNOWN -> R.string.apps_status_pending
    }
)
