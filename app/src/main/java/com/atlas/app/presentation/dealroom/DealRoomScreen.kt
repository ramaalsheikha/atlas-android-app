package com.atlas.app.presentation.dealroom

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.BuildConfig
import com.atlas.app.R
import com.atlas.app.domain.model.DealFundingStatus
import com.atlas.app.domain.model.DealRoom
import com.atlas.app.domain.model.DealSignature
import com.atlas.app.domain.model.DealStatus
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.GhostButton
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.PrimaryButton
import com.atlas.app.presentation.common.ProgressTrack
import com.atlas.app.presentation.common.ScreenHeader
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.StatusPill
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.theme.BlueSoft
import com.atlas.app.presentation.theme.Emerald
import com.atlas.app.presentation.theme.EmeraldSoft
import com.atlas.app.presentation.theme.Gold
import com.atlas.app.presentation.theme.GoldSoft
import com.atlas.app.presentation.theme.SpaceGrotesk
import com.atlas.app.presentation.theme.blueTone
import com.atlas.app.presentation.theme.emeraldTone
import java.util.Locale

@Composable
fun DealRoomScreen(
    onBack: () -> Unit,
    viewModel: DealRoomViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val signState by viewModel.signState.collectAsStateWithLifecycle()

    when (val current = state) {
        is UiState.Loading -> LoadingContent()
        is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
        is UiState.Success -> DealRoomContent(
            deal = current.data,
            signState = signState,
            onBack = onBack,
            onSign = viewModel::sign
        )
    }
}

