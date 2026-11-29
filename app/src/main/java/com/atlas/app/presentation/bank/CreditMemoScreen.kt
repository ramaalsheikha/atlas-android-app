package com.atlas.app.presentation.bank

import androidx.compose.foundation.layout.Column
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
import com.atlas.app.presentation.common.ScoreBar
import com.atlas.app.presentation.common.ScreenHeader
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.portal.MetricRow
import com.atlas.app.presentation.portal.TextPill
import com.atlas.app.presentation.portal.money
import com.atlas.app.presentation.portal.percent
import com.atlas.app.presentation.portal.titleCase
import kotlin.math.roundToInt

@Composable
fun CreditMemoScreen(
    portalLabel: String,
    onBack: () -> Unit,
    viewModel: CreditMemoViewModel = hiltViewModel()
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
            title = stringResource(R.string.memo_title),
            onBack = onBack
        )
        when (val current = state) {
            is UiState.Loading -> LoadingContent()
            is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
            is UiState.Success -> {
                val memo = current.data
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = memo.company.name, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "${memo.reference} · ${memo.generatedAt.take(10)}",
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))
                SectionLabel(text = stringResource(R.string.memo_borrower))
                Spacer(modifier = Modifier.height(12.dp))
                AtlasCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        MetricRow(
                            label = stringResource(R.string.company_detail_registration),
                            value = memo.company.registrationNumber.ifBlank { "—" }
                        )
                        MetricRow(
                            label = stringResource(R.string.company_detail_sector),
                            value = memo.company.industry.ifBlank { "—" }
                        )
                        MetricRow(
                            label = stringResource(R.string.company_detail_governorate),
                            value = memo.company.governorate.ifBlank { "—" }
                        )
                        MetricRow(
                            label = stringResource(R.string.company_detail_employees),
                            value = memo.company.employeeCount?.toString() ?: "—"
                        )
                        MetricRow(
                            label = stringResource(R.string.review_requested),
                            value = money(memo.application.requestedAmount, memo.application.currency)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                SectionLabel(text = stringResource(R.string.memo_financials))
                Spacer(modifier = Modifier.height(12.dp))
                AtlasCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        MetricRow(stringResource(R.string.memo_revenue), money(memo.financial.revenue))
                        MetricRow(stringResource(R.string.memo_net_profit), money(memo.financial.netProfit))
                        MetricRow(stringResource(R.string.memo_assets), money(memo.financial.totalAssets))
                        MetricRow(stringResource(R.string.memo_liabilities), money(memo.financial.totalLiabilities))
                        MetricRow(stringResource(R.string.memo_equity), money(memo.financial.equity))
                        MetricRow(stringResource(R.string.memo_cash_flow), money(memo.financial.cashFlow))
                    }
                }

                if (memo.financial.ratios.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionLabel(text = stringResource(R.string.memo_ratios))
                    Spacer(modifier = Modifier.height(12.dp))
                    AtlasCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            memo.financial.ratios.forEach { ratio ->
                                MetricRow(
                                    label = "${ratio.name} (${ratio.benchmark})",
                                    value = "${String.format(java.util.Locale.US, "%.2f", ratio.value)} · ${titleCase(ratio.status)}"
                                )
                            }
                        }
                    }
                }

                if (memo.financial.aiInsights.isNotBlank()) {
                    Spacer(modifier = Modifier.height(20.dp))
                    SectionLabel(text = stringResource(R.string.memo_ai_insights))
                    Text(
                        text = memo.financial.aiInsights,
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                SectionLabel(text = stringResource(R.string.memo_credit))
                Spacer(modifier = Modifier.height(12.dp))
                AtlasCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ScoreBar(
                            label = stringResource(R.string.memo_credit_score),
                            score = memo.credit.creditScore
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        MetricRow(stringResource(R.string.memo_pd), percent(memo.credit.probabilityOfDefault))
                        MetricRow(stringResource(R.string.memo_lgd), percent(memo.credit.lossGivenDefault))
                        MetricRow(stringResource(R.string.memo_expected_loss), money(memo.credit.expectedLoss))
                        MetricRow(stringResource(R.string.memo_capacity), money(memo.credit.fundingCapacityEstimate))
                        MetricRow(stringResource(R.string.bank_dash_risk), titleCase(memo.credit.riskCategory))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                SectionLabel(text = stringResource(R.string.memo_esg))
                Spacer(modifier = Modifier.height(12.dp))
                AtlasCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ScoreBar(
                            label = "${stringResource(R.string.memo_esg)} · ${memo.esg.rating}",
                            score = memo.esg.overallScore
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        MetricRow("Environmental", memo.esg.environmentalScore.roundToInt().toString())
                        MetricRow("Social", memo.esg.socialScore.roundToInt().toString())
                        MetricRow("Governance", memo.esg.governanceScore.roundToInt().toString())
                    }
                }

                if (memo.strengths.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionLabel(text = stringResource(R.string.memo_strengths))
                    memo.strengths.forEach {
                        Text(
                            text = "• $it",
                            modifier = Modifier.padding(top = 6.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                if (memo.riskFactors.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionLabel(text = stringResource(R.string.memo_risks))
                    memo.riskFactors.forEach { factor ->
                        AtlasCard(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = titleCase(factor.category),
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = factor.detail,
                                    modifier = Modifier.padding(top = 4.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                TextPill(text = titleCase(factor.level))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                SectionLabel(text = stringResource(R.string.memo_recommendation))
                Spacer(modifier = Modifier.height(12.dp))
                AtlasCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = titleCase(memo.recommendation.decision),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        MetricRow(
                            stringResource(R.string.memo_recommended_amount),
                            money(memo.recommendation.recommendedAmount)
                        )
                        MetricRow(
                            stringResource(R.string.memo_tenor),
                            stringResource(R.string.memo_months, memo.recommendation.tenorMonths.toString())
                        )
                        MetricRow(
                            stringResource(R.string.memo_grace),
                            stringResource(R.string.memo_months, memo.recommendation.graceMonths.toString())
                        )
                        MetricRow(stringResource(R.string.memo_rate), percent(memo.recommendation.interestRate))
                        MetricRow(
                            stringResource(R.string.memo_installment),
                            money(memo.recommendation.monthlyInstallment)
                        )
                        MetricRow(
                            stringResource(R.string.memo_total_cost),
                            money(memo.recommendation.totalCostOfFinance)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
