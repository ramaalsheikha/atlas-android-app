package com.atlas.app.presentation.auth

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.domain.model.Governorate
import com.atlas.app.presentation.common.AtlasCard
import com.atlas.app.presentation.common.AtlasDropdownField
import com.atlas.app.presentation.common.AtlasTextField
import com.atlas.app.presentation.common.AtlasWordmark
import com.atlas.app.presentation.common.PrimaryButton
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.common.StatusPill
import com.atlas.app.presentation.theme.Gold
import com.atlas.app.presentation.theme.RedSoft
import com.atlas.app.presentation.theme.emeraldTone
import com.atlas.app.presentation.theme.redTone

@Composable
fun SignupScreen(
    onRegistered: () -> Unit,
    onSignIn: () -> Unit,
    viewModel: SignupViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.successMessage != null) {
        RegistrationSuccess(
            message = state.successMessage.orEmpty(),
            onContinue = onRegistered
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(48.dp))
        AtlasWordmark(fontSize = 28.sp)
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = stringResource(R.string.signup_title), style = MaterialTheme.typography.headlineMedium)
        Text(
            text = stringResource(R.string.signup_subtitle),
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        SectionLabel(text = stringResource(R.string.signup_section_company), modifier = Modifier.padding(top = 32.dp, bottom = 16.dp))
        AtlasTextField(state.companyName, viewModel::onCompanyNameChange, stringResource(R.string.signup_company_name))
        FieldGap()
        AtlasTextField(state.crNumber, viewModel::onCrNumberChange, stringResource(R.string.signup_cr_number), keyboardType = KeyboardType.Number)
        FieldGap()
        AtlasTextField(state.businessEmail, viewModel::onBusinessEmailChange, stringResource(R.string.signup_business_email), keyboardType = KeyboardType.Email)
        FieldGap()
        AtlasTextField(state.companyPhone, viewModel::onCompanyPhoneChange, stringResource(R.string.signup_phone), keyboardType = KeyboardType.Phone)
        FieldGap()
        AtlasTextField(state.companyAddress, viewModel::onCompanyAddressChange, stringResource(R.string.signup_address))
        FieldGap()
        val governorateLabels = Governorate.entries.map { governorateLabel(it) }
        AtlasDropdownField(
            value = state.governorate?.let { governorateLabel(it) }.orEmpty(),
            options = governorateLabels,
            onSelected = { selected ->
                governorateLabels.indexOf(selected).takeIf { it >= 0 }
                    ?.let { viewModel.onGovernorateSelected(Governorate.entries[it]) }
            },
            label = stringResource(R.string.signup_governorate)
        )
        FieldGap()
        val sectorLabels = SignupViewModel.BusinessSectors.map { sectorLabel(it) }
        AtlasDropdownField(
            value = state.sector.takeIf { it.isNotBlank() }?.let { sectorLabel(it) }.orEmpty(),
            options = sectorLabels,
            onSelected = { selected ->
                sectorLabels.indexOf(selected).takeIf { it >= 0 }
                    ?.let { viewModel.onSectorSelected(SignupViewModel.BusinessSectors[it]) }
            },
            label = stringResource(R.string.signup_sector)
        )

        SectionLabel(text = stringResource(R.string.signup_section_owner), modifier = Modifier.padding(top = 32.dp, bottom = 16.dp))
        AtlasTextField(state.ownerName, viewModel::onOwnerNameChange, stringResource(R.string.signup_owner_name))
        FieldGap()
        AtlasTextField(state.ownerNationalId, viewModel::onOwnerNationalIdChange, stringResource(R.string.signup_owner_national_id), keyboardType = KeyboardType.Number)
        FieldGap()
        AtlasTextField(state.ownerPhone, viewModel::onOwnerPhoneChange, stringResource(R.string.signup_owner_phone), keyboardType = KeyboardType.Phone)
        FieldGap()
        AtlasTextField(state.ownerEmail, viewModel::onOwnerEmailChange, stringResource(R.string.signup_owner_email), keyboardType = KeyboardType.Email)

        SectionLabel(text = stringResource(R.string.signup_section_security), modifier = Modifier.padding(top = 32.dp, bottom = 16.dp))
        AtlasTextField(state.password, viewModel::onPasswordChange, stringResource(R.string.signup_password), keyboardType = KeyboardType.Password, isPassword = true)
        FieldGap()
        AtlasTextField(state.confirmPassword, viewModel::onConfirmPasswordChange, stringResource(R.string.signup_confirm_password), keyboardType = KeyboardType.Password, isPassword = true)

        SectionLabel(text = stringResource(R.string.signup_section_documents), modifier = Modifier.padding(top = 32.dp, bottom = 16.dp))
        DocumentPicker(
            title = stringResource(R.string.signup_doc_personal_id_title),
            description = stringResource(R.string.signup_doc_personal_id_desc),
            required = true,
            picked = state.personalId,
            onPicked = viewModel::onPersonalIdPicked
        )
        FieldGap()
        DocumentPicker(
            title = stringResource(R.string.signup_doc_authorization_title),
            description = stringResource(R.string.signup_doc_authorization_desc),
            required = false,
            picked = state.authorizationLetter,
            onPicked = viewModel::onAuthorizationPicked
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp)
                .clickable { viewModel.onTermsChange(!state.termsAccepted) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = state.termsAccepted,
                onCheckedChange = viewModel::onTermsChange,
                colors = CheckboxDefaults.colors(checkedColor = Gold)
            )
            Text(
                text = stringResource(R.string.signup_terms),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        (state.errorRes?.let { stringResource(it) } ?: state.error)?.let { error ->
            Text(
                text = error,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        PrimaryButton(
            text = stringResource(R.string.signup_submit),
            onClick = viewModel::submit,
            modifier = Modifier.fillMaxWidth(),
            loading = state.isSubmitting
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 40.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.signup_already_registered),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onSignIn) {
                Text(
                    text = stringResource(R.string.signup_sign_in),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
internal fun FieldGap() {
    Spacer(modifier = Modifier.height(16.dp))
}

@Composable
internal fun DocumentPicker(
    title: String,
    description: String,
    required: Boolean,
    picked: PickedDocument?,
    onPicked: (PickedDocument) -> Unit
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        onPicked(PickedDocument(uri = uri.toString(), displayName = uri.displayName(context.contentResolver)))
    }

    AtlasCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { launcher.launch("application/pdf") }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall
                )
                if (required) {
                    StatusPill(text = stringResource(R.string.common_required), contentColor = redTone(), containerColor = RedSoft)
                } else {
                    StatusPill(
                        text = stringResource(R.string.common_optional),
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
            Text(
                text = description,
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (picked != null) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = emeraldTone()
                    )
                    Text(
                        text = picked.displayName,
                        modifier = Modifier.padding(start = 8.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = emeraldTone()
                    )
                } else {
                    Text(
                        text = stringResource(R.string.signup_upload_hint),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
internal fun RegistrationSuccess(message: String, onContinue: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = emeraldTone()
        )
        Text(
            text = stringResource(R.string.signup_success_title),
            modifier = Modifier.padding(top = 24.dp),
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = message,
            modifier = Modifier.padding(top = 8.dp, bottom = 32.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        PrimaryButton(
            text = stringResource(R.string.signup_continue_sign_in),
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun governorateLabel(governorate: Governorate): String = stringResource(
    when (governorate) {
        Governorate.AMMAN -> R.string.signup_gov_amman
        Governorate.IRBID -> R.string.signup_gov_irbid
        Governorate.ZARQA -> R.string.signup_gov_zarqa
        Governorate.BALQA -> R.string.signup_gov_balqa
        Governorate.MADABA -> R.string.signup_gov_madaba
        Governorate.KARAK -> R.string.signup_gov_karak
        Governorate.TAFILAH -> R.string.signup_gov_tafilah
        Governorate.MAAN -> R.string.signup_gov_maan
        Governorate.AQABA -> R.string.signup_gov_aqaba
        Governorate.JERASH -> R.string.signup_gov_jerash
        Governorate.AJLOUN -> R.string.signup_gov_ajloun
        Governorate.MAFRAQ -> R.string.signup_gov_mafraq
    }
)

@Composable
private fun sectorLabel(sector: String): String = when (sector) {
    "Manufacturing" -> stringResource(R.string.signup_sector_manufacturing)
    "Trade & Retail" -> stringResource(R.string.signup_sector_trade)
    "Technology" -> stringResource(R.string.signup_sector_technology)
    "Agriculture" -> stringResource(R.string.signup_sector_agriculture)
    "Tourism & Hospitality" -> stringResource(R.string.signup_sector_tourism)
    "Construction" -> stringResource(R.string.signup_sector_construction)
    "Professional Services" -> stringResource(R.string.signup_sector_services)
    "Healthcare" -> stringResource(R.string.signup_sector_healthcare)
    "Education" -> stringResource(R.string.signup_sector_education)
    "Transportation & Logistics" -> stringResource(R.string.signup_sector_transport)
    "Real Estate" -> stringResource(R.string.signup_sector_real_estate)
    "Other" -> stringResource(R.string.signup_sector_other)
    else -> sector
}

private fun Uri.displayName(resolver: android.content.ContentResolver): String {
    var name = lastPathSegment?.substringAfterLast('/') ?: "document.pdf"
    resolver.query(this, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0) name = cursor.getString(index)
        }
    }
    return name
}
