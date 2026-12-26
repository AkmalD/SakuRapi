package com.sakurapi.app.di

import android.content.Context
import androidx.room.Room
import com.sakurapi.app.data.local.dao.CategoryDao
import com.sakurapi.app.data.local.dao.MonthlyBudgetDao
import com.sakurapi.app.data.local.dao.TransactionDao
import com.sakurapi.app.data.local.db.SakuRapiDatabase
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
    fun provideSakuRapiDatabase(
        @ApplicationContext context: Context,
    ): SakuRapiDatabase = Room.databaseBuilder(
        context,
        SakuRapiDatabase::class.java,
        SakuRapiDatabase.DATABASE_NAME,
    )
        .addCallback(SakuRapiDatabase.seedCallback())
        .build()

    @Provides
    fun provideCategoryDao(database: SakuRapiDatabase): CategoryDao = database.categoryDao()

    @Provides
    fun provideTransactionDao(database: SakuRapiDatabase): TransactionDao = database.transactionDao()

    @Provides
    fun provideMonthlyBudgetDao(database: SakuRapiDatabase): MonthlyBudgetDao =
        database.monthlyBudgetDao()
}
