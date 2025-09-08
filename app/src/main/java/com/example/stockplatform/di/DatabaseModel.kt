package com.example.stockplatform.di

import android.content.Context
import androidx.room.Room
import com.example.stockplatform.data.local.dao.CompanyOverviewDao
import com.example.stockplatform.data.local.database.StockDatabase
import com.example.stockplatform.data.local.dao.StockDao
import com.example.stockplatform.data.local.dao.TimeSeriesDao
import com.example.stockplatform.data.local.dao.WatchlistDao
import com.example.stockplatform.data.remote.ApiService
import com.example.stockplatform.data.repository.StockRepositoryImpl
import com.example.stockplatform.domain.repository.StockRepository
import com.google.gson.Gson
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideStockDatabase(@ApplicationContext context: Context): StockDatabase =
        StockDatabase.getDatabase(context)

    @Provides
    fun provideStockDao(db: StockDatabase): StockDao = db.stockDao()

    @Provides
    fun provideWatchlistDao(db: StockDatabase): WatchlistDao = db.watchlistDao()

    // Add these new providers
    @Provides
    fun provideCompanyOverviewDao(db: StockDatabase): CompanyOverviewDao = db.companyOverviewDao()

    @Provides
    fun provideTimeSeriesDao(db: StockDatabase): TimeSeriesDao = db.timeSeriesDao()

    // Add Gson provider
    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()
}
