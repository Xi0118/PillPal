package com.pillpal.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.pillpal.data.local.entity.FamilyProfile
import com.pillpal.data.local.entity.MedicineRecord

/**
 * 成员及其名下全部药品（1 - N）。
 */
data class FamilyProfileWithMedicines(
    @Embedded val profile: FamilyProfile,
    @Relation(
        parentColumn = "id",
        entityColumn = "profileId"
    )
    val medicines: List<MedicineRecord>
)
