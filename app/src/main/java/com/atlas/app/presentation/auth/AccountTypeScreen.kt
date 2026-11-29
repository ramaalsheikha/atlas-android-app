package com.atlas.app.presentation.auth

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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atlas.app.R
import com.atlas.app.presentation.common.AtlasWordmark
import com.atlas.app.presentation.portal.ListRowCard

@Composable
fun AccountTypeScreen(
    onCompany: () -> Unit,
    onGovernment: () -> Unit,
    onFundingInstitution: () -> Unit,
    onBank: () -> Unit,
    onSignIn: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(48.dp))
        AtlasWordmark(fontSize = 28.sp)
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.account_type_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = stringResource(R.string.account_type_subtitle),
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(28.dp))
        ListRowCard(
            title = stringResource(R.string.account_type_company),
            subtitle = stringResource(R.string.account_type_company_desc),
            onClick = onCompany,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        ListRowCard(
            title = stringResource(R.string.account_type_government),
            subtitle = stringResource(R.string.account_type_government_desc),
            onClick = onGovernment,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        ListRowCard(
            title = stringResource(R.string.account_type_funding),
            subtitle = stringResource(R.string.account_type_funding_desc),
            onClick = onFundingInstitution,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        ListRowCard(
            title = stringResource(R.string.account_type_bank),
            subtitle = stringResource(R.string.account_type_bank_desc),
            onClick = onBank
        )

        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = onSignIn, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.signup_sign_in))
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}
