package com.pillpal.data.repository

import com.pillpal.data.local.dao.FamilyProfileDao
import com.pillpal.data.local.entity.FamilyProfile
import com.pillpal.data.local.relation.FamilyProfileWithMedicines
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val dao: FamilyProfileDao
) {
    fun getProfile(id: Long): Flow<FamilyProfile?> = dao.getById(id)

    fun getProfiles(): Flow<List<FamilyProfile>> = dao.getAll()

    fun getProfilesWithMedicines(): Flow<List<FamilyProfileWithMedicines>> =
        dao.getProfilesWithMedicines()

    suspend fun add(profile: FamilyProfile): Long = dao.insert(profile)

    suspend fun update(profile: FamilyProfile) = dao.update(profile)

    suspend fun delete(profile: FamilyProfile) = dao.delete(profile)
}
