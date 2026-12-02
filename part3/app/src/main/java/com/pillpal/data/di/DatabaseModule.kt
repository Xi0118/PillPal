package com.pillpal.data.di

import android.content.Context
import androidx.room.Room
import com.pillpal.data.local.PillPalDatabase
import com.pillpal.data.local.dao.FamilyProfileDao
import com.pillpal.data.local.dao.MedicineRecordDao
import com.pillpal.data.local.dao.ReminderOccurrenceDao
import com.pillpal.data.local.dao.ReminderResponseDao
import com.pillpal.data.local.dao.ReminderScheduleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PillPalDatabase =
        Room.databaseBuilder(context, PillPalDatabase::class.java, "pillpal.db")
            .build()

    @Provides
    fun provideFamilyProfileDao(db: PillPalDatabase): FamilyProfileDao = db.familyProfileDao()

    @Provides
    fun provideMedicineRecordDao(db: PillPalDatabase): MedicineRecordDao = db.medicineRecordDao()

    @Provides
    fun provideReminderScheduleDao(db: PillPalDatabase): ReminderScheduleDao =
        db.reminderScheduleDao()

    @Provides
    fun provideReminderOccurrenceDao(db: PillPalDatabase): ReminderOccurrenceDao =
        db.reminderOccurrenceDao()

    @Provides
    fun provideReminderResponseDao(db: PillPalDatabase): ReminderResponseDao =
        db.reminderResponseDao()
}
