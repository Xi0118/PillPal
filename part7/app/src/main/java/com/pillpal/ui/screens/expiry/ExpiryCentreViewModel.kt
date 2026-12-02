package com.pillpal.ui.screens.expiry

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pillpal.data.local.entity.MedicineRecord
import com.pillpal.data.repository.MedicineRepository
import com.pillpal.data.repository.ProfileRepository
import com.pillpal.domain.ExpiryClassifier
import com.pillpal.domain.model.ExpiryCategory
import com.pillpal.export.PdfExportRow
import com.pillpal.export.PdfExporter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject

data class ExpiryListItem(
    val medicine: MedicineRecord,
    val profileName: String?,
    val category: ExpiryCategory
)

data class ExpiryCentreUiState(
    val isLoading: Boolean = true,
    val expiredCount: Int = 0,
    val expiringSoonCount: Int = 0,
    val inDateCount: Int = 0,
    val items: List<ExpiryListItem> = emptyList()
)

@HiltViewModel
class ExpiryCentreViewModel @Inject constructor(
    medicineRepository: MedicineRepository,
    profileRepository: ProfileRepository,
    private val pdfExporter: PdfExporter
) : ViewModel() {

    val uiState: StateFlow<ExpiryCentreUiState> = combine(
        medicineRepository.getMedicines(),
        profileRepository.getProfiles()
    ) { medicines, profiles ->
        val today = LocalDate.now()
        val profileNameById = profiles.associate { it.id to it.name }

        var expired = 0
        var soon = 0
        var inDate = 0

        val items = medicines.map { m ->
            val category = ExpiryClassifier.classify(m.expiryDate, today)
            when (category) {
                ExpiryCategory.EXPIRED -> expired++
                ExpiryCategory.EXPIRING_SOON -> soon++
                ExpiryCategory.IN_DATE -> inDate++
            }
            ExpiryListItem(m, profileNameById[m.profileId], category)
        }.sortedWith(
            compareBy<ExpiryListItem> { it.category.riskOrder }
                .thenBy { it.medicine.expiryDate }
                .thenBy { it.medicine.name }
        )

        ExpiryCentreUiState(
            isLoading = false,
            expiredCount = expired,
            expiringSoonCount = soon,
            inDateCount = inDate,
            items = items
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExpiryCentreUiState()
    )

    private val _exported = MutableSharedFlow<Unit>()
    val exported: SharedFlow<Unit> = _exported.asSharedFlow()

    /** 导出当前列表为 PDF 到指定 Uri（Part 7，FR13）。 */
    fun exportPdf(uri: Uri) {
        val items = uiState.value.items
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val rows = items.map {
                    PdfExportRow(
                        name = it.medicine.name,
                        member = it.profileName,
                        expiryDate = it.medicine.expiryDate.toString(),
                        status = categoryLabel(it.category)
                    )
                }
                pdfExporter.export(uri, "PillPal 药品过期清单", rows)
            }
            _exported.emit(Unit)
        }
    }

    private fun categoryLabel(category: ExpiryCategory): String = when (category) {
        ExpiryCategory.EXPIRED -> "已过期"
        ExpiryCategory.EXPIRING_SOON -> "临期"
        ExpiryCategory.IN_DATE -> "有效"
    }
}

/**
 * 风险排序权重：过期(0) < 临期(1) < 有效(2)，值越小越靠前。
 */
private val ExpiryCategory.riskOrder: Int
    get() = when (this) {
        ExpiryCategory.EXPIRED -> 0
        ExpiryCategory.EXPIRING_SOON -> 1
        ExpiryCategory.IN_DATE -> 2
    }
