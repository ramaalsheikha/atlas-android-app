package com.atlas.app.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material3.HorizontalDivider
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
import com.atlas.app.domain.model.Company
import com.atlas.app.domain.model.EsgRating
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.ErrorContent
import com.atlas.app.presentation.common.GhostButton
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.PrimaryButton
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.StatusPill
import com.atlas.app.presentation.common.UiState
import com.atlas.app.presentation.theme.EmeraldSoft
import com.atlas.app.presentation.theme.Gold
import com.atlas.app.presentation.theme.GoldSoft
import com.atlas.app.presentation.theme.Graphite
import com.atlas.app.presentation.theme.Ink
import com.atlas.app.presentation.theme.SpaceGrotesk
import com.atlas.app.presentation.theme.emeraldTone
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    onSignedOut: () -> Unit,
    onFinancialIdentity: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val signedOut by viewModel.signedOut.collectAsStateWithLifecycle()

    LaunchedEffect(signedOut) {
        if (signedOut) onSignedOut()
    }

    when (val current = state) {
        is UiState.Loading -> LoadingContent()
        is UiState.Error -> ErrorContent(message = current.message, onRetry = viewModel::load)
        is UiState.Success -> ProfileContent(
            company = current.data,
            onSignOut = viewModel::signOut,
            onFinancialIdentity = onFinancialIdentity
        )
    }
}

@Composable
private fun ProfileContent(
    company: Company,
    onSignOut: () -> Unit,
    onFinancialIdentity: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(if (isSystemInDarkTheme()) Graphite else Ink, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = company.name.initials(),
                    color = Gold,
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
            Column(modifier = Modifier.padding(start = 16.dp)) {
                Text(
                    text = company.name.ifBlank { stringResource(R.string.dash_your_company) },
                    style = MaterialTheme.typography.titleLarge
                )
                StatusPill(
                    text = if (company.isVerified) stringResource(R.string.profile_verified) else stringResource(R.string.profile_under_review),
                    contentColor = if (company.isVerified) emeraldTone() else Gold,
                    containerColor = if (company.isVerified) EmeraldSoft else GoldSoft,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        SectionLabel(text = stringResource(R.string.profile_section_scores), modifier = Modifier.padding(top = 32.dp, bottom = 12.dp))
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(16.dp)) {
                ScoreStat(
                    label = stringResource(R.string.profile_financial),
                    value = company.financialIdentityScore?.roundToInt()?.toString() ?: "—",
                    modifier = Modifier.weight(1f)
                )
                ScoreStat(
                    label = stringResource(R.string.profile_readiness),
                    value = company.fundingReadinessScore?.let { "${it.roundToInt()}%" } ?: "—",
                    modifier = Modifier.weight(1f)
                )
                ScoreStat(
                    label = stringResource(R.string.profile_esg),
                    value = EsgRating.letter(company.esgScore) ?: "—",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        PrimaryButton(
            text = if (company.financialIdentityScore == null) stringResource(R.string.profile_build_fi) else stringResource(R.string.profile_view_fi),
            onClick = onFinancialIdentity,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            containerColor = Gold,
            contentColor = Ink
        )

        SectionLabel(text = stringResource(R.string.profile_section_company), modifier = Modifier.padding(top = 24.dp, bottom = 12.dp))
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                InfoRow(label = stringResource(R.string.profile_registration_no), value = company.registrationNumber)
                InfoDivider()
                InfoRow(label = stringResource(R.string.profile_industry), value = company.industry)
                InfoDivider()
                InfoRow(label = stringResource(R.string.profile_sector), value = company.sector)
                InfoDivider()
                InfoRow(label = stringResource(R.string.profile_governorate), value = company.governorate)
                InfoDivider()
                InfoRow(label = stringResource(R.string.profile_address), value = company.address)
                InfoDivider()
                InfoRow(label = stringResource(R.string.profile_phone), value = company.phone)
            }
        }

        SectionLabel(text = stringResource(R.string.profile_section_details), modifier = Modifier.padding(top = 24.dp, bottom = 12.dp))
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                InfoRow(label = stringResource(R.string.profile_company_type), value = company.companyType)
                InfoDivider()
                InfoRow(label = stringResource(R.string.profile_founded), value = company.foundedYear?.toString().orEmpty())
                InfoDivider()
                InfoRow(label = stringResource(R.string.profile_employees), value = company.employeeCount?.toString().orEmpty())
                InfoDivider()
                InfoRow(label = stringResource(R.string.profile_website), value = company.website)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        GhostButton(
            text = stringResource(R.string.profile_sign_out),
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun ScoreStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            modifier = Modifier.padding(top = 2.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value.ifBlank { "—" },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun InfoDivider() {
    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
}

private fun String.initials(): String =
    split(" ").filter { it.isNotBlank() }.take(2).map { it.first().uppercaseChar() }
        .joinToString("").ifBlank { "A" }
