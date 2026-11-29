package com.atlas.app.presentation.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atlas.app.R
import com.atlas.app.domain.model.Governorate
import com.atlas.app.domain.model.OrganizationAccountType
import com.atlas.app.presentation.common.AtlasDropdownField
import com.atlas.app.presentation.common.AtlasTextField
import com.atlas.app.presentation.common.AtlasWordmark
import com.atlas.app.presentation.common.PrimaryButton
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.theme.Gold

@Composable
fun OrgSignupScreen(
    onRegistered: () -> Unit,
    onSignIn: () -> Unit,
    viewModel: OrgSignupViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val type = viewModel.accountType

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
        Text(
            text = when (type) {
                OrganizationAccountType.BANK -> stringResource(R.string.org_signup_bank_title)
                OrganizationAccountType.GOVERNMENT -> stringResource(R.string.org_signup_gov_title)
                OrganizationAccountType.FUNDING_INSTITUTION -> stringResource(R.string.org_signup_funding_title)
            },
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = stringResource(R.string.org_signup_subtitle),
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        SectionLabel(
            text = stringResource(R.string.org_signup_section_organization),
            modifier = Modifier.padding(top = 32.dp, bottom = 16.dp)
        )
        AtlasTextField(
            state.organizationName,
            { value -> viewModel.update { it.copy(organizationName = value) } },
            stringResource(R.string.org_signup_organization_name)
        )
        FieldGap()

        when (type) {
            OrganizationAccountType.BANK -> {
                AtlasTextField(
                    state.license,
                    { value -> viewModel.update { it.copy(license = value) } },
                    stringResource(R.string.org_signup_license)
                )
                FieldGap()
            }
            OrganizationAccountType.GOVERNMENT -> {
                AtlasTextField(
                    state.department,
                    { value -> viewModel.update { it.copy(department = value) } },
                    stringResource(R.string.org_signup_department)
                )
                FieldGap()
                AtlasTextField(
                    state.address,
                    { value -> viewModel.update { it.copy(address = value) } },
                    stringResource(R.string.org_signup_address)
                )
                FieldGap()
                val labels = Governorate.entries.map { governorateLabel(it) }
                AtlasDropdownField(
                    value = state.governorate?.let { governorateLabel(it) }.orEmpty(),
                    options = labels,
                    onSelected = { selected ->
                        labels.indexOf(selected).takeIf { it >= 0 }?.let { index ->
                            viewModel.update { it.copy(governorate = Governorate.entries[index]) }
                        }
                    },
                    label = stringResource(R.string.org_signup_governorate)
                )
                FieldGap()
            }
            OrganizationAccountType.FUNDING_INSTITUTION -> {
                AtlasTextField(
                    state.website,
                    { value -> viewModel.update { it.copy(website = value) } },
                    stringResource(R.string.org_signup_website)
                )
                FieldGap()
                AtlasTextField(
                    state.contactName,
                    { value -> viewModel.update { it.copy(contactName = value) } },
                    stringResource(R.string.org_signup_contact_name)
                )
                FieldGap()
            }
        }

        AtlasTextField(
            state.email,
            { value -> viewModel.update { it.copy(email = value) } },
            stringResource(R.string.org_signup_email),
            keyboardType = KeyboardType.Email
        )
        if (type != OrganizationAccountType.BANK) {
            FieldGap()
            AtlasTextField(
                state.phoneNumber,
                { value -> viewModel.update { it.copy(phoneNumber = value) } },
                stringResource(R.string.org_signup_phone),
                keyboardType = KeyboardType.Phone
            )
        }

        if (type == OrganizationAccountType.GOVERNMENT) {
            SectionLabel(
                text = stringResource(R.string.org_signup_section_officer),
                modifier = Modifier.padding(top = 32.dp, bottom = 16.dp)
            )
            AtlasTextField(
                state.officerName,
                { value -> viewModel.update { it.copy(officerName = value) } },
                stringResource(R.string.org_signup_officer_name)
            )
            FieldGap()
            AtlasTextField(
                state.jobTitle,
                { value -> viewModel.update { it.copy(jobTitle = value) } },
                stringResource(R.string.org_signup_job_title)
            )
            FieldGap()
            AtlasTextField(
                state.officerNationalId,
                { value -> viewModel.update { it.copy(officerNationalId = value) } },
                stringResource(R.string.org_signup_officer_national_id),
                keyboardType = KeyboardType.Number
            )
            FieldGap()
            AtlasTextField(
                state.officerEmail,
                { value -> viewModel.update { it.copy(officerEmail = value) } },
                stringResource(R.string.org_signup_officer_email),
                keyboardType = KeyboardType.Email
            )
            FieldGap()
            AtlasTextField(
                state.mobileNumber,
                { value -> viewModel.update { it.copy(mobileNumber = value) } },
                stringResource(R.string.org_signup_mobile),
                keyboardType = KeyboardType.Phone
            )
        }

        SectionLabel(
            text = stringResource(R.string.signup_section_security),
            modifier = Modifier.padding(top = 32.dp, bottom = 16.dp)
        )
        AtlasTextField(
            state.password,
            { value -> viewModel.update { it.copy(password = value) } },
            stringResource(R.string.signup_password),
            keyboardType = KeyboardType.Password,
            isPassword = true
        )
        if (type == OrganizationAccountType.FUNDING_INSTITUTION) {
            FieldGap()
            AtlasTextField(
                state.confirmPassword,
                { value -> viewModel.update { it.copy(confirmPassword = value) } },
                stringResource(R.string.signup_confirm_password),
                keyboardType = KeyboardType.Password,
                isPassword = true
            )
        }

        if (type != OrganizationAccountType.FUNDING_INSTITUTION) {
            SectionLabel(
                text = stringResource(R.string.signup_section_documents),
                modifier = Modifier.padding(top = 32.dp, bottom = 16.dp)
            )
            DocumentPicker(
                title = stringResource(R.string.org_signup_doc_commercial_register),
                description = stringResource(R.string.org_signup_doc_commercial_register_desc),
                required = type == OrganizationAccountType.BANK,
                picked = state.commercialRegister,
                onPicked = { picked -> viewModel.update { it.copy(commercialRegister = picked) } }
            )
            if (type == OrganizationAccountType.GOVERNMENT) {
                FieldGap()
                DocumentPicker(
                    title = stringResource(R.string.org_signup_doc_employee_id),
                    description = stringResource(R.string.org_signup_doc_employee_id_desc),
                    required = true,
                    picked = state.employeeId,
                    onPicked = { picked -> viewModel.update { it.copy(employeeId = picked) } }
                )
                FieldGap()
                DocumentPicker(
                    title = stringResource(R.string.org_signup_doc_assignment),
                    description = stringResource(R.string.org_signup_doc_assignment_desc),
                    required = false,
                    picked = state.assignmentLetter,
                    onPicked = { picked -> viewModel.update { it.copy(assignmentLetter = picked) } }
                )
            }
        }

        if (type == OrganizationAccountType.FUNDING_INSTITUTION) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
                    .clickable {
                        viewModel.update { it.copy(termsAccepted = !it.termsAccepted) }
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = state.termsAccepted,
                    onCheckedChange = { checked -> viewModel.update { it.copy(termsAccepted = checked) } },
                    colors = CheckboxDefaults.colors(checkedColor = Gold)
                )
                Text(
                    text = stringResource(R.string.signup_terms),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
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
            text = stringResource(R.string.org_signup_submit),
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
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
