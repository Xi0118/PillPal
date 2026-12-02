package com.pillpal.data.local

import androidx.room.TypeConverter
import com.pillpal.domain.model.OccurrenceStatus
import com.pillpal.domain.model.RecurrenceType
import com.pillpal.domain.model.ResponseAction
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/**
 * Room 类型转换器：把 java.time 类型与枚举映射成 Room 能存储的基元类型。
 */
class Converters {

    // ---- LocalDate <-> String (ISO-8601) ----
    @TypeConverter
    fun localDateToString(value: LocalDate): String = value.toString()

    @TypeConverter
    fun stringToLocalDate(value: String): LocalDate = LocalDate.parse(value)

    // ---- LocalTime <-> String (ISO-8601) ----
    @TypeConverter
    fun localTimeToString(value: LocalTime): String = value.toString()

    @TypeConverter
    fun stringToLocalTime(value: String): LocalTime = LocalTime.parse(value)

    // ---- Instant <-> Long (epoch millis) ----
    @TypeConverter
    fun instantToLong(value: Instant): Long = value.toEpochMilli()

    @TypeConverter
    fun longToInstant(value: Long): Instant = Instant.ofEpochMilli(value)

    // ---- enums <-> String ----
    @TypeConverter
    fun recurrenceTypeToString(value: RecurrenceType): String = value.name

    @TypeConverter
    fun stringToRecurrenceType(value: String): RecurrenceType = RecurrenceType.valueOf(value)

    @TypeConverter
    fun occurrenceStatusToString(value: OccurrenceStatus): String = value.name

    @TypeConverter
    fun stringToOccurrenceStatus(value: String): OccurrenceStatus = OccurrenceStatus.valueOf(value)

    @TypeConverter
    fun responseActionToString(value: ResponseAction): String = value.name

    @TypeConverter
    fun stringToResponseAction(value: String): ResponseAction = ResponseAction.valueOf(value)
}
