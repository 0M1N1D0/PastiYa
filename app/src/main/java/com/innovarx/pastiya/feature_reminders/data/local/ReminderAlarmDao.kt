package com.innovarx.pastiya.feature_reminders.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface ReminderAlarmDao {

    @Insert
    suspend fun insert(alarm: ReminderAlarmEntity): Long

    @Update
    suspend fun update(alarm: ReminderAlarmEntity)

    @Delete
    suspend fun delete(alarm: ReminderAlarmEntity)

    @Query("SELECT * FROM reminder_alarm WHERE dose_event_id = :doseEventId")
    suspend fun getByDoseEvent(doseEventId: Long): ReminderAlarmEntity?

    @Query("UPDATE reminder_alarm SET is_active = 0, updated_at = :now WHERE dose_event_id = :doseEventId")
    suspend fun deactivateForDoseEvent(doseEventId: Long, now: Long)
}
