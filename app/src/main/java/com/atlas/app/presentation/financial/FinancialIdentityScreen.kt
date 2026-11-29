package com.atlas.app.presentation.financial

import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.domain.model.FinancialDataStatus
import com.atlas.app.domain.model.FinancialIdentity
import com.atlas.app.domain.model.FinancialSlot
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.AtlasTextField
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.GhostButton
import com.atlas.app.presentation.common.InkPanel
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.PrimaryButton
import com.atlas.app.presentation.common.ScreenHeader
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.StatusPill
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.theme.EmeraldSoft
import com.atlas.app.presentation.theme.Gold
import com.atlas.app.presentation.theme.GoldSoft
import com.atlas.app.presentation.theme.GraphiteSoft
import com.atlas.app.presentation.theme.Ink
import com.atlas.app.presentation.theme.InkLine
import com.atlas.app.presentation.theme.InkMuted
import com.atlas.app.presentation.theme.Paper
import com.atlas.app.presentation.theme.RedSoft
import com.atlas.app.presentation.theme.SpaceGrotesk
import com.atlas.app.presentation.theme.blueTone
import com.atlas.app.presentation.theme.emeraldTone
import com.atlas.app.presentation.theme.graphiteTone
import com.atlas.app.presentation.theme.redTone
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun FinancialIdentityScreen(
    onBack: () -> Unit,
    viewModel: FinancialIdentityViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val docsState by viewModel.docsState.collectAsStateWithLifecycle()

    LaunchedEffect(docsState.generated) {
        if (docsState.generated) {
            Toast.makeText(context, context.getString(R.string.fi_docs_success), Toast.LENGTH_SHORT).show()
            viewModel.consumeGenerated()
        }
    }

    when (val current = state) {
        is UiState.Loading -> LoadingContent()
        is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
        is UiState.Success -> FinancialIdentityContent(
            data = current.data,
            formState = formState,
            docsState = docsState,
            onBack = onBack,
            onRevenueChange = viewModel::onRevenueChange,
            onNetProfitChange = viewModel::onNetProfitChange,
            onTotalAssetsChange = viewModel::onTotalAssetsChange,
            onTotalLiabilitiesChange = viewModel::onTotalLiabilitiesChange,
            onCashFlowChange = viewModel::onCashFlowChange,
            onSubmit = viewModel::submit,
            onGenerateFromDocuments = viewModel::generateFromDocuments,
            onDismissDocsError = viewModel::dismissDocsError
        )
    }
}

