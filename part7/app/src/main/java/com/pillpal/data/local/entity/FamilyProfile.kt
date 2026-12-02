package com.pillpal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 家庭档案（成员）。
 * 关系：一个成员拥有多份药品记录（1 - N）。
 */
@Entity(tableName = "family_profiles")
data class FamilyProfile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val relationship: String? = null
)
