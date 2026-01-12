package com.hushhabbit.di

import com.hushhabbit.data.repo.DefaultGoalRepository
import com.hushhabbit.data.repo.GoalRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepoModule {

    @Binds
    @Singleton
    abstract fun bindGoalRepository(
        impl: DefaultGoalRepository
    ): GoalRepository
}
