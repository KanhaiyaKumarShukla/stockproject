package com.example.stockplatform.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import com.example.stockplatform.BuildConfig


@Module
@InstallIn(SingletonComponent::class)
object ApiKeyModule {

    @Provides
    @Named("AlphaVantageApiKey")
    fun provideAlphaVantageApiKey(): String {
        return BuildConfig.ALPHA_VANTAGE_API_KEY
    }
}