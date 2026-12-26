package com.sakurapi.app.di

import com.sakurapi.app.data.repository.BudgetRepositoryImpl
import com.sakurapi.app.data.repository.CategoryRepositoryImpl
import com.sakurapi.app.data.repository.TransactionRepositoryImpl
import com.sakurapi.app.domain.repository.BudgetRepository
import com.sakurapi.app.domain.repository.CategoryRepository
import com.sakurapi.app.domain.repository.TransactionRepository
import com.sakurapi.app.widget.AndroidWidgetRefresher
import com.sakurapi.app.widget.WidgetRefresher
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(impl: TransactionRepositoryImpl): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindBudgetRepository(impl: BudgetRepositoryImpl): BudgetRepository

    @Binds
    @Singleton
    abstract fun bindWidgetRefresher(impl: AndroidWidgetRefresher): WidgetRefresher
}
