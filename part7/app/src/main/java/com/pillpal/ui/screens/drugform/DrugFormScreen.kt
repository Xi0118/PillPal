package com.pillpal.ui.screens.drugform

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pillpal.domain.model.MedicineFormField
import com.pillpal.domain.model.RecurrenceType
import com.pillpal.ui.components.ScreenHeader
import com.pillpal.ui.theme.PillPalGreen
import com.pillpal.ui.theme.PillPalRed

@Composable
fun DrugFormScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: DrugFormViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.saved.collect { onSaved() }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScreenHeader(
                title = if (state.isEdit) "编辑药品" else "添加药品",
                onBack = onBack
            )

            state.validation.warnings[MedicineFormField.EXPIRY_DATE]?.let { warning ->
                ExpiryWarningBanner(warning)
            }

            CollapsibleCard("药品信息") {
                MedicineInfoFields(state, viewModel)
            }

            CollapsibleCard("过期与存放") {
                ExpiryStorageFields(state, viewModel)
            }

            CollapsibleCard("成员与提醒") {
                MemberReminderFields(state, viewModel)
            }

            Button(
                onClick = viewModel::save,
                enabled = state.validation.isValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PillPalGreen)
            ) {
                Text("保存药品", color = Color.White, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun CollapsibleCard(
    title: String,
    initiallyExpanded: Boolean = true,
    content: @Composable () -> Unit
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "收起" else "展开"
                )
            }
            if (expanded) {
                Box(modifier = Modifier.padding(16.dp)) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun MedicineInfoFields(state: DrugFormUiState, viewModel: DrugFormViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val nameError = state.validation.errors[MedicineFormField.NAME]
        OutlinedTextField(
            value = state.form.name,
            onValueChange = viewModel::onNameChange,
            label = { Text("药品名 *") },
            isError = nameError != null,
            supportingText = nameError?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.form.dosage ?: "",
            onValueChange = viewModel::onDosageChange,
            label = { Text("剂量（可选）") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ExpiryStorageFields(state: DrugFormUiState, viewModel: DrugFormViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val expiryError = state.validation.errors[MedicineFormField.EXPIRY_DATE]
        val expiryWarning = state.validation.warnings[MedicineFormField.EXPIRY_DATE]
        OutlinedTextField(
            value = state.form.expiryDate,
            onValueChange = viewModel::onExpiryDateChange,
            label = { Text("过期日期 (yyyy-MM-dd) *") },
            isError = expiryError != null || expiryWarning != null,
            supportingText = when {
                expiryError != null -> { { Text(expiryError) } }
                expiryWarning != null -> { { Text(expiryWarning) } }
                else -> null
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.form.storageLocation ?: "",
            onValueChange = viewModel::onStorageChange,
            label = { Text("存放位置（可选）") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.form.notes ?: "",
            onValueChange = viewModel::onNotesChange,
            label = { Text("备注（可选）") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun MemberReminderFields(state: DrugFormUiState, viewModel: DrugFormViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val profileError = state.validation.errors[MedicineFormField.PROFILE_ID]
        var menuExpanded by remember { mutableStateOf(false) }

        val selectedProfile = state.profiles.firstOrNull { it.id == state.form.profileId }

        Column {
            OutlinedButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.fillMaxWidth(),
                enabled = state.profiles.isNotEmpty()
            ) {
                Text(selectedProfile?.name ?: "选择成员 *")
            }
            if (profileError != null) {
                Text(profileError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                state.profiles.forEach { profile ->
                    DropdownMenuItem(
                        text = { Text(profile.name) },
                        onClick = {
                            viewModel.onProfileChange(profile.id)
                            menuExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = state.reminderTime,
            onValueChange = viewModel::onReminderTimeChange,
            label = { Text("提醒时间 (HH:mm，可选)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        var recurrenceExpanded by remember { mutableStateOf(false) }
        Column {
            OutlinedButton(
                onClick = { recurrenceExpanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("重复：${recurrenceLabel(state.recurrence)}")
            }
            DropdownMenu(expanded = recurrenceExpanded, onDismissRequest = { recurrenceExpanded = false }) {
                RecurrenceType.values().forEach { type ->
                    DropdownMenuItem(
                        text = { Text(recurrenceLabel(type)) },
                        onClick = {
                            viewModel.onRecurrenceChange(type)
                            recurrenceExpanded = false
                        }
                    )
                }
            }
        }
    }
}

private fun recurrenceLabel(type: RecurrenceType): String = when (type) {
    RecurrenceType.ONCE -> "一次性"
    RecurrenceType.DAILY -> "每天"
    RecurrenceType.WEEKLY -> "每周"
    RecurrenceType.MONTHLY -> "每月"
}

@Composable
private fun ExpiryWarningBanner(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(PillPalRed.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text(message, color = PillPalRed, style = MaterialTheme.typography.bodyMedium)
    }
}
