package com.innovarx.pastiya.feature_medications.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface ScheduleDao {

    @Insert
    suspend fun insert(schedule: ScheduleEntity): Long

    @Update
    suspend fun update(schedule: ScheduleEntity)

    @Delete
    suspend fun delete(schedule: ScheduleEntity)

    @Query("SELECT * FROM schedule WHERE medication_id = :medicationId")
    suspend fun getByMedication(medicationId: Long): ScheduleEntity?

    @Insert
    suspend fun insertTimes(times: List<ScheduleTimeEntity>)

    @Query("DELETE FROM schedule_time WHERE schedule_id = :scheduleId")
    suspend fun deleteTimes(scheduleId: Long)

    @Insert
    suspend fun insertDaysOfWeek(days: List<ScheduleDayOfWeekEntity>)

    @Query("DELETE FROM schedule_day_of_week WHERE schedule_id = :scheduleId")
    suspend fun deleteDaysOfWeek(scheduleId: Long)
}
