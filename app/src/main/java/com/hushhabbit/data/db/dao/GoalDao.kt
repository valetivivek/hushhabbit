package com.hushhabbit.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hushhabbit.data.db.entity.GoalDayStatusEntity
import com.hushhabbit.data.db.entity.GoalEntity
import com.hushhabbit.data.db.entity.GoalWithRelations
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {

    @Query("SELECT * FROM goals WHERE isArchived = 0 ORDER BY createdAtEpochMs DESC")
    fun observeActiveGoals(): Flow<List<GoalEntity>>

    @Transaction
    @Query("SELECT * FROM goals WHERE isArchived = 0 ORDER BY createdAtEpochMs DESC")
    fun observeActiveGoalsWithRelations(): Flow<List<GoalWithRelations>>

    @Transaction
    @Query("SELECT * FROM goals WHERE id = :goalId LIMIT 1")
    fun observeGoalWithRelations(goalId: Long): Flow<GoalWithRelations?>

    @Query("SELECT * FROM goals WHERE id = :goalId LIMIT 1")
    suspend fun getGoal(goalId: Long): GoalEntity?

    @Query("SELECT * FROM goals WHERE id = :goalId LIMIT 1")
    fun observeGoal(goalId: Long): Flow<GoalEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(goal: GoalEntity): Long

    @Update
    suspend fun update(goal: GoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStatus(status: GoalDayStatusEntity)

    @Query("UPDATE goals SET isArchived = 1, updatedAtEpochMs = :updatedAt WHERE id = :goalId")
    suspend fun archive(goalId: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM goals WHERE id = :goalId")
    suspend fun delete(goalId: Long)
}
