package com.pillpal.ui.screens.drugform

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pillpal.data.local.entity.FamilyProfile
import com.pillpal.data.local.entity.MedicineRecord
import com.pillpal.data.local.entity.ReminderSchedule
import com.pillpal.data.repository.MedicineRepository
import com.pillpal.data.repository.ProfileRepository
import com.pillpal.data.repository.ReminderRepository
import com.pillpal.domain.MedicineFormValidator
import com.pillpal.domain.model.MedicineFormInput
import com.pillpal.domain.model.MedicineFormValidation
import com.pillpal.domain.model.RecurrenceType
import com.pillpal.worker.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

data class DrugFormUiState(
    val isLoading: Boolean = true,
    val isEdit: Boolean = false,
    val form: MedicineFormInput = MedicineFormInput(),
    val profiles: List<FamilyProfile> = emptyList(),
    val validation: MedicineFormValidation = MedicineFormValidation(),
    val reminderTime: String = "",
    val recurrence: RecurrenceType = RecurrenceType.ONCE
)

@HiltViewModel
class DrugFormViewModel @Inject constructor(
    private val medicineRepository: MedicineRepository,
    private val profileRepository: ProfileRepository,
    private val reminderRepository: ReminderRepository,
    private val reminderScheduler: ReminderScheduler,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val medicineId: Long? =
        savedStateHandle.get<Long>("medicineId")?.takeIf { it != -1L }

    // 扫描回填（Part 5）：从导航参数读取已识别字段
    private val prefillName = savedStateHandle.get<String>("name")?.takeIf { it.isNotBlank() }
    private val prefillExpiryDate = savedStateHandle.get<String>("expiryDate")?.takeIf { it.isNotBlank() }
    private val prefillDosage = savedStateHandle.get<String>("dosage")?.takeIf { it.isNotBlank() }

    private val _form = MutableStateFlow(MedicineFormInput())
    val form: StateFlow<MedicineFormInput> = _form.asStateFlow()

    private val _reminderTime = MutableStateFlow("")

    private val _recurrence = MutableStateFlow(RecurrenceType.ONCE)

    val profiles: StateFlow<List<FamilyProfile>> = profileRepository.getProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val uiState: StateFlow<DrugFormUiState> =
        combine(_form, _reminderTime, _recurrence, profiles) { form, reminderTime, recurrence, profiles ->
            val validation = MedicineFormValidator.validate(form, profiles.map { it.id }.toSet())
            DrugFormUiState(
                isLoading = false,
                isEdit = medicineId != null,
                form = form,
                profiles = profiles,
                validation = validation,
                reminderTime = reminderTime,
                recurrence = recurrence
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DrugFormUiState())

    private val _saved = MutableSharedFlow<Unit>()
    val saved: SharedFlow<Unit> = _saved

    init {
        if (medicineId != null) {
            viewModelScope.launch {
                val medicine = medicineRepository.getMedicine(medicineId).first()
                medicine?.let { m ->
                    _form.update {
                        MedicineFormInput(
                            name = m.name,
                            expiryDate = m.expiryDate.toString(),
                            profileId = m.profileId,
                            dosage = m.dosage,
                            storageLocation = m.storageLocation,
                            notes = m.notes
                        )
                    }
                }
            }
        } else if (prefillName != null || prefillExpiryDate != null || prefillDosage != null) {
            _form.update {
                it.copy(
                    name = prefillName ?: it.name,
                    expiryDate = prefillExpiryDate ?: it.expiryDate,
                    dosage = prefillDosage
                )
            }
        }
    }

    fun onNameChange(v: String) = _form.update { it.copy(name = v) }
    fun onDosageChange(v: String) = _form.update { it.copy(dosage = v.ifBlank { null }) }
    fun onExpiryDateChange(v: String) = _form.update { it.copy(expiryDate = v) }
    fun onStorageChange(v: String) = _form.update { it.copy(storageLocation = v.ifBlank { null }) }
    fun onNotesChange(v: String) = _form.update { it.copy(notes = v.ifBlank { null }) }
    fun onProfileChange(id: Long?) = _form.update { it.copy(profileId = id) }
    fun onReminderTimeChange(v: String) {
        _reminderTime.value = v
    }

    fun onRecurrenceChange(recurrence: RecurrenceType) {
        _recurrence.value = recurrence
    }

    fun save() {
        val form = _form.value
        val validation = MedicineFormValidator.validate(form, profiles.value.map { it.id }.toSet())
        if (!validation.isValid) return

        viewModelScope.launch {
            val medicine = MedicineRecord(
                id = medicineId ?: 0,
                profileId = form.profileId!!,
                name = form.name.trim(),
                dosage = form.dosage,
                expiryDate = LocalDate.parse(form.expiryDate),
                storageLocation = form.storageLocation,
                notes = form.notes
            )
            val savedId = if (medicineId == null) {
                medicineRepository.add(medicine)
            } else {
                medicineRepository.update(medicine)
                medicineId
            }

            val time = _reminderTime.value.trim()
            if (time.isNotBlank()) {
                runCatching { LocalTime.parse(time) }.getOrNull()?.let { parsed ->
                    val recurrence = _recurrence.value
                    val scheduleId = reminderRepository.addSchedule(
                        ReminderSchedule(
                            medicineId = savedId,
                            time = parsed,
                            recurrence = recurrence
                        )
                    )
                    // Part 6：保存后立即排期提醒通知
                    reminderScheduler.scheduleNext(
                        ReminderSchedule(
                            id = scheduleId,
                            medicineId = savedId,
                            time = parsed,
                            recurrence = recurrence
                        )
                    )
                }
            }

            _saved.emit(Unit)
        }
    }
}