@Composable
private fun DealRoomContent(
    deal: DealRoom,
    signState: SignState,
    onBack: () -> Unit,
    onSign: () -> Unit
) {
    var showSignDialog by remember { mutableStateOf(false) }

    if (showSignDialog) {
        AlertDialog(
            onDismissRequest = { showSignDialog = false },
            title = { Text(text = stringResource(R.string.deal_sign_confirm_title)) },
            text = { Text(text = stringResource(R.string.deal_sign_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignDialog = false
                        onSign()
                    }
                ) {
                    Text(text = stringResource(R.string.deal_sign_confirm_action))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignDialog = false }) {
                    Text(text = stringResource(R.string.deal_sign_cancel))
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        ScreenHeader(
            sectionLabel = stringResource(R.string.deal_section),
            title = stringResource(R.string.deal_title),
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(20.dp))
        SummaryCard(deal = deal)

        SectionLabel(
            text = stringResource(R.string.deal_provider_title),
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
        )
        ProviderCard(deal = deal)

        SectionLabel(
            text = stringResource(R.string.deal_agreement_title),
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
        )
        AgreementCard(deal = deal)

        SectionLabel(
            text = stringResource(R.string.deal_signature_title),
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
        )
        SignatureCard(
            deal = deal,
            signState = signState,
            onSignClick = { showSignDialog = true }
        )

        SectionLabel(
            text = stringResource(R.string.deal_activity_title),
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
        )
        ActivityCard(deal = deal)

        SectionLabel(
            text = stringResource(R.string.deal_funding_title),
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
        )
        FundingStatusCard(deal = deal)

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun SummaryCard(deal: DealRoom) {
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = deal.summary.opportunityTitle,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium
                )
                DealStatusPill(status = deal.status)
            }
            Text(
                text = stringResource(R.string.deal_amount),
                modifier = Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = formatAmount(deal.summary.amount),
                    modifier = Modifier.padding(top = 4.dp),
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (deal.summary.currency.isNotBlank()) {
                    Text(
                        text = deal.summary.currency,
                        modifier = Modifier.padding(start = 6.dp, bottom = 3.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            SummaryRow(label = stringResource(R.string.deal_funding_type), value = deal.summary.fundingType)
            SummaryRow(label = stringResource(R.string.deal_provider_label), value = deal.provider.name)
            SummaryRow(label = stringResource(R.string.deal_company_label), value = deal.summary.companyName)
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    if (value.isBlank()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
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

@Composable
private fun ProviderCard(deal: DealRoom) {
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = deal.provider.name,
                style = MaterialTheme.typography.titleMedium
            )
            if (deal.provider.description.isNotBlank()) {
                Text(
                    text = deal.provider.description,
                    modifier = Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AgreementCard(deal: DealRoom) {
    val context = LocalContext.current
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (deal.agreementUrl != null) {
                deal.agreementFileName?.let { fileName ->
                    Text(
                        text = fileName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                GhostButton(
                    text = stringResource(R.string.deal_agreement_view),
                    onClick = {
                        val url = fullAgreementUrl(deal.agreementUrl)
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = stringResource(R.string.deal_agreement_waiting),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SignatureCard(
    deal: DealRoom,
    signState: SignState,
    onSignClick: () -> Unit
) {
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            StepIndicator(
                steps = listOf(
                    stringResource(R.string.deal_stage_draft),
                    stringResource(R.string.deal_stage_provider_signed),
                    stringResource(R.string.deal_stage_sme_signed),
                    stringResource(R.string.deal_stage_completed)
                ),
                completedCount = signatureStageCount(deal.status)
            )
            if (deal.signatures.isEmpty()) {
                Text(
                    text = stringResource(R.string.deal_no_signatures),
                    modifier = Modifier.padding(top = 16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                deal.signatures.forEach { signature ->
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    SignatureRow(signature = signature)
                }
            }
            signState.error?.let { error ->
                Text(
                    text = error,
                    modifier = Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            if (deal.canSmeSign) {
                Spacer(modifier = Modifier.height(16.dp))
                PrimaryButton(
                    text = stringResource(R.string.deal_sign_button),
                    onClick = onSignClick,
                    modifier = Modifier.fillMaxWidth(),
                    loading = signState.isSubmitting
                )
            }
        }
    }
}

@Composable
private fun SignatureRow(signature: DealSignature) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = emeraldTone()
            )
            Text(
                text = signature.signerName,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .weight(1f),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = formatDateTime(signature.signedAt),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        val details = listOf(signature.organization, signature.role)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
        if (details.isNotBlank()) {
            Text(
                text = details,
                modifier = Modifier.padding(start = 24.dp, top = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActivityCard(deal: DealRoom) {
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (deal.activities.isEmpty()) {
                Text(
                    text = stringResource(R.string.deal_activity_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                deal.activities.forEachIndexed { index, activity ->
                    if (index > 0) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    }
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = activity.actor,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = formatDateTime(activity.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = activity.activity,
                            modifier = Modifier.padding(top = 2.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FundingStatusCard(deal: DealRoom) {
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            StepIndicator(
                steps = listOf(
                    stringResource(R.string.deal_funding_pending_signatures),
                    stringResource(R.string.deal_funding_awaiting_transfer),
                    stringResource(R.string.deal_funding_funds_transferred)
                ),
                completedCount = fundingStageCount(deal.fundingStatus)
            )
            if (deal.status == DealStatus.COMPLETED) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(EmeraldSoft)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.deal_completed_banner),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = emeraldTone()
                    )
                }
            }
        }
    }
}

@Composable
private fun StepIndicator(steps: List<String>, completedCount: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        ProgressTrack(
            progress = completedCount / steps.size.toFloat(),
            color = if (completedCount >= steps.size) Emerald else Gold
        )
        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
        ) {
            steps.forEachIndexed { index, label ->
                StepItem(
                    label = label,
                    done = index < completedCount,
                    current = index == completedCount,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StepItem(
    label: String,
    done: Boolean,
    current: Boolean,
    modifier: Modifier = Modifier
) {
    val circleColor = when {
        done -> Emerald
        current -> Gold
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(circleColor),
            contentAlignment = Alignment.Center
        ) {
            if (done) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                    tint = Color.White
                )
            }
        }
        Text(
            text = label,
            modifier = Modifier.padding(top = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            color = if (done || current) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DealStatusPill(status: DealStatus) {
    val (content, container) = when (status) {
        DealStatus.AWAITING_AGREEMENT -> Gold to GoldSoft
        DealStatus.AGREEMENT_UPLOADED -> blueTone() to BlueSoft
        DealStatus.PROVIDER_SIGNED -> blueTone() to BlueSoft
        DealStatus.SIGNED -> emeraldTone() to EmeraldSoft
        DealStatus.COMPLETED -> Color.White to Emerald
        DealStatus.UNKNOWN -> MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceVariant
    }
    val label = stringResource(
        when (status) {
            DealStatus.AWAITING_AGREEMENT -> R.string.deal_status_awaiting_agreement
            DealStatus.AGREEMENT_UPLOADED -> R.string.deal_status_agreement_uploaded
            DealStatus.PROVIDER_SIGNED -> R.string.deal_status_provider_signed
            DealStatus.SIGNED -> R.string.deal_status_signed
            DealStatus.COMPLETED -> R.string.deal_status_completed
            DealStatus.UNKNOWN -> R.string.deal_status_pending
        }
    )
    StatusPill(text = label, contentColor = content, containerColor = container)
}

private fun signatureStageCount(status: DealStatus): Int = when (status) {
    DealStatus.AWAITING_AGREEMENT, DealStatus.AGREEMENT_UPLOADED, DealStatus.UNKNOWN -> 1
    DealStatus.PROVIDER_SIGNED -> 2
    DealStatus.SIGNED -> 3
    DealStatus.COMPLETED -> 4
}

private fun fundingStageCount(status: DealFundingStatus): Int = when (status) {
    DealFundingStatus.PENDING_SIGNATURES -> 1
    DealFundingStatus.AWAITING_TRANSFER -> 2
    DealFundingStatus.FUNDS_TRANSFERRED -> 3
    DealFundingStatus.UNKNOWN -> 0
}

private fun fullAgreementUrl(relativeUrl: String): String =
    if (relativeUrl.startsWith("http")) relativeUrl
    else BuildConfig.BASE_URL.trimEnd('/') + "/" + relativeUrl.trimStart('/')

private fun formatAmount(amount: Double): String =
    String.format(Locale.US, "%,.0f", amount)

private fun formatDateTime(iso: String): String {
    if (!iso.contains('T')) return iso
    val date = iso.substringBefore('T')
    val time = iso.substringAfter('T').take(5)
    return "$date $time"
}
