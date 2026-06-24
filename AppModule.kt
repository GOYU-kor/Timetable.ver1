package com.timeflow.di

import android.content.Context
import androidx.room.Room
import com.timeflow.data.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton fun db(@ApplicationContext context: Context): TimeFlowDatabase =
        Room.databaseBuilder(context, TimeFlowDatabase::class.java, "timeflow.db").build()
    @Provides fun periodDao(db: TimeFlowDatabase): PeriodDao = db.periodDao()
    @Provides fun settingsDao(db: TimeFlowDatabase): SettingsDao = db.settingsDao()
}