@Composable
private fun FinancialIdentityContent(
    data: FinancialIdentityData,
    formState: FinancialFormState,
    docsState: DocsGenerationState,
    onBack: () -> Unit,
    onRevenueChange: (String) -> Unit,
    onNetProfitChange: (String) -> Unit,
    onTotalAssetsChange: (String) -> Unit,
    onTotalLiabilitiesChange: (String) -> Unit,
    onCashFlowChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onGenerateFromDocuments: () -> Unit,
    onDismissDocsError: () -> Unit
) {
    val identity = data.identity
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        ScreenHeader(
            sectionLabel = stringResource(R.string.fi_section),
            title = if (identity == null) stringResource(R.string.fi_title_build) else stringResource(R.string.fi_title_view),
            onBack = onBack
        )

        if (identity != null) {
            Spacer(modifier = Modifier.height(16.dp))
            ScoreBreakdownCard(identity)
        } else {
            Text(
                text = stringResource(R.string.fi_subtitle),
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        val docStatus = data.docStatus
        if (data.aiEnabled && docStatus != null && docStatus.hasAnyData) {
            Spacer(modifier = Modifier.height(24.dp))
            FinancialDocsCard(
                docStatus = docStatus,
                docsState = docsState,
                onGenerate = onGenerateFromDocuments,
                onDismissError = onDismissDocsError
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        SectionLabel(text = if (identity == null) stringResource(R.string.fi_section_figures) else stringResource(R.string.fi_section_update))
        Spacer(modifier = Modifier.height(12.dp))
        AtlasTextField(
            value = formState.revenue,
            onValueChange = onRevenueChange,
            label = stringResource(R.string.fi_revenue),
            keyboardType = KeyboardType.Decimal
        )
        Spacer(modifier = Modifier.height(12.dp))
        AtlasTextField(
            value = formState.netProfit,
            onValueChange = onNetProfitChange,
            label = stringResource(R.string.fi_net_profit),
            keyboardType = KeyboardType.Decimal
        )
        Spacer(modifier = Modifier.height(12.dp))
        AtlasTextField(
            value = formState.totalAssets,
            onValueChange = onTotalAssetsChange,
            label = stringResource(R.string.fi_total_assets),
            keyboardType = KeyboardType.Decimal
        )
        Spacer(modifier = Modifier.height(12.dp))
        AtlasTextField(
            value = formState.totalLiabilities,
            onValueChange = onTotalLiabilitiesChange,
            label = stringResource(R.string.fi_total_liabilities),
            keyboardType = KeyboardType.Decimal
        )
        Spacer(modifier = Modifier.height(12.dp))
        AtlasTextField(
            value = formState.cashFlow,
            onValueChange = onCashFlowChange,
            label = stringResource(R.string.fi_cash_flow),
            keyboardType = KeyboardType.Decimal
        )

        (formState.errorRes?.let { stringResource(it) } ?: formState.error)?.let { error ->
            Text(
                text = error,
                modifier = Modifier.padding(top = 12.dp),
                style = MaterialTheme.typography.bodySmall,
                color = redTone()
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        PrimaryButton(
            text = if (identity == null) stringResource(R.string.fi_generate) else stringResource(R.string.fi_regenerate),
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth(),
            enabled = formState.isValid,
            loading = formState.isSubmitting,
            containerColor = Gold,
            contentColor = Ink
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun FinancialDocsCard(
    docStatus: FinancialDataStatus,
    docsState: DocsGenerationState,
    onGenerate: () -> Unit,
    onDismissError: () -> Unit
) {
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionLabel(text = stringResource(R.string.fi_docs_section))
            Text(
                text = stringResource(R.string.fi_docs_title),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(R.string.fi_docs_subtitle),
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))
            FinancialSlotRow(label = stringResource(R.string.fi_docs_revenue), slot = docStatus.revenue)
            FinancialSlotRow(label = stringResource(R.string.fi_docs_net_profit), slot = docStatus.netProfit)
            FinancialSlotRow(label = stringResource(R.string.fi_docs_total_assets), slot = docStatus.totalAssets)
            FinancialSlotRow(label = stringResource(R.string.fi_docs_total_liabilities), slot = docStatus.totalLiabilities)
            FinancialSlotRow(label = stringResource(R.string.fi_docs_cash_flow), slot = docStatus.cashFlow)

            if (docStatus.periodMismatch.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = Gold
                    )
                    Text(
                        text = stringResource(
                            R.string.fi_docs_period_mismatch,
                            docStatus.periodMismatch.joinToString(", ")
                        ),
                        modifier = Modifier.padding(start = 6.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = Gold
                    )
                }
            }

            docsState.error?.let { error ->
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = redTone()
                )
                GhostButton(
                    text = stringResource(R.string.common_dismiss),
                    onClick = onDismissError,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            PrimaryButton(
                text = stringResource(R.string.fi_docs_generate),
                onClick = onGenerate,
                modifier = Modifier.fillMaxWidth(),
                enabled = docStatus.complete,
                loading = docsState.isGenerating,
                containerColor = Gold,
                contentColor = Ink
            )
            if (!docStatus.complete) {
                Text(
                    text = stringResource(R.string.fi_docs_incomplete),
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FinancialSlotRow(label: String, slot: FinancialSlot) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val (icon, tint) = when {
            slot.filled && slot.estimated -> Icons.Outlined.CheckCircle to Gold
            slot.filled -> Icons.Outlined.CheckCircle to emeraldTone()
            else -> Icons.Outlined.Info to MaterialTheme.colorScheme.onSurfaceVariant
        }
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = tint
        )
        Text(
            text = label,
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp),
            style = MaterialTheme.typography.bodySmall,
            color = if (slot.filled) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
        if (slot.filled) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "%,.0f".format(Locale.US, slot.value ?: 0.0),
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val meta = listOfNotNull(
                    slot.period,
                    if (slot.estimated) stringResource(R.string.fi_docs_estimated) else null
                ).joinToString(" · ")
                if (meta.isNotEmpty()) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (slot.estimated) Gold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Text(
                text = stringResource(R.string.fi_docs_missing),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ScoreBreakdownCard(identity: FinancialIdentity) {
    InkPanel {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.fi_overall),
                    color = InkMuted,
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = identity.overallScore.roundToInt().toString(),
                    color = Paper,
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 48.sp,
                    lineHeight = 54.sp
                )
            }
            ReadinessTierPill(identity.fundingReadiness)
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = InkLine)
        Spacer(modifier = Modifier.height(16.dp))

        InkScoreBar(label = stringResource(R.string.fi_credit), score = identity.creditScore, color = Gold)
        Spacer(modifier = Modifier.height(12.dp))
        InkScoreBar(label = stringResource(R.string.fi_liquidity), score = identity.liquidityScore, color = blueTone())
        Spacer(modifier = Modifier.height(12.dp))
        InkScoreBar(label = stringResource(R.string.fi_solvency), score = identity.solvencyScore, color = emeraldTone())
        Spacer(modifier = Modifier.height(12.dp))
        InkScoreBar(label = stringResource(R.string.fi_profitability), score = identity.profitabilityScore, color = Gold)
        Spacer(modifier = Modifier.height(12.dp))
        InkScoreBar(label = stringResource(R.string.fi_risk), score = identity.riskScore, color = blueTone())

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = InkLine)
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = stringResource(R.string.fi_debt_ratio), color = InkMuted, style = MaterialTheme.typography.labelMedium)
                Text(
                    text = "%.2f".format(Locale.US, identity.debtRatio),
                    color = Paper,
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = stringResource(R.string.fi_current_ratio), color = InkMuted, style = MaterialTheme.typography.labelMedium)
                Text(
                    text = "%.2f".format(Locale.US, identity.currentRatio),
                    color = Paper,
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                )
            }
        }

        if (identity.aiInsights.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = identity.aiInsights,
                color = InkMuted,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun InkScoreBar(label: String, score: Double, color: Color) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                color = InkMuted,
                style = MaterialTheme.typography.labelMedium
            )
            Text(
                text = score.roundToInt().toString(),
                color = Paper,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(InkLine)
        ) {
            Box(
                modifier = Modifier
                    .height(6.dp)
                    .fillMaxWidth((score / 100.0).toFloat().coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}

@Composable
fun ReadinessTierPill(tier: String) {
    val (content, container) = when (tier.lowercase()) {
        "excellent" -> emeraldTone() to EmeraldSoft
        "high" -> Gold to GoldSoft
        "medium" -> graphiteTone() to GraphiteSoft
        "low" -> redTone() to RedSoft
        else -> graphiteTone() to GraphiteSoft
    }
    StatusPill(
        text = readinessTierLabel(tier),
        contentColor = content,
        containerColor = container
    )
}

@Composable
fun readinessTierLabel(tier: String): String = when (tier.lowercase()) {
    "excellent" -> stringResource(R.string.fi_tier_excellent)
    "high" -> stringResource(R.string.fi_tier_high)
    "medium" -> stringResource(R.string.fi_tier_medium)
    "low" -> stringResource(R.string.fi_tier_low)
    else -> tier.replaceFirstChar { it.uppercase() }.ifBlank { stringResource(R.string.fi_tier_pending) }
}
