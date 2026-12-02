package com.pillpal.ui.screens.expiry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pillpal.data.local.entity.MedicineRecord
import com.pillpal.data.repository.MedicineRepository
import com.pillpal.data.repository.ProfileRepository
import com.pillpal.domain.ExpiryClassifier
import com.pillpal.domain.model.ExpiryCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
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
    profileRepository: ProfileRepository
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
