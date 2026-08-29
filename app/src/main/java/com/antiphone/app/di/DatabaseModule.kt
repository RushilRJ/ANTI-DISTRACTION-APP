package com.antiphone.app.di

import android.content.Context
import androidx.room.Room
import com.antiphone.app.data.local.AntiPhoneDatabase
import com.antiphone.app.data.local.BlockedAppDao
import com.antiphone.app.data.local.EntryReminderDao
import com.antiphone.app.data.local.MIGRATION_1_2
import com.antiphone.app.data.local.OverrideEventDao
import com.antiphone.app.data.local.TriggerDeviceDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AntiPhoneDatabase =
        Room.databaseBuilder(context, AntiPhoneDatabase::class.java, "antiphone.db")
            .addMigrations(MIGRATION_1_2)
            .build()

    @Provides
    fun provideEntryReminderDao(db: AntiPhoneDatabase): EntryReminderDao = db.entryReminderDao()

    @Provides
    fun provideTriggerDeviceDao(db: AntiPhoneDatabase): TriggerDeviceDao = db.triggerDeviceDao()

    @Provides
    fun provideBlockedAppDao(db: AntiPhoneDatabase): BlockedAppDao = db.blockedAppDao()

    @Provides
    fun provideOverrideEventDao(db: AntiPhoneDatabase): OverrideEventDao = db.overrideEventDao()
}
