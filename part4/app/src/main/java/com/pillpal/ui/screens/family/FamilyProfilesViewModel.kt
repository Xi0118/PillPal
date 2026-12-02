package com.pillpal.ui.screens.family

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pillpal.data.local.entity.FamilyProfile
import com.pillpal.data.local.relation.FamilyProfileWithMedicines
import com.pillpal.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FamilyProfilesUiState(
    val isLoading: Boolean = true,
    val profiles: List<FamilyProfileWithMedicines> = emptyList(),
    val selectedProfileId: Long? = null
)

@HiltViewModel
class FamilyProfilesViewModel @Inject constructor(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val selectedProfileId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<FamilyProfilesUiState> = combine(
        profileRepository.getProfilesWithMedicines(),
        selectedProfileId
    ) { profiles, selected ->
        // 选中的成员被删除后回退到第一个；初次加载默认选中第一个。
        val effectiveSelected = selected?.takeIf { id -> profiles.any { it.profile.id == id } }
            ?: profiles.firstOrNull()?.profile?.id

        FamilyProfilesUiState(
            isLoading = false,
            profiles = profiles,
            selectedProfileId = effectiveSelected
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FamilyProfilesUiState()
    )

    fun selectProfile(id: Long) {
        selectedProfileId.value = id
    }

    fun addProfile(name: String, relationship: String?) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val id = profileRepository.add(
                FamilyProfile(
                    name = trimmed,
                    relationship = relationship?.trim()?.ifBlank { null }
                )
            )
            selectedProfileId.value = id
        }
    }

    fun updateProfile(profile: FamilyProfile, name: String, relationship: String?) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            profileRepository.update(
                profile.copy(
                    name = trimmed,
                    relationship = relationship?.trim()?.ifBlank { null }
                )
            )
        }
    }

    fun deleteProfile(profile: FamilyProfile) {
        viewModelScope.launch {
            profileRepository.delete(profile)
        }
    }
}
