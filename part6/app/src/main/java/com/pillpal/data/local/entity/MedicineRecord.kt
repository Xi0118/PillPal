package com.pillpal.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * 药品记录。
 * 关系：多份药品属于一个成员（profileId -> FamilyProfile.id）。
 */
@Entity(
    tableName = "medicine_records",
    foreignKeys = [
        ForeignKey(
            entity = FamilyProfile::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("profileId")]
)
data class MedicineRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val profileId: Long,
    val name: String,
    val dosage: String? = null,
    val expiryDate: LocalDate,
    val storageLocation: String? = null,
    val notes: String? = null
)
