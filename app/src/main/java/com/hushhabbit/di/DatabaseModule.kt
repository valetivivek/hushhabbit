package com.hushhabbit.di

import android.content.Context
import androidx.room.Room
import com.hushhabbit.data.db.AppDatabase
import com.hushhabbit.data.db.dao.CategoryDao
import com.hushhabbit.data.db.dao.DayStatusDao
import com.hushhabbit.data.db.dao.GoalDao
import com.hushhabbit.data.db.dao.ScheduleDao
import com.hushhabbit.data.db.dao.TemplateDao
import com.hushhabbit.data.db.dao.WeeklyCorrectionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DB_NAME = "hush_habbit.db"

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, DB_NAME)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides fun provideGoalDao(db: AppDatabase): GoalDao = db.goalDao()
    @Provides fun provideScheduleDao(db: AppDatabase): ScheduleDao = db.scheduleDao()
    @Provides fun provideDayStatusDao(db: AppDatabase): DayStatusDao = db.dayStatusDao()
    @Provides fun provideWeeklyCorrectionDao(db: AppDatabase): WeeklyCorrectionDao = db.weeklyCorrectionDao()
    @Provides fun provideCategoryDao(db: AppDatabase): CategoryDao = db.categoryDao()
    @Provides fun provideTemplateDao(db: AppDatabase): TemplateDao = db.templateDao()
}
