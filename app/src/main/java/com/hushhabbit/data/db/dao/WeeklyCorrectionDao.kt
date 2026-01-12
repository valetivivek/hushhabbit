package com.hushhabbit.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.hushhabbit.data.db.entity.GoalWeeklyCorrectionEntity

@Dao
interface WeeklyCorrectionDao {

    @Query(
        """
        SELECT * FROM goal_weekly_corrections
        WHERE goalId = :goalId AND isoYear = :isoYear AND isoWeek = :isoWeek
        LIMIT 1
        """
    )
    suspend fun getWeek(goalId: Long, isoYear: Int, isoWeek: Int): GoalWeeklyCorrectionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: GoalWeeklyCorrectionEntity): Long

    @Transaction
    suspend fun tryConsumeWeeklyCorrection(goalId: Long, isoYear: Int, isoWeek: Int): Boolean {
        val existing = getWeek(goalId, isoYear, isoWeek)
        return if (existing == null) {
            upsert(
                GoalWeeklyCorrectionEntity(
                    goalId = goalId,
                    isoYear = isoYear,
                    isoWeek = isoWeek,
                    usedCount = 1
                )
            )
            true
        } else {
            if (existing.usedCount >= 1) {
                false
            } else {
                upsert(existing.copy(usedCount = 1, updatedAtEpochMs = System.currentTimeMillis()))
                true
            }
        }
    }
}

