package com.pillpal.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pillpal.data.local.entity.MedicineRecord
import com.pillpal.data.repository.MedicineRepository
import com.pillpal.data.repository.ProfileRepository
import com.pillpal.data.repository.ReminderRepository
import com.pillpal.data.repository.SettingsRepository
import com.pillpal.domain.ExpiryClassifier
import com.pillpal.domain.model.ExpiryCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

data class HomeTodayItem(
    val medicine: MedicineRecord,
    val profileName: String?,
    val time: LocalTime?
)

data class HomeUiState(
    val isLoading: Boolean = true,
    val expiredCount: Int = 0,
    val expiringSoonCount: Int = 0,
    val inDateCount: Int = 0,
    val todayItems: List<HomeTodayItem> = emptyList()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    medicineRepository: MedicineRepository,
    profileRepository: ProfileRepository,
    reminderRepository: ReminderRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    /** 生物识别解锁开关（Part 7，FR14）。 */
    val biometricEnabled: StateFlow<Boolean> = settingsRepository.biometricEnabled

    fun setBiometricEnabled(enabled: Boolean) = settingsRepository.setBiometricEnabled(enabled)

    val uiState: StateFlow<HomeUiState> = combine(
        medicineRepository.getMedicines(),
        profileRepository.getProfiles(),
        reminderRepository.getSchedules()
    ) { medicines, profiles, schedules ->
        val today = LocalDate.now()

        var expired = 0
        var soon = 0
        var inDate = 0
        medicines.forEach { m ->
            when (ExpiryClassifier.classify(m.expiryDate, today)) {
                ExpiryCategory.EXPIRED -> expired++
                ExpiryCategory.EXPIRING_SOON -> soon++
                ExpiryCategory.IN_DATE -> inDate++
            }
        }

        val profileNameById = profiles.associate { it.id to it.name }
        val schedulesByMedicine = schedules.filter { it.active }.groupBy { it.medicineId }
        val todayItems = medicines
            .filter { schedulesByMedicine.containsKey(it.id) }
            .map { m ->
                val earliest = schedulesByMedicine.getValue(m.id).minByOrNull { it.time }
                HomeTodayItem(m, profileNameById[m.profileId], earliest?.time)
            }
            .sortedBy { it.time }

        HomeUiState(
            isLoading = false,
            expiredCount = expired,
            expiringSoonCount = soon,
            inDateCount = inDate,
            todayItems = todayItems
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )
}
