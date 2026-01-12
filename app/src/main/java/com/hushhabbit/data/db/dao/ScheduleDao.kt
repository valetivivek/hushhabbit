package com.hushhabbit.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.hushhabbit.data.db.entity.GoalScheduleEntity
import com.hushhabbit.data.db.entity.GoalScheduleTimeEntity

@Dao
interface ScheduleDao {

    @Query("SELECT * FROM goal_schedules WHERE goalId = :goalId LIMIT 1")
    suspend fun getScheduleForGoal(goalId: Long): GoalScheduleEntity?

    @Query("SELECT * FROM goal_schedule_times WHERE scheduleId = :scheduleId ORDER BY orderIndex ASC")
    suspend fun getTimesForSchedule(scheduleId: Long): List<GoalScheduleTimeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedule(schedule: GoalScheduleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTimes(times: List<GoalScheduleTimeEntity>)

    @Query("DELETE FROM goal_schedule_times WHERE scheduleId = :scheduleId")
    suspend fun deleteTimesForSchedule(scheduleId: Long)

    @Transaction
    suspend fun replaceScheduleTimes(scheduleId: Long, times: List<GoalScheduleTimeEntity>) {
        deleteTimesForSchedule(scheduleId)
        upsertTimes(times)
    }

    @Query("DELETE FROM goal_schedules WHERE goalId = :goalId")
    suspend fun deleteScheduleForGoal(goalId: Long)
}
