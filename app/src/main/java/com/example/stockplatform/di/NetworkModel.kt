package com.example.stockplatform.di

import android.content.Context
import androidx.room.Room
import com.example.stockplatform.data.local.database.StockDatabase
import com.example.stockplatform.data.local.dao.StockDao
import com.example.stockplatform.data.local.dao.WatchlistDao
import com.example.stockplatform.data.remote.ApiService
import com.example.stockplatform.data.repository.StockRepositoryImpl
import com.example.stockplatform.domain.repository.StockRepository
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

/*
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides @Singleton
    fun provideApiService(): ApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl("https://www.alphavantage.co/")//("https://b834b0da-8e9e-4d13-989b-ed3475f130fa.mock.pstmn.io")//("https://www.alphavantage.co/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(ApiService::class.java)
    }
}

 */
