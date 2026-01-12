package com.hushhabbit.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hushhabbit.data.db.entity.GoalDayStatusEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DayStatusDao {

    @Query(
        """
        SELECT * FROM goal_day_status
        WHERE goalId = :goalId AND dateEpochDay BETWEEN :startEpochDay AND :endEpochDay
        ORDER BY dateEpochDay ASC
        """
    )
    fun observeRange(
        goalId: Long,
        startEpochDay: Long,
        endEpochDay: Long
    ): Flow<List<GoalDayStatusEntity>>

    @Query("SELECT * FROM goal_day_status WHERE goalId = :goalId AND dateEpochDay = :dateEpochDay LIMIT 1")
    suspend fun getForDate(goalId: Long, dateEpochDay: Long): GoalDayStatusEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: GoalDayStatusEntity): Long

    @Query(
        """
        SELECT * FROM goal_day_status
        WHERE dateEpochDay = :dateEpochDay AND status = :pendingStatus
        """
    )
    suspend fun getPendingForDate(dateEpochDay: Long, pendingStatus: Int = 0): List<GoalDayStatusEntity>

    @Query(
        """
        DELETE FROM goal_day_status
        WHERE goalId = :goalId
        """
    )
    suspend fun deleteAllForGoal(goalId: Long)
}
