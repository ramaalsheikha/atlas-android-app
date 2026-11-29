package com.atlas.app.presentation.marketplace

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.EmptyContent
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.StatusPill
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.theme.EmeraldSoft
import com.atlas.app.presentation.theme.Gold
import com.atlas.app.presentation.theme.GoldSoft
import com.atlas.app.presentation.theme.SpaceGrotesk
import com.atlas.app.presentation.theme.emeraldTone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceScreen(
    onOpportunityClick: (String) -> Unit,
    smeView: Boolean = true,
    viewModel: MarketplaceViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel(text = stringResource(R.string.market_section))
            Text(
                text = stringResource(R.string.market_title),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = stringResource(
                    if (smeView) R.string.market_subtitle else R.string.market_subtitle_provider
                ),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MarketFilter.entries.forEach { entry ->
                FilterChip(
                    selected = filter == entry,
                    onClick = { viewModel.onFilterSelected(entry) },
                    label = { Text(filterLabel(entry)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldSoft,
                        selectedLabelColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }

        when (val current = state) {
            is UiState.Loading -> LoadingContent()
            is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
            is UiState.Success -> {
                if (current.data.isEmpty()) {
                    EmptyContent(
                        title = stringResource(R.string.market_empty_title),
                        subtitle = stringResource(R.string.market_empty_sub)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(current.data, key = { it.id }) { card ->
                            OpportunityCard(card = card, onClick = { onOpportunityClick(card.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OpportunityCard(card: MarketCard, onClick: () -> Unit) {
    AtlasCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPill(
                    text = card.type.ifBlank { stringResource(R.string.market_type_funding) },
                    contentColor = Gold,
                    containerColor = GoldSoft
                )
                Spacer(modifier = Modifier.weight(1f))
                card.matchScore?.let { score ->
                    StatusPill(
                        text = stringResource(R.string.market_match, score.toString()),
                        contentColor = emeraldTone(),
                        containerColor = EmeraldSoft
                    )
                }
                if (card.matchScore == null && card.status.isNotBlank()) {
                    StatusPill(
                        text = card.status,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
            Text(
                text = card.title,
                modifier = Modifier.padding(top = 12.dp),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = card.provider,
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = card.amountLabel,
                    modifier = Modifier.weight(1f),
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.market_applicants, card.applicantCount.toString()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun filterLabel(filter: MarketFilter): String = stringResource(
    when (filter) {
        MarketFilter.ALL -> R.string.market_filter_all
        MarketFilter.MATCHED -> R.string.market_filter_matched
        MarketFilter.LOAN -> R.string.market_filter_loan
        MarketFilter.GRANT -> R.string.market_filter_grant
        MarketFilter.INVESTMENT -> R.string.market_filter_investment
        MarketFilter.GOVERNMENT -> R.string.market_filter_government
    }
)
