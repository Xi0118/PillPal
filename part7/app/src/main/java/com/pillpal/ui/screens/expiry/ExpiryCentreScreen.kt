package com.pillpal.ui.screens.expiry

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pillpal.domain.model.ExpiryCategory
import com.pillpal.ui.components.EmptyState
import com.pillpal.ui.components.ScreenHeader
import com.pillpal.ui.theme.PillPalAmber
import com.pillpal.ui.theme.PillPalGreen
import com.pillpal.ui.theme.PillPalRed
import java.time.format.DateTimeFormatter

private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

@Composable
fun ExpiryCentreScreen(
    onBack: () -> Unit,
    onMedicineClick: (Long) -> Unit,
    viewModel: ExpiryCentreViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        uri?.let { viewModel.exportPdf(it) }
    }

    LaunchedEffect(Unit) {
        viewModel.exported.collect { snackbarHostState.showSnackbar("PDF 已导出") }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { exportLauncher.launch("pillpal_expiry.pdf") }) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = "导出 PDF")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            ScreenHeader(title = "过期中心", onBack = onBack)

            Spacer(Modifier.height(8.dp))

            RiskSummaryRow(
                expired = state.expiredCount,
                expiringSoon = state.expiringSoonCount,
                inDate = state.inDateCount
            )

            Spacer(Modifier.height(16.dp))

            if (state.items.isEmpty()) {
                EmptyState(message = "暂无药品记录")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.items, key = { it.medicine.id }) { item ->
                        ExpiryRow(item, onClick = { onMedicineClick(item.medicine.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun RiskSummaryRow(expired: Int, expiringSoon: Int, inDate: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SummarySegment("已过期", expired, PillPalRed, Modifier.weight(1f))
        SummarySegment("临期", expiringSoon, PillPalAmber, Modifier.weight(1f))
        SummarySegment("有效", inDate, PillPalGreen, Modifier.weight(1f))
    }
}

@Composable
private fun SummarySegment(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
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
private fun ExpiryRow(item: ExpiryListItem, onClick: () -> Unit) {
    val (label, color) = when (item.category) {
        ExpiryCategory.EXPIRED -> "已过期" to PillPalRed
        ExpiryCategory.EXPIRING_SOON -> "临期" to PillPalAmber
        ExpiryCategory.IN_DATE -> "有效" to PillPalGreen
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    item.medicine.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                if (item.profileName != null) {
                    Text(
                        item.profileName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    item.medicine.expiryDate.format(dateFormatter),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(label, style = MaterialTheme.typography.bodySmall, color = color)
            }
        }
    }
}
