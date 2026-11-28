package com.innovarx.pastiya.feature_medications.data.local.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.innovarx.pastiya.feature_medications.data.local.ScheduleDayOfWeekEntity
import com.innovarx.pastiya.feature_medications.data.local.ScheduleEntity
import com.innovarx.pastiya.feature_medications.data.local.ScheduleTimeEntity

data class ScheduleWithTimesAndDays(
    @Embedded
    val schedule: ScheduleEntity,
    @Relation(parentColumn = "id", entityColumn = "schedule_id")
    val times: List<ScheduleTimeEntity>,
    @Relation(parentColumn = "id", entityColumn = "schedule_id")
    val daysOfWeek: List<ScheduleDayOfWeekEntity>,
)
