package com.hushhabbit.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.hushhabbit.data.db.dao.CategoryDao
import com.hushhabbit.data.db.dao.DayStatusDao
import com.hushhabbit.data.db.dao.GoalDao
import com.hushhabbit.data.db.dao.ScheduleDao
import com.hushhabbit.data.db.dao.TemplateDao
import com.hushhabbit.data.db.dao.WeeklyCorrectionDao
import com.hushhabbit.data.db.entity.CategoryEntity
import com.hushhabbit.data.db.entity.GoalDayStatusEntity
import com.hushhabbit.data.db.entity.GoalEntity
import com.hushhabbit.data.db.entity.GoalScheduleEntity
import com.hushhabbit.data.db.entity.GoalScheduleTimeEntity
import com.hushhabbit.data.db.entity.GoalTemplateEntity
import com.hushhabbit.data.db.entity.GoalWeeklyCorrectionEntity

@Database(
    entities = [
        GoalEntity::class,
        GoalScheduleEntity::class,
        GoalScheduleTimeEntity::class,
        GoalDayStatusEntity::class,
        GoalWeeklyCorrectionEntity::class,
        CategoryEntity::class,
        GoalTemplateEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun goalDao(): GoalDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun dayStatusDao(): DayStatusDao
    abstract fun weeklyCorrectionDao(): WeeklyCorrectionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun templateDao(): TemplateDao
}
