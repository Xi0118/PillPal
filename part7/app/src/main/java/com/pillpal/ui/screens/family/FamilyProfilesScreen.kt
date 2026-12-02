package com.pillpal.ui.screens.family

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pillpal.data.local.entity.FamilyProfile
import com.pillpal.data.local.relation.FamilyProfileWithMedicines
import com.pillpal.domain.ExpiryClassifier
import com.pillpal.domain.model.ExpiryCategory
import com.pillpal.ui.components.EmptyState
import com.pillpal.ui.components.MemberAvatar
import com.pillpal.ui.components.ScreenHeader
import com.pillpal.ui.theme.PillPalAmber
import com.pillpal.ui.theme.PillPalGreen
import com.pillpal.ui.theme.PillPalRed
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

@Composable
fun FamilyProfilesScreen(
    onBack: () -> Unit,
    viewModel: FamilyProfilesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<FamilyProfile?>(null) }
    var profileToDelete by remember { mutableStateOf<FamilyProfile?>(null) }

    Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            ScreenHeader(title = "家庭档案", onBack = onBack)

            Spacer(Modifier.height(8.dp))

            if (state.profiles.isEmpty()) {
                EmptyState(message = "暂无成员，点击下方按钮添加")
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.profiles, key = { it.profile.id }) { entry ->
                        ProfileCard(
                            profile = entry.profile,
                            medicineCount = entry.medicines.size,
                            selected = entry.profile.id == state.selectedProfileId,
                            onClick = { viewModel.selectProfile(entry.profile.id) }
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                val selected = state.profiles.firstOrNull {
                    it.profile.id == state.selectedProfileId
                }
                if (selected != null) {
                    SelectedProfileDetail(
                        entry = selected,
                        onEdit = { editingProfile = selected.profile },
                        onDelete = { profileToDelete = selected.profile },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            OutlinedButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("添加成员")
            }
        }
    }

    if (showAddDialog) {
        ProfileEditDialog(
            title = "添加成员",
            initial = null,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, relationship ->
                viewModel.addProfile(name, relationship)
                showAddDialog = false
            }
        )
    }

    editingProfile?.let { profile ->
        ProfileEditDialog(
            title = "编辑成员",
            initial = profile,
            onDismiss = { editingProfile = null },
            onConfirm = { name, relationship ->
                viewModel.updateProfile(profile, name, relationship)
                editingProfile = null
            }
        )
    }

    profileToDelete?.let { profile ->
        AlertDialog(
            onDismissRequest = { profileToDelete = null },
            title = { Text("删除成员") },
            text = { Text("删除「${profile.name}」将同时删除其名下所有药品，确定？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteProfile(profile)
                        profileToDelete = null
                    }
                ) {
                    Text("删除", color = PillPalRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { profileToDelete = null }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun ProfileCard(
    profile: FamilyProfile,
    medicineCount: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val borderWidth = if (selected) 2.dp else 1.dp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(96.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(borderWidth, borderColor, RoundedCornerShape(12.dp))
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .padding(12.dp)
    ) {
        Box {
            MemberAvatar(name = profile.name, modifier = Modifier.size(48.dp))
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = "已选中",
                        tint = Color.White,
                        modifier = Modifier.padding(2.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            profile.name,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            "$medicineCount 种药品",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SelectedProfileDetail(
    entry: FamilyProfileWithMedicines,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        entry.profile.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    entry.profile.relationship?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TextButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "编辑", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("编辑")
                }
                TextButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "删除", modifier = Modifier.size(18.dp), tint = PillPalRed)
                    Spacer(Modifier.width(4.dp))
                    Text("删除", color = PillPalRed)
                }
            }

            if (entry.medicines.isEmpty()) {
                EmptyState(message = "该成员暂无药品")
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(entry.medicines, key = { it.id }) { medicine ->
                        MedicineRow(medicine)
                    }
                }
            }
        }
    }
}

@Composable
private fun MedicineRow(medicine: com.pillpal.data.local.entity.MedicineRecord) {
    val category = ExpiryClassifier.classify(medicine.expiryDate, LocalDate.now())
    val (label, color) = when (category) {
        ExpiryCategory.EXPIRED -> "已过期" to PillPalRed
        ExpiryCategory.EXPIRING_SOON -> "临期" to PillPalAmber
        ExpiryCategory.IN_DATE -> "有效" to PillPalGreen
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            medicine.name,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            medicine.expiryDate.format(dateFormatter),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = color)
    }
}

@Composable
private fun ProfileEditDialog(
    title: String,
    initial: FamilyProfile?,
    onDismiss: () -> Unit,
    onConfirm: (name: String, relationship: String?) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var relationship by remember { mutableStateOf(initial?.relationship ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("成员名 *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = relationship,
                    onValueChange = { relationship = it },
                    label = { Text("关系（可选，如：父亲 / 母亲）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, relationship) },
                enabled = name.isNotBlank()
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
