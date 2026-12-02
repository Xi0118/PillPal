package com.pillpal.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pillpal.ui.components.EmptyState
import com.pillpal.ui.components.MemberAvatar
import com.pillpal.ui.theme.PillPalAmber
import com.pillpal.ui.theme.PillPalGreen
import com.pillpal.ui.theme.PillPalRed
import java.time.format.DateTimeFormatter

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun HomeScreen(
    onNavigateToScan: () -> Unit,
    onNavigateToDrugForm: () -> Unit,
    onNavigateToExpiry: () -> Unit,
    onNavigateToFamily: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val biometricEnabled by viewModel.biometricEnabled.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToDrugForm) {
                Icon(Icons.Filled.Add, contentDescription = "添加药品")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("PillPal", style = MaterialTheme.typography.headlineMedium)
            }

            item {
                RiskSummaryBar(
                    expired = state.expiredCount,
                    expiringSoon = state.expiringSoonCount,
                    inDate = state.inDateCount
                )
            }

            item {
                ShortcutTiles(
                    onScan = onNavigateToScan,
                    onExpiry = onNavigateToExpiry,
                    onFamily = onNavigateToFamily
                )
            }

            item {
                BiometricToggleCard(
                    enabled = biometricEnabled,
                    onToggle = viewModel::setBiometricEnabled
                )
            }

            item {
                Text("今日用药", style = MaterialTheme.typography.titleMedium)
            }

            if (state.todayItems.isEmpty()) {
                item { EmptyState(message = "暂无今日用药计划") }
            } else {
                items(state.todayItems, key = { it.medicine.id }) { item ->
                    TodayMedicineRow(item)
                }
            }
        }
    }
}

@Composable
private fun BiometricToggleCard(enabled: Boolean, onToggle: (Boolean) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text("生物识别解锁", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "启动时用指纹 / 面容验证身份",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.semantics { contentDescription = "生物识别解锁开关" }
            )
        }
    }
}

@Composable
private fun RiskSummaryBar(expired: Int, expiringSoon: Int, inDate: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        RiskSegment("过期", expired, PillPalRed, Modifier.weight(1f))
        RiskSegment("临期", expiringSoon, PillPalAmber, Modifier.weight(1f))
        RiskSegment("有效", inDate, PillPalGreen, Modifier.weight(1f))
    }
}

@Composable
private fun RiskSegment(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$count", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Text(label, style = MaterialTheme.typography.bodySmall, color = Color.White)
        }
    }
}

@Composable
private fun ShortcutTiles(
    onScan: () -> Unit,
    onExpiry: () -> Unit,
    onFamily: () -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ShortcutTile("扫描", Icons.Filled.QrCodeScanner, onScan, Modifier.weight(1f))
        ShortcutTile("过期中心", Icons.Filled.Warning, onExpiry, Modifier.weight(1f))
        ShortcutTile("家庭档案", Icons.Filled.FamilyRestroom, onFamily, Modifier.weight(1f))
    }
}

@Composable
private fun ShortcutTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.clickable(onClick = onClick)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun TodayMedicineRow(item: HomeTodayItem) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MemberAvatar(name = item.profileName ?: item.medicine.name)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(item.medicine.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                if (item.profileName != null) {
                    Text(item.profileName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(
                item.time?.format(timeFormatter) ?: "--:--",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
