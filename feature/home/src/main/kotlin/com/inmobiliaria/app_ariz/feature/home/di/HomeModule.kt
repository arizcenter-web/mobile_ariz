package com.inmobiliaria.app_ariz.feature.home.di

import com.inmobiliaria.app_ariz.feature.home.data.remote.api.PromotionsApi
import com.inmobiliaria.app_ariz.feature.home.data.repository.PromotionsRepositoryImpl
import com.inmobiliaria.app_ariz.feature.home.domain.repository.PromotionsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class HomeModule {

    @Binds
    abstract fun bindPromotionsRepository(impl: PromotionsRepositoryImpl): PromotionsRepository

    companion object {
        @Provides
        @Singleton
        fun providePromotionsApi(retrofit: Retrofit): PromotionsApi = retrofit.create(PromotionsApi::class.java)
    }
}
