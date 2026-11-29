package com.atlas.app.presentation.bank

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.domain.model.ApplicationStatus
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.EmptyContent
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.GhostButton
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.PrimaryButton
import com.atlas.app.presentation.common.ScreenHeader
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.portal.ApplicationStatusPill
import com.atlas.app.presentation.portal.ListRowCard
import com.atlas.app.presentation.portal.MetricRow
import com.atlas.app.presentation.portal.PortalHeader
import com.atlas.app.presentation.portal.money
import com.atlas.app.presentation.portal.titleCase
import kotlin.math.roundToInt
import com.atlas.app.presentation.portal.RefreshOnResume

private val FILTERS = listOf(
    null to R.string.review_filter_all,
    "submitted" to R.string.review_filter_submitted,
    "under_review" to R.string.review_filter_review,
    "approved" to R.string.review_filter_approved,
    "rejected" to R.string.review_filter_rejected
)

@Composable
fun ReviewListScreen(
    portalLabel: String,
    onApplicationClick: (Int) -> Unit,
    viewModel: ReviewListViewModel = hiltViewModel()
) {
    RefreshOnResume(viewModel::load)

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Spacer(modifier = Modifier.height(24.dp))
        PortalHeader(
            sectionLabel = portalLabel,
            title = stringResource(R.string.review_title)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FILTERS.forEach { (value, labelRes) ->
                FilterChip(
                    selected = filter == value,
                    onClick = { viewModel.setFilter(value) },
                    label = { Text(text = stringResource(labelRes)) }
                )
            }
        }

        when (val current = state) {
            is UiState.Loading -> LoadingContent()
            is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
            is UiState.Success -> if (current.data.applications.isEmpty()) {
                EmptyContent(
                    title = stringResource(R.string.review_empty),
                    subtitle = stringResource(R.string.review_empty_sub)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(current.data.applications, key = { it.id }) { application ->
                        ListRowCard(
                            title = application.companyName,
                            subtitle = "${application.opportunityTitle} · ${money(application.requestedAmount, application.currency)}",
                            trailingLabel = application.aiRiskScore?.let { "${it.roundToInt()}" },
                            status = { ApplicationStatusPill(status = application.status) },
                            onClick = { onApplicationClick(application.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewDetailScreen(
    portalLabel: String,
    onBack: () -> Unit,
    onCreditMemo: (Int) -> Unit,
    onDealRoom: (Int) -> Unit,
    viewModel: ReviewDetailViewModel = hiltViewModel()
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
            title = stringResource(R.string.review_detail_title),
            onBack = onBack
        )
        when (val current = state) {
            is UiState.Loading -> LoadingContent()
            is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
            is UiState.Success -> {
                val application = current.data.application
                var notes by remember(application.id) { mutableStateOf(application.reviewNotes.orEmpty()) }
                var amount by remember(application.id) {
                    mutableStateOf(
                        (application.approvedAmount ?: application.requestedAmount).roundToInt().toString()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = application.companyName,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = application.opportunityTitle,
                            modifier = Modifier.padding(top = 4.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ApplicationStatusPill(status = application.status)
                }

                Spacer(modifier = Modifier.height(20.dp))
                AtlasCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        MetricRow(
                            label = stringResource(R.string.review_requested),
                            value = money(application.requestedAmount, application.currency)
                        )
                        application.aiRiskScore?.let {
                            MetricRow(
                                label = stringResource(R.string.review_risk),
                                value = it.roundToInt().toString()
                            )
                        }
                        MetricRow(
                            label = stringResource(R.string.programs_detail_title),
                            value = titleCase(application.type)
                        )
                        application.submittedAt?.let {
                            MetricRow(
                                label = stringResource(R.string.review_filter_submitted),
                                value = it.take(10)
                            )
                        }
                    }
                }

                application.purpose?.takeIf { it.isNotBlank() }?.let {
                    Spacer(modifier = Modifier.height(20.dp))
                    SectionLabel(text = stringResource(R.string.review_purpose))
                    Text(
                        text = it,
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                SectionLabel(text = stringResource(R.string.review_decision))
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { value -> amount = value.filter { it.isDigit() } },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.review_approved_amount)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.review_notes)) },
                    minLines = 3
                )

                current.data.message?.let {
                    Text(
                        text = it,
                        modifier = Modifier.padding(top = 12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryButton(
                        text = stringResource(R.string.review_action_approve),
                        onClick = {
                            viewModel.decide("approved", notes, amount.toDoubleOrNull())
                        },
                        modifier = Modifier.weight(1f),
                        loading = current.data.submitting
                    )
                    GhostButton(
                        text = stringResource(R.string.review_action_reject),
                        onClick = { viewModel.decide("rejected", notes, null) },
                        modifier = Modifier.weight(1f),
                        enabled = !current.data.submitting
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                GhostButton(
                    text = stringResource(R.string.review_action_review),
                    onClick = { viewModel.decide("under_review", notes, null) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !current.data.submitting
                )

                Spacer(modifier = Modifier.height(20.dp))
                ListRowCard(
                    title = stringResource(R.string.review_credit_memo),
                    subtitle = stringResource(R.string.memo_recommendation),
                    onClick = { onCreditMemo(application.id) }
                )
                if (application.status == ApplicationStatus.APPROVED ||
                    application.status == ApplicationStatus.DISBURSED
                ) {
                    Spacer(modifier = Modifier.height(10.dp))
                    ListRowCard(
                        title = stringResource(R.string.review_open_deal_room),
                        subtitle = application.opportunityTitle,
                        onClick = { onDealRoom(application.id) }
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
