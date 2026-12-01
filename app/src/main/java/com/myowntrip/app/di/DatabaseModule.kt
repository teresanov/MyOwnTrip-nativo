package com.myowntrip.app.di

import android.content.Context
import androidx.room.Room
import com.myowntrip.app.data.local.AppDatabase
import com.myowntrip.app.data.local.MIGRATION_1_2
import com.myowntrip.app.data.local.MIGRATION_2_3
import com.myowntrip.app.data.local.MIGRATION_3_4
import com.myowntrip.app.data.local.MIGRATION_4_5
import com.myowntrip.app.data.local.MIGRATION_5_6
import com.myowntrip.app.data.local.MIGRATION_6_7
import com.myowntrip.app.data.local.MIGRATION_7_8
import com.myowntrip.app.data.local.MIGRATION_8_9
import com.myowntrip.app.data.local.MIGRATION_9_10
import com.myowntrip.app.data.local.MIGRATION_10_11
import com.myowntrip.app.data.local.MIGRATION_11_12
import com.myowntrip.app.data.local.MIGRATION_12_13
import com.myowntrip.app.data.local.MIGRATION_13_14
import com.myowntrip.app.data.local.MIGRATION_14_15
import com.myowntrip.app.data.local.dao.PackingCheckDao
import com.myowntrip.app.data.local.dao.PackingItemDao
import com.myowntrip.app.data.local.dao.TripStopDao
import com.myowntrip.app.data.local.dao.DayDao
import com.myowntrip.app.data.local.dao.ExpenseDao
import com.myowntrip.app.data.local.dao.ItineraryBlockDao
import com.myowntrip.app.data.local.dao.JournalNoteDao
import com.myowntrip.app.data.local.dao.JournalPageDao
import com.myowntrip.app.data.local.dao.RestaurantDao
import com.myowntrip.app.data.local.dao.TripDao
import com.myowntrip.app.data.local.dao.WalletEntryDao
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
  fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
    Room.databaseBuilder(context, AppDatabase::class.java, "myowntrip.db")
      .addMigrations(
        MIGRATION_1_2,
        MIGRATION_2_3,
        MIGRATION_3_4,
        MIGRATION_4_5,
        MIGRATION_5_6,
        MIGRATION_6_7,
        MIGRATION_7_8,
        MIGRATION_8_9,
        MIGRATION_9_10,
        MIGRATION_10_11,
        MIGRATION_11_12,
        MIGRATION_12_13,
        MIGRATION_13_14,
        MIGRATION_14_15,
      )
      .build()

  @Provides fun provideTripDao(db: AppDatabase): TripDao = db.tripDao()
  @Provides fun provideDayDao(db: AppDatabase): DayDao = db.dayDao()
  @Provides fun provideWalletDao(db: AppDatabase): WalletEntryDao = db.walletEntryDao()
  @Provides fun provideExpenseDao(db: AppDatabase): ExpenseDao = db.expenseDao()
  @Provides fun provideJournalDao(db: AppDatabase): JournalNoteDao = db.journalNoteDao()
  @Provides fun provideJournalPageDao(db: AppDatabase): JournalPageDao = db.journalPageDao()
  @Provides fun provideItineraryBlockDao(db: AppDatabase): ItineraryBlockDao = db.itineraryBlockDao()
  @Provides fun provideRestaurantDao(db: AppDatabase): RestaurantDao = db.restaurantDao()
  @Provides fun provideTripStopDao(db: AppDatabase): TripStopDao = db.tripStopDao()
  @Provides fun providePackingItemDao(db: AppDatabase): PackingItemDao = db.packingItemDao()
  @Provides fun providePackingCheckDao(db: AppDatabase): PackingCheckDao = db.packingCheckDao()
}
