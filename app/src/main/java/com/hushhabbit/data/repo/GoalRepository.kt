package com.hushhabbit.data.repo

import androidx.room.withTransaction
import com.hushhabbit.core.presentation.DayStatus
import com.hushhabbit.data.db.AppDatabase
import com.hushhabbit.data.db.dao.GoalDao
import com.hushhabbit.data.db.dao.ScheduleDao
import com.hushhabbit.data.db.entity.GoalDayStatusEntity
import com.hushhabbit.data.db.entity.GoalEntity
import java.time.LocalDate
import com.hushhabbit.data.db.entity.GoalScheduleEntity
import com.hushhabbit.data.db.entity.GoalScheduleTimeEntity
import com.hushhabbit.data.db.entity.GoalWithRelations
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

data class ScheduleTime(
    val hour: Int,
    val minute: Int
)

interface GoalRepository {
    fun observeActiveGoals(): Flow<List<GoalEntity>>

    fun observeActiveGoalsWithRelations(): Flow<List<GoalWithRelations>>

    fun observeGoalWithRelations(goalId: Long): Flow<GoalWithRelations?>

    suspend fun getGoal(goalId: Long): GoalEntity?

    suspend fun setDayStatus(goalId: Long, date: LocalDate, status: DayStatus)

    suspend fun upsertGoalWithSchedule(
        goal: GoalEntity,
        daysOfWeekMask: Int,
        times: List<ScheduleTime>
    ): Long

    suspend fun setNotificationsEnabled(goalId: Long, enabled: Boolean)

    suspend fun archiveGoal(goalId: Long)

    suspend fun deleteGoal(goalId: Long)
}

@Singleton
class DefaultGoalRepository @Inject constructor(
    private val db: AppDatabase,
    private val goalDao: GoalDao,
    private val scheduleDao: ScheduleDao
) : GoalRepository {

    override fun observeActiveGoals(): Flow<List<GoalEntity>> = goalDao.observeActiveGoals()

    override fun observeActiveGoalsWithRelations(): Flow<List<GoalWithRelations>> = goalDao.observeActiveGoalsWithRelations()

    override fun observeGoalWithRelations(goalId: Long): Flow<GoalWithRelations?> = goalDao.observeGoalWithRelations(goalId)

    override suspend fun getGoal(goalId: Long): GoalEntity? = goalDao.getGoal(goalId)

    override suspend fun setDayStatus(goalId: Long, date: LocalDate, status: DayStatus) {
        val s = when (status) {
            DayStatus.COMPLETED -> 1
            DayStatus.SKIPPED -> 2
            else -> 0 // Pending
        }
        val entity = GoalDayStatusEntity(
            goalId = goalId,
            dateEpochDay = date.toEpochDay(),
            status = s,
            source = 1 // In-app
        )
        goalDao.upsertStatus(entity)
    }

    override suspend fun upsertGoalWithSchedule(
        goal: GoalEntity,
        daysOfWeekMask: Int,
        times: List<ScheduleTime>
    ): Long {
        require(goal.name.isNotBlank()) { "Goal name cannot be blank" }
        require(times.isNotEmpty()) { "At least one reminder time is required" }
        require(times.size <= 5) { "At most 5 reminder times are allowed" }
        times.forEach {
            require(it.hour in 0..23) { "Invalid hour: ${it.hour}" }
            require(it.minute in 0..59) { "Invalid minute: ${it.minute}" }
        }

        return db.withTransaction {
            val now = System.currentTimeMillis()

            val goalId = goalDao.upsert(
                goal.copy(
                    updatedAtEpochMs = now,
                    createdAtEpochMs = if (goal.id == 0L) now else goal.createdAtEpochMs
                )
            )

            val existingSchedule = scheduleDao.getScheduleForGoal(goalId)
            val scheduleId = if (existingSchedule == null) {
                scheduleDao.upsertSchedule(
                    GoalScheduleEntity(
                        goalId = goalId,
                        daysOfWeekMask = daysOfWeekMask
                    )
                )
            } else {
                scheduleDao.upsertSchedule(
                    existingSchedule.copy(daysOfWeekMask = daysOfWeekMask)
                )
            }

            val timeEntities = times
                .distinctBy { it.hour to it.minute }
                .sortedWith(compareBy({ it.hour }, { it.minute }))
                .mapIndexed { index, t ->
                    GoalScheduleTimeEntity(
                        scheduleId = scheduleId,
                        hour = t.hour,
                        minute = t.minute,
                        orderIndex = index
                    )
                }

            scheduleDao.replaceScheduleTimes(scheduleId, timeEntities)

            goalId
        }
    }

    override suspend fun setNotificationsEnabled(goalId: Long, enabled: Boolean) {
        val goal = goalDao.getGoal(goalId) ?: return
        goalDao.update(
            goal.copy(
                notificationsEnabled = enabled,
                updatedAtEpochMs = System.currentTimeMillis()
            )
        )
    }

    override suspend fun archiveGoal(goalId: Long) {
        goalDao.archive(goalId)
    }

    override suspend fun deleteGoal(goalId: Long) {
        db.withTransaction {
            scheduleDao.deleteScheduleForGoal(goalId)
            goalDao.delete(goalId)
        }
    }
}
