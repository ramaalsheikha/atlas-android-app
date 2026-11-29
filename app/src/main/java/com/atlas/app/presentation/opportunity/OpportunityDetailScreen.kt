package com.atlas.app.presentation.opportunity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.atlas.app.domain.model.OpportunityDetail
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.PrimaryButton
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.StatusPill
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.theme.Gold
import com.atlas.app.presentation.theme.GoldSoft
import com.atlas.app.presentation.theme.SpaceGrotesk
import com.atlas.app.presentation.theme.emeraldTone

@Composable
fun OpportunityDetailScreen(
    onBack: () -> Unit,
    onApplied: (applicationId: String, title: String) -> Unit,
    viewModel: OpportunityDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val applyState by viewModel.applyState.collectAsStateWithLifecycle()

    LaunchedEffect(applyState.submitted) {
        applyState.submitted?.let { application ->
            val title = (state as? UiState.Success)?.data?.title.orEmpty()
            onApplied(application.id, title)
        }
    }

    when (val current = state) {
        is UiState.Loading -> LoadingContent()
        is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
        is UiState.Success -> DetailContent(
            detail = current.data,
            applyState = applyState,
            onBack = onBack,
            onApply = viewModel::apply
        )
    }
}

@Composable
private fun DetailContent(
    detail: OpportunityDetail,
    applyState: ApplyState,
    onBack: () -> Unit,
    onApply: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.common_back)
            )
        }

        StatusPill(
            text = detail.type.ifBlank { stringResource(R.string.market_type_funding) },
            contentColor = Gold,
            containerColor = GoldSoft
        )
        Text(
            text = detail.title,
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = detail.provider,
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.market_amount),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = detail.amountLabel.ifBlank { "—" },
                        modifier = Modifier.padding(top = 4.dp),
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (detail.currency.isNotBlank()) {
                    Text(
                        text = detail.currency,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        detail.description?.takeIf { it.isNotBlank() }?.let { description ->
            SectionLabel(text = stringResource(R.string.market_about), modifier = Modifier.padding(top = 24.dp, bottom = 8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        SectionLabel(text = stringResource(R.string.market_eligibility), modifier = Modifier.padding(top = 24.dp, bottom = 8.dp))
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (detail.minRevenue.isNotBlank()) {
                    EligibilityRow(label = stringResource(R.string.market_min_revenue), value = detail.minRevenue)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                }
                Text(
                    text = detail.eligibility.ifBlank { stringResource(R.string.market_eligibility_pending) },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (detail.industries.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.market_eligible_industries),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        detail.industries.take(3).forEach { industry ->
                            StatusPill(
                                text = industry,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                    if (detail.industries.size > 3) {
                        Text(
                            text = stringResource(R.string.market_more, (detail.industries.size - 3).toString()),
                            modifier = Modifier.padding(top = 8.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        applyState.error?.let { error ->
            Text(
                text = error,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        PrimaryButton(
            text = stringResource(R.string.market_apply),
            onClick = onApply,
            modifier = Modifier.fillMaxWidth(),
            loading = applyState.isSubmitting
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun EligibilityRow(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = emeraldTone()
        )
        Text(
            text = label,
            modifier = Modifier
                .padding(start = 8.dp)
                .weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
