package com.hushhabbit.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hushhabbit.data.db.entity.GoalTemplateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TemplateDao {
    @Query("SELECT * FROM goal_templates ORDER BY name")
    fun observeAll(): Flow<List<GoalTemplateEntity>>

    @Query("SELECT * FROM goal_templates WHERE id = :id")
    suspend fun getById(id: Long): GoalTemplateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(template: GoalTemplateEntity): Long

    @Query("DELETE FROM goal_templates WHERE id = :id")
    suspend fun delete(id: Long)
}
