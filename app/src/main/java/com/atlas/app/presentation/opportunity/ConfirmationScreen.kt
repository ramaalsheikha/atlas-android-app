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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atlas.app.R
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.GhostButton
import com.atlas.app.presentation.common.PrimaryButton
import com.atlas.app.presentation.common.StatusPill
import com.atlas.app.presentation.theme.BlueSoft
import com.atlas.app.presentation.theme.SpaceGrotesk
import com.atlas.app.presentation.theme.blueTone
import com.atlas.app.presentation.theme.emeraldTone

@Composable
fun ConfirmationScreen(
    applicationId: String,
    opportunityTitle: String,
    onViewApplications: () -> Unit,
    onBackToMarketplace: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = emeraldTone()
        )
        Text(
            text = stringResource(R.string.market_submitted_title),
            modifier = Modifier.padding(top = 24.dp),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.market_submitted_sub),
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (opportunityTitle.isNotBlank()) {
                    DetailRow(label = stringResource(R.string.market_opportunity)) {
                        Text(
                            text = opportunityTitle,
                            style = MaterialTheme.typography.titleSmall,
                            textAlign = TextAlign.End
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                }
                DetailRow(label = stringResource(R.string.market_application_id)) {
                    Text(
                        text = applicationId,
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                DetailRow(label = stringResource(R.string.market_status)) {
                    StatusPill(
                        text = stringResource(R.string.apps_status_submitted),
                        contentColor = blueTone(),
                        containerColor = BlueSoft
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        PrimaryButton(
            text = stringResource(R.string.market_view_applications),
            onClick = onViewApplications,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        GhostButton(
            text = stringResource(R.string.market_back_to_marketplace),
            onClick = onBackToMarketplace,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun DetailRow(label: String, content: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        content()
    }
}
