package com.atlas.app.presentation.companies

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import com.atlas.app.presentation.admin.CompaniesViewModel
import com.atlas.app.presentation.common.EmptyContent
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.portal.ListRowCard
import com.atlas.app.presentation.portal.PortalHeader
import com.atlas.app.presentation.portal.TextPill
import com.atlas.app.presentation.portal.titleCase
import kotlin.math.roundToInt
import com.atlas.app.presentation.portal.RefreshOnResume

@Composable
fun CompaniesScreen(
    portalLabel: String,
    onCompanyClick: (Int) -> Unit,
    viewModel: CompaniesViewModel = hiltViewModel()
) {
    RefreshOnResume(viewModel::load)

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Spacer(modifier = Modifier.height(24.dp))
        PortalHeader(
            sectionLabel = portalLabel,
            title = stringResource(R.string.companies_title)
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = stringResource(R.string.common_search)) },
            singleLine = true
        )

        when (val current = state) {
            is UiState.Loading -> LoadingContent()
            is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
            is UiState.Success -> {
                val filtered = current.data.filter {
                    query.isBlank() ||
                        it.name.contains(query, ignoreCase = true) ||
                        it.industry.contains(query, ignoreCase = true) ||
                        it.governorate.contains(query, ignoreCase = true)
                }
                if (filtered.isEmpty()) {
                    EmptyContent(
                        title = stringResource(R.string.companies_empty),
                        subtitle = stringResource(R.string.companies_empty_sub)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { company ->
                            ListRowCard(
                                title = company.name,
                                subtitle = listOf(company.industry, company.governorate)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" · "),
                                trailingLabel = company.fundingReadinessScore
                                    ?.let { "${it.roundToInt()}" },
                                status = { TextPill(text = titleCase(company.status)) },
                                onClick = { onCompanyClick(company.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
